/**
 *
 */
package es.caib.pinbal.api.interna.ws;

import es.caib.pinbal.client.recobriment.model.ScspJustificante;
import es.caib.pinbal.logic.intf.service.RecobrimentService;
import es.caib.pinbal.logic.intf.service.exception.RecobrimentScspException;
import es.caib.pinbal.logic.intf.ws.model.WsConfirmacionPeticion;
import es.caib.pinbal.logic.intf.ws.model.WsPeticion;
import es.caib.pinbal.logic.intf.ws.model.WsRespuesta;
import es.scsp.common.exceptions.ScspException;
import lombok.extern.slf4j.Slf4j;
import org.jboss.ws.api.annotation.WebContext;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.annotation.Resource;
import javax.annotation.security.RolesAllowed;
import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.jws.WebService;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.xml.namespace.QName;
import javax.xml.ws.WebServiceContext;
import javax.xml.ws.handler.MessageContext;
import java.security.Principal;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implementacio dels metodes per al recobriment de les peticions SCSP exposats
 * per SOAP. El bean viu a l'API interna i delega en el mateix RecobrimentService
 * que els controladors REST. Com que es desplega dins el WAR, l'endpoint penja del
 * seu context (per defecte /pinbalapi/interna/recobriment).
 * <p>
 * El servei està obsolet: segueix funcionant amb el mateix contracte, però cada resposta
 * duu les capçaleres HTTP {@code Deprecation} (RFC 9745), {@code Link} amb
 * {@code rel="successor-version"} (RFC 8288) i {@code Warning}, i el primer ús de cada
 * usuari es registra al log. Les capçaleres HTTP no formen part del missatge SOAP, per
 * tant no afecten els clients generats amb el WSDL de la 1.4.x.
 *
 * @author Limit Tecnologies <limit@limit.es>
 */
@Slf4j
@SuppressWarnings("deprecation")
@Stateless
@WebService(
		name = "Recobriment",
		serviceName = "RecobrimentService",
		portName = "RecobrimentServicePort",
		endpointInterface = "es.caib.pinbal.logic.intf.ws.Recobriment",
		targetNamespace = "http://www.caib.es/pinbal/ws/recobriment")
@WebContext(
		urlPattern = "/recobriment",
		authMethod = "KEYCLOAK",
		transportGuarantee = "NONE",
		secureWSDLAccess = false)
@RolesAllowed({"PBL_WS"})
public class RecobrimentBean implements es.caib.pinbal.logic.intf.ws.Recobriment {

	private static final String ERROR_CODE_SECURITY = "0227";

	/** Data des de la qual el servei és obsolet (2026-12-16T00:00:00Z), en format RFC 9745. */
	static final String HEADER_DEPRECATION = "@1797379200";
	static final String HEADER_WARNING =
			"299 - \"Servei SOAP de recobriment obsolet: feu servir l'API REST de recobriment v2 (/recobriment/v2)\"";
	static final String PATH_SUCCESSOR = "/recobriment/v2";

	/** Usuaris dels quals ja s'ha registrat l'ús del servei obsolet (un avís per usuari i arrencada). */
	private static final Set<String> USUARIS_AVISATS = ConcurrentHashMap.newKeySet();

	@EJB
	private RecobrimentService recobrimentService;

	@Resource
	private WebServiceContext webServiceContext;

	private final RecobrimentSoapMapper mapper = new RecobrimentSoapMapper();

	public void setRecobrimentService(RecobrimentService recobrimentService) {
		this.recobrimentService = recobrimentService;
	}

	@Override
	public WsRespuesta peticionSincrona(WsPeticion peticion) throws ScspException {
		checkPermission();
		avisObsolet();
		try {
			return mapper.toRespuesta(
					recobrimentService.peticionSincrona(mapper.toScspPeticion(peticion)));
		} catch (Exception ex) {
			throw toScspException(ex);
		}
	}

	@Override
	public WsConfirmacionPeticion peticionAsincrona(WsPeticion peticion) throws ScspException {
		checkPermission();
		avisObsolet();
		try {
			return mapper.toConfirmacionPeticion(
					recobrimentService.peticionAsincrona(mapper.toScspPeticion(peticion)));
		} catch (Exception ex) {
			throw toScspException(ex);
		}
	}

	@Override
	public WsRespuesta getRespuesta(String idpeticion) throws ScspException {
		checkPermission();
		avisObsolet();
		try {
			return mapper.toRespuesta(recobrimentService.getRespuesta(idpeticion));
		} catch (Exception ex) {
			throw toScspException(ex);
		}
	}

	@Override
	public byte[] getJustificante(String idpeticion, String idsolicitud) throws ScspException {
		checkPermission();
		avisObsolet();
		try {
			ScspJustificante justificante = recobrimentService.getJustificante(idpeticion, idsolicitud);
			return justificante != null ? justificante.getContingut() : null;
		} catch (RecobrimentScspException ex) {
			throw toScspException(ex);
		}
	}

	private void checkPermission() throws ScspException {
		if (hasWebServiceRole() || hasSpringSecurityRole()) {
			return;
		}
		throw new ScspException("L'usuari no te permisos per accedir al servei de recobriment", ERROR_CODE_SECURITY);
	}

	/**
	 * Marca la resposta com a obsoleta amb capçaleres HTTP i registra al log el primer ús de cada
	 * usuari. Mai no fa fallar la crida: si no es pot afegir l'avís, la petició segueix igual.
	 */
	private void avisObsolet() {
		MessageContext messageContext = null;
		try {
			messageContext = webServiceContext != null ? webServiceContext.getMessageContext() : null;
		} catch (IllegalStateException ex) {
			// Fora d'una invocació del servei web (p.ex. crida directa al bean)
		}
		String usuari = usuariActual();
		if (usuari != null && USUARIS_AVISATS.add(usuari)) {
			Object operacio = messageContext != null ? messageContext.get(MessageContext.WSDL_OPERATION) : null;
			log.warn("Ús del servei SOAP de recobriment obsolet (usuari={}, operació={}). "
					+ "Aquesta aplicació s'ha de migrar a l'API REST de recobriment v2 ({}). "
					+ "Només s'avisa el primer ús de cada usuari des de l'arrencada.",
					usuari,
					operacio instanceof QName ? ((QName) operacio).getLocalPart() : operacio,
					PATH_SUCCESSOR);
		}
		if (messageContext != null) {
			try {
				afegirCapcaleresObsolet(messageContext);
			} catch (RuntimeException ex) {
				log.debug("No s'han pogut afegir les capçaleres d'obsolescència a la resposta SOAP", ex);
			}
		}
	}

	/**
	 * S'escriu directament a la resposta HTTP del servlet (encara no enviada mentre s'executa
	 * l'operació) i no a {@link MessageContext#HTTP_RESPONSE_HEADERS}: a CXF 3.2 aquella clau
	 * substitueix les capçaleres de protocol de la resposta en lloc d'afegir-n'hi.
	 */
	static void afegirCapcaleresObsolet(MessageContext messageContext) {
		Object response = messageContext.get(MessageContext.SERVLET_RESPONSE);
		if (!(response instanceof HttpServletResponse)) {
			return;
		}
		HttpServletResponse httpResponse = (HttpServletResponse) response;
		httpResponse.setHeader("Deprecation", HEADER_DEPRECATION);
		httpResponse.setHeader("Warning", HEADER_WARNING);
		Object request = messageContext.get(MessageContext.SERVLET_REQUEST);
		if (request instanceof HttpServletRequest) {
			String successor = ((HttpServletRequest) request).getContextPath() + PATH_SUCCESSOR;
			httpResponse.addHeader("Link", "<" + successor + ">; rel=\"successor-version\"");
		}
	}

	private String usuariActual() {
		try {
			Principal principal = webServiceContext != null ? webServiceContext.getUserPrincipal() : null;
			if (principal != null) {
				return principal.getName();
			}
		} catch (IllegalStateException ex) {
			// Sense context de servei web
		}
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		return authentication != null ? authentication.getName() : null;
	}

	private boolean hasWebServiceRole() {
		if (webServiceContext == null) {
			return false;
		}
		try {
			Principal principal = webServiceContext.getUserPrincipal();
			return principal != null
					&& (webServiceContext.isUserInRole("PBL_WS")
					|| webServiceContext.isUserInRole("ROLE_WS")
					|| webServiceContext.isUserInRole("ROLE_PBL_WS"));
		} catch (IllegalStateException ex) {
			return false;
		}
	}

	private boolean hasSpringSecurityRole() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || !authentication.isAuthenticated()) {
			return false;
		}
		return authentication.getAuthorities().stream()
				.anyMatch(authority -> "PBL_WS".equals(authority.getAuthority())
						|| "ROLE_WS".equals(authority.getAuthority())
						|| "ROLE_PBL_WS".equals(authority.getAuthority()));
	}

	private ScspException toScspException(Exception ex) {
		Throwable current = ex;
		while (current != null) {
			if (current instanceof ScspException) {
				return (ScspException) current;
			}
			current = current.getCause();
		}
		return new ScspException(ex.getMessage(), ERROR_CODE_SECURITY);
	}

}
