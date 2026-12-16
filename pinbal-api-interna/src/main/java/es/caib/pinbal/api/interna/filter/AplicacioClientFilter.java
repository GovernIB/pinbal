package es.caib.pinbal.api.interna.filter;

import es.caib.pinbal.logic.intf.dto.AplicacioClientApiEnumDto;
import es.caib.pinbal.logic.intf.service.AplicacioClientService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Registra les aplicacions client que es connecten al recobriment (#368): usuari
 * d'aplicació, API (SOAP, REST v1 o REST v2), client (User-Agent), IP d'origen i
 * resultat de la petició.
 *
 * El registre es fa després de processar la petició i mai no en modifica el
 * resultat: si falla, només es deixa constància al log.
 *
 * @author Límit Tecnologies
 */
@Slf4j
public class AplicacioClientFilter extends OncePerRequestFilter {

	static final String ROL_WS = "PBL_WS";

	private final AplicacioClientService aplicacioClientService;

	public AplicacioClientFilter(AplicacioClientService aplicacioClientService) {
		this.aplicacioClientService = aplicacioClientService;
	}

	@Override
	protected void doFilterInternal(
			HttpServletRequest request,
			HttpServletResponse response,
			FilterChain filterChain) throws ServletException, IOException {
		AplicacioClientApiEnumDto api = getApi(request);
		if (api == null) {
			filterChain.doFilter(request, response);
			return;
		}
		boolean excepcio = true;
		try {
			filterChain.doFilter(request, response);
			excepcio = false;
		} finally {
			registrar(request, api, excepcio || response.getStatus() >= 400);
		}
	}

	private void registrar(HttpServletRequest request, AplicacioClientApiEnumDto api, boolean error) {
		if (request.getUserPrincipal() == null || !request.isUserInRole(ROL_WS)) {
			return;
		}
		try {
			aplicacioClientService.registrarPeticio(
					api,
					request.getHeader("User-Agent"),
					getIpOrigen(request),
					error);
		} catch (Exception ex) {
			log.warn("No s'ha pogut registrar la petició de l'aplicació client (usuari={}, api={}): {}",
					request.getUserPrincipal().getName(), api, ex.getMessage());
		}
	}

	/**
	 * Determina l'API de recobriment de la petició, o null si no és una petició de
	 * recobriment que s'hagi de registrar.
	 */
	static AplicacioClientApiEnumDto getApi(HttpServletRequest request) {
		String path = request.getRequestURI();
		String context = request.getContextPath();
		if (path == null) {
			return null;
		}
		if (context != null && !context.isEmpty() && path.startsWith(context)) {
			path = path.substring(context.length());
		}
		if (path.equals("/recobriment") || path.equals("/ws/recobriment") || path.startsWith("/ws/recobriment/")) {
			return isConsultaWsdl(request) ? null : AplicacioClientApiEnumDto.SOAP;
		}
		if (path.equals("/recobriment/v2") || path.startsWith("/recobriment/v2/")) {
			return AplicacioClientApiEnumDto.REST_V2;
		}
		if (path.startsWith("/recobriment/") && !path.equals("/recobriment/test")) {
			return AplicacioClientApiEnumDto.REST_V1;
		}
		return null;
	}

	private static boolean isConsultaWsdl(HttpServletRequest request) {
		String query = request.getQueryString();
		if (query == null || !"GET".equals(request.getMethod())) {
			return false;
		}
		String queryLower = query.toLowerCase();
		return queryLower.startsWith("wsdl") || queryLower.startsWith("xsd");
	}

	static String getIpOrigen(HttpServletRequest request) {
		String forwardedFor = request.getHeader("X-Forwarded-For");
		if (forwardedFor != null && !forwardedFor.trim().isEmpty()) {
			return forwardedFor.split(",")[0].trim();
		}
		return request.getRemoteAddr();
	}

}
