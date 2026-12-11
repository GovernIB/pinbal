/**
 * 
 */
package es.caib.pinbal.scsp;

import es.caib.pinbal.logic.intf.service.exception.ConsultaScspComunicacioException;
import es.caib.pinbal.logic.intf.service.exception.ConsultaScspGeneracioException;
import es.caib.pinbal.scsp.JustificantArbreHelper.ElementArbre;
import es.caib.pinbal.scsp.XmlHelper.DadesEspecifiquesNode;
import es.caib.pinbal.scsp.mock.ClienteUnicoFactory;
import es.caib.pinbal.scsp.tree.Tree;
import es.scsp.bean.common.confirmacion.ConfirmacionPeticion;
import es.scsp.bean.common.peticion.*;
import es.scsp.bean.common.peticion.Transmision;
import es.scsp.bean.common.respuesta.Respuesta;
import es.scsp.bean.common.respuesta.TransmisionDatos;
import es.scsp.client.ClienteUnico;
import es.scsp.common.dao.*;
import es.scsp.common.domain.core.*;
import es.scsp.common.domain.req.ServicioOrganismoCesionario;
import es.scsp.common.exceptions.ScspClientInterceptorException;
import es.scsp.common.exceptions.ScspException;
import es.scsp.common.utils.DateUtils;
import es.scsp.common.utils.StaticContextSupport;
import org.apache.commons.lang.ObjectUtils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.ApplicationContext;
import org.springframework.context.MessageSource;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import java.io.ByteArrayOutputStream;
import java.io.StringWriter;
import java.text.MessageFormat;
import java.util.*;

/**
 * Mètodes d'ajuda per invocar els serveis SCSP.
 * 
 * @author Limit Tecnologies <limit@limit.es>
 */
public class ScspHelper {

	private JustificantArbreHelper justificantArbrehelper;
	private XmlHelper xmlHelper;

    private ApplicationContext applicationContext;
    private MessageSource messageSource;

	public ScspHelper(
            ApplicationContext applicationContext,
            MessageSource messageSource) {
		super();
		this.applicationContext = applicationContext;
		this.messageSource = messageSource;
	}

	public String generarIdPeticion(
			String serveiCodi) throws ConsultaScspGeneracioException {
		try {
			LOGGER.debug("Generació id petició (serveiCodi=" + serveiCodi + ")");
			return getClienteUnico().getIDPeticion(serveiCodi);
		} catch (Exception ex) {
			throw new ConsultaScspGeneracioException(null, ex);
		}
	}

	public ResultatEnviamentPeticio enviarPeticionSincrona(
			String idPeticion,
			List<Solicitud> solicituds,
			boolean gestioXsdActiva,
			boolean iniDadesEspecifiques,
			List<String> pathCampsInicialitzar,
			boolean addDadesEspecifiques) throws ConsultaScspGeneracioException, ConsultaScspComunicacioException {
		LOGGER.debug("Nova petició SCSP (peticionId=" + idPeticion + ")");
		Peticion peticion = null;
		try {
			peticion = crearPeticion(
					idPeticion,
					solicituds,
					gestioXsdActiva,
					iniDadesEspecifiques,
					pathCampsInicialitzar,
					addDadesEspecifiques);
		} catch (Exception ex) {
			throw new ConsultaScspGeneracioException(idPeticion, ex);
		}
		try {
			verificarNamespaceDadesEspecifiques(peticion);
			getClienteUnico().realizaPeticionSincrona(peticion);
			return getResultatEnviamentPeticio(idPeticion);
		} catch (ScspException ex) {
			throw new ConsultaScspComunicacioException(idPeticion, ex);
		} catch (ScspClientInterceptorException ex) {
			throw new ConsultaScspComunicacioException(idPeticion, toScspException(ex));
		}
	}

	public ResultatEnviamentPeticio enviarPeticionAsincrona(
			String idPeticion,
			List<Solicitud> solicituds,
			boolean gestioXsdActiva,
			boolean iniDadesEspecifiques,
			List<String> pathCampsInicialitzar,
			boolean addDadesEspecifiques) throws ConsultaScspGeneracioException, ConsultaScspComunicacioException {
		LOGGER.debug("Nova petició SCSP (peticionId=" + idPeticion + ")");
		Peticion peticion = null;
		try {
			peticion = crearPeticion(
					idPeticion,
					solicituds,
					gestioXsdActiva,
					iniDadesEspecifiques,
					pathCampsInicialitzar,
					addDadesEspecifiques);
		} catch (Exception ex) {
			throw new ConsultaScspGeneracioException(idPeticion, ex);
		}
		try {
			verificarNamespaceDadesEspecifiques(peticion);
			ConfirmacionPeticion confirmacionPeticion = getClienteUnico().realizaPeticionAsincrona(peticion);
			ResultatEnviamentPeticio resultat =  getResultatEnviamentPeticio(idPeticion);
			resultat.setConfirmacionPeticion(confirmacionPeticion);
			return resultat;
		} catch (ScspException ex) {
			throw new ConsultaScspComunicacioException(idPeticion, ex);
		} catch (ScspClientInterceptorException ex) {
			throw new ConsultaScspComunicacioException(idPeticion, toScspException(ex));
		}
	}

	/**
	 * ClienteUnico (SCSP 5.x) propaga sense embolcallar els errors dels interceptors de la
	 * resposta (p.ex. "Firma no válida"), que són RuntimeException. Es converteixen a
	 * ScspException perquè es tractin com qualsevol altre error SCSP: la consulta queda en
	 * error amb el codi i el missatge de la llibreria, i no es fa rollback a l'estat pendent
	 * (que provocaria el reenviament de la mateixa petició).
	 */
	static ScspException toScspException(ScspClientInterceptorException ex) {
		return new ScspException(ex.getMessage(), ex, ex.getScspCode() != null ? ex.getScspCode() : "0904");
	}

	public ByteArrayOutputStream generaJustificanteTransmision(
			String idPeticion,
			String idSolicitud) throws ScspException {
		LOGGER.debug("Generant justificant de transmissió SCSP (idPeticion=" + idPeticion + ")");
		es.scsp.common.domain.core.Transmision transmision = getTransmision(
				idPeticion,
				idSolicitud);
		return getClienteUnico().generaJustificanteTransmision(
				transmision.getIdTransmision(),
				idPeticion);
	}

	public ElementArbre generarArbreJustificant(
			String idPeticion,
			String idSolicitud,
			Locale locale) throws ScspException, ParserConfigurationException {
		LOGGER.debug("Generant arbre pel justificant de transmissió SCSP (idPeticion=" + idPeticion + ", locale=" + locale + ")");
		Respuesta respuesta = getClienteUnico().recuperaRespuesta(idPeticion);
		TransmisionDatos transmisionDatos = null;
		for (TransmisionDatos ts: respuesta.getTransmisiones().getTransmisionDatos()) {
			String ids = ts.getDatosGenericos().getTransmision().getIdSolicitud();
			if (idSolicitud.equals(ids)) {
				transmisionDatos = ts;
				break;
			}
		}
		if (transmisionDatos != null) {
			ElementArbre arbre = getJustificantArbrehelper().generarArbre(
					transmisionDatos,
					idPeticion,
					locale);
			return arbre;
		} else {
			throw new ScspException("0234", "No s'ha pogut trobar la transmissió SCSP (idPeticion=" + idPeticion + ", idSolicitud=" + idSolicitud + ")");
		}
	}

	public Map<String, Object> getDadesEspecifiquesPeticio(
			String idPeticion,
			String idSolicitud) throws Exception {
		LOGGER.debug("Consulta map de dades específiques petició (" +
				"idPeticion=" + idPeticion + ", " +
				"idSolicitud=" + idSolicitud + ")");
		return getXmlHelper().getDadesEspecifiquesXml(
				getXmlSolicitudTransmision(
						idPeticion,
						idSolicitud));
	}
	public Map<String, Object> getDadesEspecifiquesResposta(
			String idPeticion,
			String idSolicitud) throws Exception {
		LOGGER.debug("Consulta map de dades específiques resposta (" +
				"idPeticion=" + idPeticion + ", " +
				"idSolicitud=" + idSolicitud + ")");
		return getXmlHelper().getDadesEspecifiquesXml(
				getXmlTransmisionDatos(
						idPeticion,
						idSolicitud));
	}

	public boolean isPeticionEnviada(
			String idPeticion) throws ScspException {
		LOGGER.debug("Comprovant si s'ha enviat peticio (idPeticion=" + idPeticion + ")");
		PeticionRespuesta peticionRespuesta = getPeticionRespuestaDao().select(
				idPeticion);
		if (peticionRespuesta != null) {
			Token token = getTokenDao().select(
					getTipoMensajeDao().select(TipoMensaje.PETICION),
					peticionRespuesta);
			return token != null;
		}
		return false;
	}

	public Resposta recuperarResposta(
			String idPeticion,
			String idSolicitud,
			boolean multiple) throws Exception {
		LOGGER.debug("Recuperant resposta SCSP (" +
				"idPeticion=" + idPeticion + "," +
				"idSolicitud=" + idSolicitud + "," +
				"multiple=" + multiple + ")");
		Resposta resposta = new Resposta();
		PeticionRespuesta peticionRespuesta = getPeticionRespuestaDao().select(idPeticion);
		if (peticionRespuesta != null) {
			resposta.setRespostaData(peticionRespuesta.getFechaRespuesta());
			es.scsp.common.domain.core.Transmision transmision = null;
			if (!multiple) {
				transmision = getTransmision(
						idPeticion,
						idSolicitud);
			} else {
				transmision = getPrimeraTransmision(idPeticion);
			}
			if (transmision != null) {
				resposta.setUnitatTramitadora(transmision.getUnidadTramitadora());
				resposta.setUnitatTramitadoraCodi(transmision.getCodigoUnidadTramitadora());
				String cons = transmision.getConsentimiento();
				if (cons.equalsIgnoreCase(Consentimiento.SI.toString()))
					resposta.setConsentiment(Consentiment.Si);
				else
					resposta.setConsentiment(Consentiment.Llei);
				resposta.setExpedientId(transmision.getExpediente());
				resposta.setFinalitat(transmision.getFinalidad());
				// Per compatibilitat amb consultes antigues, extreu l'expedient i la finalitat codificats a dins la finalidad SCSP
				if (transmision.getFinalidad() != null && transmision.getFinalidad().contains("#::#")) {
					String finalitat = transmision.getFinalidad();
					String[] finParts = finalitat.split("#::#");
					if (finParts.length > 1) {
						String finEid = null;
						String finFin = null;
						if (finParts.length == 2) {
							if (finalitat.contains("#::##::#")) {
								finFin = finParts[1];
							} else {
								finEid = finParts[1];
							}
						} else if (finParts.length == 3) {
							finEid = finParts[1];
							finFin = finParts[2];
						}
						if (resposta.getExpedientId() == null)
							resposta.setExpedientId(finEid);
						if (finFin != null)
							resposta.setFinalitat(finFin);
					}
				}
				if (multiple) {
					resposta.setExpedientId(null);
					resposta.setPeticioXml(
							getXmlPeticion(idPeticion));
				} else {
					resposta.setPeticioXml(
							getXmlSolicitudTransmision(
									idPeticion,
									idSolicitud));
					resposta.setRespostaXml(
							getXmlTransmisionDatos(
									idPeticion,
									idSolicitud));
				}
				resposta.setResultatEnviament(
						getResultatEnviamentPeticio(idPeticion));
			}
		}
		return resposta;
	}
	public Respuesta recuperarRespuestaScsp(String idPeticion) throws ScspException {
		LOGGER.debug("Recuperant respuesta SCSP (idPeticion=" + idPeticion + ")");
		return getClienteUnico().recuperaRespuesta(idPeticion);
	}

	public ResultatEnviamentPeticio recuperarResultatEnviamentPeticio(
			String idPeticion) throws ScspException {
		LOGGER.debug("Recuperant estat comunicació (peticionId=" + idPeticion + ")");
		return getResultatEnviamentPeticio(idPeticion);
	}

	/*public Tree<DadesEspecifiquesNode> generarArbreDadesEspecifiques(
			String codigoServicio) throws Exception {
		LOGGER.debug("Generant l'arbre de dades específiques pel servicio (codi=" + codigoServicio + ")");
		Servicio servicio = getServicio(codigoServicio);
		return getXmlHelper().getArbrePerDadesEspecifiques(servicio);
	}*/
	
	public Tree<DadesEspecifiquesNode> generarArbreDadesEspecifiques(
			String codigoServicio,
			boolean gestioXsdActiva) throws Exception {
		LOGGER.debug("Generant l'arbre de dades específiques pel servicio (codi=" + codigoServicio + ")");
		Servicio servicio = getServicio(codigoServicio);
		//if (gestioXsdActiva) {
		return getXmlHelper().getArbrePerDadesEspecifiques(servicio, gestioXsdActiva);
		/*} else {
			return getXmlHelper().getArbrePerDadesEspecifiques(servicio);
		}*/
	}

	public Element copiarDadesEspecifiquesRecobriment(
			String codigoCertificado,
			Element dadesEspecifiques,
			boolean gestioXsdActiva,
			boolean iniDadesEspecifiques,
			List<String> pathCampsInicialitzar) throws ConsultaScspGeneracioException {
		LOGGER.debug("Copia dades específiques per recobriment (" +
				"codigoCertificado=" + codigoCertificado + ")");
		if (dadesEspecifiques != null)
			return getXmlHelper().copiarDadesEspecifiquesRecobriment(
					getServicioDao().select(codigoCertificado),
					dadesEspecifiques,
					gestioXsdActiva,
					iniDadesEspecifiques,
					pathCampsInicialitzar);
		else
			return null;
	}

	@Cacheable("serveiDescripcio")
	public String getServicioDescripcion(String codigoServicio) {
		LOGGER.debug("Consulta de la descripció del servei (" +
				"codigoServicio=" + codigoServicio + ")");
		Servicio servicio = getServicioDao().select(codigoServicio);
		if (servicio != null)
			return servicio.getDescripcion();
		else
			return null;
	}
	@Cacheable("emisorNombre")
	public String getEmisorNombre(String cif) {
		LOGGER.debug("Consulta del nom de l'emissor (" +
				"cif=" + cif + ")");
		EmisorCertificado emisor = getEmisorCertificadoDao().selectByCif(cif);
		if (emisor != null)
			return emisor.getNombre();
		else
			return null;
	}
	@Cacheable("clavePrivadaNombre")
	public String getClavePrivadaNombre(String alias) {
		LOGGER.debug("Consulta del nom de la clau privada (" +
				"alias=" + alias + ")");
		ClavePrivada clave = getClavePrivadaDao().selectByAlias(alias);
		if (clave != null)
			return clave.getNombre();
		else
			return null;
	}
	@Cacheable("clavePrivadaNumeroSerie")
	public String getClavePrivadaNumeroSerie(String alias) {
		LOGGER.debug("Consulta del núm. de sèrie de la clau privada (" +
				"alias=" + alias + ")");
		ClavePrivada clave = getClavePrivadaDao().selectByAlias(alias);
		if (clave != null)
			return clave.getNumeroSerie();
		else
			return null;
	}
	@Cacheable("clavePublicaNombre")
	public String getClavePublicaNombre(String alias) {
		LOGGER.debug("Consulta del nom de la clau pública (" +
				"alias=" + alias + ")");
		ClavePublica clave = getClavePublicaDao().selectByAlias(alias);
		if (clave != null)
			return clave.getNombre();
		else
			return null;
	}
	@Cacheable("clavePublicaNumeroSerie")
	public String getClavePublicaNumeroSerie(String alias) {
		LOGGER.debug("Consulta del núm. de sèrie de la clau pública (" +
				"alias=" + alias + ")");
		ClavePublica clave = getClavePublicaDao().selectByAlias(alias);
		if (clave != null)
			return clave.getNumeroSerie();
		else
			return null;
	}

	public Date getTerPeticion(
			String idPeticion) throws ScspException {
		LOGGER.debug("Consulta del TER de la petició (" +
				"idPeticion=" + idPeticion + ")");
		PeticionRespuesta peticionRespuesta = getPeticionRespuestaDao().select(idPeticion);
		if (peticionRespuesta != null)
			return peticionRespuesta.getTer();
		else
			return null;
	}

	public boolean servicioHasConsultes(String codigoServicio) {
		LOGGER.debug("Consulta si un servei té consultes enviades (" +
				"codigoServicio=" + codigoServicio + ")");
		Servicio servicio = getServicioDao().select(codigoServicio);
		return getPeticionRespuestaDao().count(servicio) > 0;
	}

	public List<Servicio> findServicioAll() {
		LOGGER.debug("Consulta de la llista de serveis");
		List<Servicio> servicios = getServicioDao().select();
		Collections.sort(
				servicios,
				new Comparator<Servicio>() {
					public int compare(Servicio o1, Servicio o2) {
						return o1.getCodCertificado().compareTo(o2.getCodCertificado());
					}
		});
		return servicios;
	}
	
	public Servicio findServicioByCode(long id) {
		LOGGER.debug("Consulta de la llista de serveis segons un codi");
		Servicio servicio = getServicioDao().select(id);
		return servicio;
	}
	
	public List<EmisorCertificado> findEmisorCertificadoAll() {
		LOGGER.debug("Consulta de la llista d'emissors");
		return getEmisorCertificadoDao().select();
	}
	public List<ClavePublica> findClavePublicaAll() {
		LOGGER.debug("Consulta de la llista de claus públiques");
		return getClavePublicaDao().select();
	}
	public List<ClavePrivada> findClavePrivadaAll() {
		LOGGER.debug("Consulta de la llista de claus privades");
		return getClavePrivadaDao().select();
	}

	public void saveServicio(Servicio servicio) {
		LOGGER.debug("Actualització de les dades del servei(" +
				"serveiCodi=" + servicio.getCodCertificado() + ")");
		getServicioDao().save(servicio);
	}
	public Servicio getServicio(String codigoServicio) {
		LOGGER.debug("Consulta de les dades del servei(" +
				"codigoServicio=" + codigoServicio + ")");
		Servicio servicio = getServicioDao().select(codigoServicio);
		return servicio;
	}
	
	public Servicio getServicioById(Long id) {
		LOGGER.debug("Consulta de les dades del servei(" +
					 "id=" + id + ")");
		Servicio servicio = getServicioDao().select(id);
		return servicio;
	}
	
	public void deleteServicio(String codigoServicio) {
		LOGGER.debug("Eliminació del servei(" +
				"codigoServicio=" + codigoServicio + ")");
		Servicio servicio = getServicioDao().select(codigoServicio);
		getPinbalDao().delete(servicio);
	}

	public String generarSolicitudId(
			String peticionId,
			int index) {
		LOGGER.debug("Generació de id de sol·licitud (" +
				"peticionId=" + peticionId + ", " +
				"index=" + index + ")");
		return peticionId + String.format("%05d", index);
	}

	public void organismoCesionarioSave(
			String cif,
			String nombre,
			Date fechaAlta,
			Date fechaBaja,
			boolean bloqueado) {
		LOGGER.debug("Guardant organismo cesionario (" +
				"cif=" + cif + ", " +
				"nombre=" + nombre + ", " +
				"fechaAlta=" + fechaAlta + ", " +
				"fechaBaja=" + fechaBaja + ", " + 
				"bloqueado=" + bloqueado + ")");
		OrganismoCesionario organismoCesionario = getOrganismoCesionarioAmbCif(cif);
		if (organismoCesionario == null) {
			organismoCesionario = new OrganismoCesionario();
			organismoCesionario.setCif(cif);
		}
		organismoCesionario.setNombre(nombre);
		organismoCesionario.setFechaAlta(fechaAlta);
		organismoCesionario.setFechaBaja(fechaBaja);
		organismoCesionario.setBloqueado(bloqueado);
		getOrganismoCesionarioDao().save(organismoCesionario);
	}

	public void organismoCesionarioUpdate(
			String cif,
			String nombre,
			boolean bloqueado) {
		LOGGER.debug("Actualitzant organismo cesionario (" +
				"cif=" + cif + ", " +
				"nombre=" + nombre + ", " +
				"bloqueado=" + bloqueado + ")");
		OrganismoCesionario organismoCesionario = getOrganismoCesionarioAmbCif(cif);
		if (organismoCesionario == null) {
			organismoCesionario = new OrganismoCesionario();
			organismoCesionario.setCif(cif);
			organismoCesionario.setFechaAlta(new Date());
		}
		organismoCesionario.setNombre(nombre);
		organismoCesionario.setBloqueado(bloqueado);
		getOrganismoCesionarioDao().save(organismoCesionario);
	}

	public void organismoCesionarioDelete(String cif) {
		LOGGER.debug("Esborrant organismo cesionario (" +
				"cif=" + cif + ")");
		OrganismoCesionario organismoCesionario = getOrganismoCesionarioAmbCif(cif);
		List<ServicioOrganismoCesionario> servicios = getServicioOrganismoCesionarioDao().selectHistorico(organismoCesionario);
		for (ServicioOrganismoCesionario servicio: servicios) {
			getPinbalDao().delete(servicio);	
		}
		if(organismoCesionario != null) {
			getPinbalDao().delete(organismoCesionario);	
		}
	}
	public OrganismoCesionario organismoCesionarioFindByCif(String cif) {
		LOGGER.debug("Consulta organismo cesionario (" +
				"cif=" + cif + ")");
		return getOrganismoCesionarioAmbCif(cif);
	}


    // Mètodes per actualitzar els Serveis d'organismes cessionaris
    // ---------------------------------------------------------------------------------------------

	public void actualitzarServiciosActivosOrganismoCesionario(
			String cif,
			Set<String> serveisActius,
            String aliesClauFirmaEntitat) {
		LOGGER.debug("Guardant organismo cesionario (cif=" + cif + ", serveisActius=" + serveisActius + ")");
		OrganismoCesionario organismoCesionario = getOrganismoCesionarioAmbCif(cif);
		List<ServicioOrganismoCesionario> serviciosOrganismoCesionario = getServicioOrganismoCesionarioDao().selectHistorico(organismoCesionario);

        // Actualitza el camp bloqueado dels serveis existents
        for (ServicioOrganismoCesionario servicioOrganismoCesionario : serviciosOrganismoCesionario) {
            String codiCertificat = obtenirCodiCertificat(servicioOrganismoCesionario);
            boolean esActiu = codiCertificat != null && serveisActius.contains(codiCertificat);

            servicioOrganismoCesionario.setBloqueado(!esActiu);
            if (!esActiu) {
                getPinbalDao().delete(servicioOrganismoCesionario);
            }
        }

        // Crea els serviciosOrganismoCesionario que no existeixen, o actualitza la clau en cas necessari
		for (String serveiActiu: serveisActius) {
            if (serveiActiu == null)
                continue;

            Servicio servicio = getServicioDao().select(serveiActiu);
            if (servicio == null)
                continue;

            ServicioOrganismoCesionario serveiOrganisme = getServeiEnOrganisme(serveiActiu, serviciosOrganismoCesionario);
            ClavePrivada clavePrivada = getClauSignatura(serveiActiu, aliesClauFirmaEntitat, servicio.getClaveFirma());

            if (serveiOrganisme == null) {
                ServicioOrganismoCesionario servicioOrganismo = new ServicioOrganismoCesionario();
                servicioOrganismo.setOrganismo(organismoCesionario);
                servicioOrganismo.setServicio(servicio);
                servicioOrganismo.setClavePrivada(clavePrivada);
                servicioOrganismo.setFechaAlta(new Date());
                servicioOrganismo.setBloqueado(false);
                getPinbalDao().save(servicioOrganismo);
			} else if (clavePrivada != null) {
                serveiOrganisme.setClavePrivada(clavePrivada);
                getPinbalDao().save(serveiOrganisme);
            }
		}
	}

    public void actualitzarServeiOrganismoCesionario(
            String cif,
            String servei,
            String aliesClauFirmaEntitat) {
        LOGGER.debug("Actualitzant organisme cesionari (cif=" + cif + ", servei=" + servei + ")");

        // Validacions del servei
        if (servei == null) return;
        Servicio servicio = getServicioDao().select(servei);
        if (servicio == null) return;

        OrganismoCesionario organismoCesionario = getOrganismoCesionarioAmbCif(cif);
        List<ServicioOrganismoCesionario> serviciosOrganismoCesionario = getServicioOrganismoCesionarioDao().select(servicio, organismoCesionario);

        // Crea els serviciosOrganismoCesionario que no existeixen, o actualitza la clau en cas necessari
        ServicioOrganismoCesionario serveiOrganisme = getServeiEnOrganisme(servei, serviciosOrganismoCesionario);
        ClavePrivada clavePrivada = aliesClauFirmaEntitat != null ? getClavePrivadaDao().selectByAlias(aliesClauFirmaEntitat) : null;
        if (clavePrivada == null) {
            clavePrivada = servicio.getClaveFirma();
        }

        if (serveiOrganisme == null) {
            ServicioOrganismoCesionario servicioOrganismo = new ServicioOrganismoCesionario();
            servicioOrganismo.setOrganismo(organismoCesionario);
            servicioOrganismo.setServicio(servicio);
            servicioOrganismo.setClavePrivada(clavePrivada);
            servicioOrganismo.setFechaAlta(new Date());
            servicioOrganismo.setBloqueado(false);
            getPinbalDao().save(servicioOrganismo);
        } else if (clavePrivada != null) {
            serveiOrganisme.setClavePrivada(clavePrivada);
            getPinbalDao().save(serveiOrganisme);
        }
    }

    private String obtenirCodiCertificat(ServicioOrganismoCesionario servicioOrganismoCesionario) {
        if (servicioOrganismoCesionario != null
                && servicioOrganismoCesionario.getServicio() != null) {
            return servicioOrganismoCesionario.getServicio().getCodCertificado();
        }
        return null;
    }

    private ServicioOrganismoCesionario getServeiEnOrganisme(String codiServei, List<ServicioOrganismoCesionario> servicios) {
        for (ServicioOrganismoCesionario servicio : servicios) {
            if (servicio != null
                    && servicio.getServicio() != null
                    && codiServei.equals(servicio.getServicio().getCodCertificado())) {
                return servicio;
            }
        }
        return null;
    }

    private ClavePrivada getClauSignatura(String servei, String aliesClauFirmaEntitat, ClavePrivada defaultClavePrivada) {
        Boolean certificatPerEntitat = useCertificatPerEntitat(servei);

        // Utilitza la clau per defecte
        if (certificatPerEntitat == null || !certificatPerEntitat) {
            return defaultClavePrivada;
        }

        // Utilitza la clau específica d'entitat, si existeix
        ClavePrivada clavePrivada = getClavePrivadaDao().selectByAlias(aliesClauFirmaEntitat);
        return clavePrivada != null ? clavePrivada : defaultClavePrivada;
    }

    private Boolean useCertificatPerEntitat(String serveiCodi) {
        try {
            return getServeiDao().serveiUseCertificatEntitat(serveiCodi);
        } catch (Exception ex) {
            LOGGER.error("Error getting useCertificatEntitat for service " + serveiCodi, ex);
            return false;
        }
    }

    public void assignarDefaultCertificatAServei(String organismoCif, String codiServei) {

        LOGGER.debug("Assignant certificat der defecte al servei {} per organisme {}", codiServei, organismoCif);

        OrganismoCesionario organismo = getOrganismoCesionarioAmbCif(organismoCif);
        if (organismo == null) {
            throw new IllegalArgumentException("OrganismoCesionario no trobat: " + organismoCif);
        }

        Servicio servicio = getServicioDao().select(codiServei);
        if (servicio == null) {
            throw new IllegalArgumentException("Servicio no trobat: " + codiServei);
        }

        ClavePrivada claveFirma = servicio.getClaveFirma();
        if (claveFirma == null) {
            throw new IllegalArgumentException("ClavePrivada de firma no trobada per servei: " + servicio.getCodCertificado());
        }

        // Buscar ServicioOrganismoCesionario existent
        ServicioOrganismoCesionario servicioOrganismo = null;
        List<ServicioOrganismoCesionario> servicios = getServicioOrganismoCesionarioDao().select(servicio, organismo);
        if (servicios != null && !servicios.isEmpty()) {
            servicioOrganismo = servicios.get(0);
        }

        if (servicioOrganismo == null) {
            // Crear nou
            LOGGER.debug("Creant nou ServicioOrganismoCesionario");
            servicioOrganismo = new ServicioOrganismoCesionario();
            servicioOrganismo.setOrganismo(organismo);
            servicioOrganismo.setServicio(servicio);
            servicioOrganismo.setFechaAlta(new Date());
            servicioOrganismo.setBloqueado(false);
        } else {
            LOGGER.debug("Actualitzant ServicioOrganismoCesionario existent");
        }

        // Assignar el certificat
        servicioOrganismo.setClavePrivada(claveFirma);
        getPinbalDao().save(servicioOrganismo);

        LOGGER.debug("ServicioOrganismoCesionario desat correctament");

    }

    /**
     * Assigna un certificat específic a un servei per un organisme
     */
    public void assignarCertificatAServei(
            String organismoCif,
            String codiServei,
            String certificatAlias) {

        LOGGER.debug("Assignant certificat {} al servei {} per organisme {}", certificatAlias, codiServei, organismoCif);

        OrganismoCesionario organismo = getOrganismoCesionarioAmbCif(organismoCif);
        if (organismo == null) {
            throw new IllegalArgumentException("OrganismoCesionario no trobat: " + organismoCif);
        }

        Servicio servicio = getServicioDao().select(codiServei);
        if (servicio == null) {
            throw new IllegalArgumentException("Servicio no trobat: " + codiServei);
        }

        // Buscar ClavePrivada per alias
        ClavePrivada clavePrivada = null;
        for (ClavePrivada cp : findClavePrivadaAll()) {
            if (certificatAlias.equals(cp.getAlias())) {
                clavePrivada = cp;
                break;
            }
        }

        if (clavePrivada == null) {
            throw new IllegalArgumentException("ClavePrivada no trobada amb alias: " + certificatAlias);
        }

        // Buscar ServicioOrganismoCesionario existent
        List<ServicioOrganismoCesionario> servicios = getServicioOrganismoCesionarioDao().select(servicio, organismo);

        ServicioOrganismoCesionario servicioOrganismo = null;
        for (ServicioOrganismoCesionario so : servicios) {
            if (so.getServicio() != null && codiServei.equals(so.getServicio().getCodCertificado())) {
                servicioOrganismo = so;
                break;
            }
        }

        if (servicioOrganismo == null) {
            // Crear nou
            LOGGER.debug("Creant nou ServicioOrganismoCesionario");
            servicioOrganismo = new ServicioOrganismoCesionario();
            servicioOrganismo.setOrganismo(organismo);
            servicioOrganismo.setServicio(servicio);
            servicioOrganismo.setFechaAlta(new Date());
            servicioOrganismo.setBloqueado(false);
        } else {
            LOGGER.debug("Actualitzant ServicioOrganismoCesionario existent");
        }

        // Assignar el certificat
        servicioOrganismo.setClavePrivada(clavePrivada);
        getPinbalDao().save(servicioOrganismo);

        LOGGER.debug("ServicioOrganismoCesionario desat correctament");
    }

    /**
     * Elimina tots els ServicioOrganismoCesionario per un servei
     */
    public void eliminarSeviciosOrganismoServei(String codiServei) {

        LOGGER.debug("Eliminant tots els ServicioOrganismoCesionario del servei {}", codiServei);

        Servicio servicio = getServicioDao().select(codiServei);
        if (servicio == null) {
            LOGGER.warn("Servicio no trobat: {}", codiServei);
            return;
        }

        // Obtenir tots els organismes
        List<OrganismoCesionario> organismos = getOrganismoCesionarioDao().getAll();

        int eliminats = 0;
        for (OrganismoCesionario organismo : organismos) {
            List<ServicioOrganismoCesionario> servicios = getServicioOrganismoCesionarioDao().select(organismo);

            for (ServicioOrganismoCesionario so : servicios) {
                if (so.getServicio() != null && codiServei.equals(so.getServicio().getCodCertificado())) {
                    getPinbalDao().delete(so);
                    eliminats++;
                }
            }
        }

        LOGGER.debug("Eliminats {} ServicioOrganismoCesionario", eliminats);
    }

    /**
     * Elimina tots els ServicioOrganismoCesionario per un servei
     */
    public void eliminarSeviciosOrganismoOrganisme(String organismoCif) {

        LOGGER.debug("Eliminant tots els ServicioOrganismoCesionario de l'organisme amb cif {}", organismoCif);

        // Obtenir l'organisme
        OrganismoCesionario organismo = getOrganismoCesionarioDao().select(organismoCif);
        if (organismo == null) {
            LOGGER.warn("Organisme no trobat: {}", organismoCif);
            return;
        }

        // Obtenir tots els serveis
        List<ServicioOrganismoCesionario> servicios = getServicioOrganismoCesionarioDao().select(organismo);
        if (servicios == null || servicios.isEmpty()) {
            return;
        }

        int eliminats = 0;
        for (ServicioOrganismoCesionario so : servicios) {
            getPinbalDao().delete(so);
            eliminats++;
        }

        LOGGER.debug("Eliminats {} ServicioOrganismoCesionario", eliminats);
    }

    /**
     * Elimina tots els ServicioOrganismoCesionario per un organisme i servei
     */
    public void eliminarServicioOrganismo(
            String organismoCif,
            String codiServei) {

        LOGGER.debug("Eliminant tots els ServicioOrganismoCesionario del servei {} per l'organisme {}", codiServei, organismoCif);

        Servicio servicio = getServicioDao().select(codiServei);
        if (servicio == null) {
            LOGGER.warn("Servicio no trobat: {}", codiServei);
            return;
        }

        // Obtenir l'organisme
        OrganismoCesionario organismo = getOrganismoCesionarioDao().select(organismoCif);

        List<ServicioOrganismoCesionario> servicios = getServicioOrganismoCesionarioDao().select(organismo);

        int eliminats = 0;
        for (ServicioOrganismoCesionario so : servicios) {
            if (so.getServicio() != null && codiServei.equals(so.getServicio().getCodCertificado())) {
                getPinbalDao().delete(so);
                eliminats++;
            }
        }

        LOGGER.debug("Eliminats {} ServicioOrganismoCesionario", eliminats);
    }

    /**
     * Obté tots els ServicioOrganismoCesionario per un servei
     */
    public List<ServicioOrganismoCesionario> getServiciosOrganismoPorServei(String codiServei) {

        List<ServicioOrganismoCesionario> result = new ArrayList<>();

        Servicio servicio = getServicioDao().select(codiServei);
        if (servicio == null) {
            return result;
        }

        List<OrganismoCesionario> organismos = getOrganismoCesionarioDao().getAll();

        for (OrganismoCesionario organismo : organismos) {
            List<ServicioOrganismoCesionario> servicios =
                    getServicioOrganismoCesionarioDao().select(organismo);

            for (ServicioOrganismoCesionario so : servicios) {
                if (so.getServicio() != null &&
                        codiServei.equals(so.getServicio().getCodCertificado())) {
                    result.add(so);
                }
            }
        }

        return result;
    }






	private static final String PROP_PREFIX = "es.caib.pinbal.scsp.";

	public static final String NAMESPACE_DATOS_ESPECIFICOS = "http://intermediacion.redsara.es/scsp/esquemas/datosespecificos";
	/** Codi d'error propi de PINBAL (no pertany al catàleg SCSP) per a dades específiques sense el namespace requerit. */
	public static final String CODI_ERROR_NAMESPACE_DADES_ESPECIFIQUES = "PBL_DE_NS";
	public void copiarPropertiesToDb(Properties props) {
		LOGGER.debug("Copiant les propietats cap a la taula core_parametro_configuracion");
		for (Object key: props.keySet()) {
			String prop = (String)key;
			if (prop.startsWith(PROP_PREFIX)) {
				String valor = props.getProperty(prop);
				String propNoPrefix = prop.substring(PROP_PREFIX.length());
				if (propNoPrefix.startsWith("keystore")) {
					ParametroConfiguracion paramDb = getParametroConfiguracionDao().select(propNoPrefix);
					boolean equal = false;
					if (paramDb != null)
						equal = ObjectUtils.equals(valor, paramDb.getValor());
					else
						equal = valor == null;
					if (!equal)
						LOGGER.error("El valor de la propietat " + propNoPrefix + " difereix entre el fitxer de properties i la base de dades");
				} else {
					ParametroConfiguracion param = new ParametroConfiguracion();
					param.setNombre(propNoPrefix);
					param.setValor(valor);
					try {
						getParametroConfiguracionDao().save(param);
					} catch (Exception ignored) {
					}
				}
			}
		}
	}

	public String nodeToString(Node node) throws Exception {
		LOGGER.debug("Node to string");
		TransformerFactory transFactory = TransformerFactory.newInstance();
		Transformer transformer = transFactory.newTransformer();
		StringWriter buffer = new StringWriter();
		transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
		transformer.transform(
				new DOMSource(node),
				new StreamResult(buffer));
		return buffer.toString();
	}



	/**
	 * ClienteUnico (SCSP 5.x) rebutja els DatosEspecificos que no tenen cap node amb el namespace
	 * NAMESPACE_DATOS_ESPECIFICOS amb el codi d'error 0302, la descripció del qual és
	 * "Certificado caducado". Es fa la mateixa comprovació abans d'enviar la petició per
	 * poder retornar un missatge d'error que indiqui la causa real.
	 */
	void verificarNamespaceDadesEspecifiques(Peticion peticion) throws ScspException {
		if (peticion.getSolicitudes() == null)
			return;
		for (SolicitudTransmision solicitud: peticion.getSolicitudes().getSolicitudTransmision()) {
			if (!(solicitud.getDatosEspecificos() instanceof Element))
				continue;
			Element datosEspecificos = (Element)solicitud.getDatosEspecificos();
			if (!datosEspecificos.hasChildNodes())
				continue;
			NodeList nodesAmbNamespace;
			try {
				nodesAmbNamespace = (NodeList)XPathFactory.newInstance().newXPath().evaluate(
						"//*[namespace-uri() = '" + NAMESPACE_DATOS_ESPECIFICOS + "']",
						datosEspecificos,
						XPathConstants.NODESET);
			} catch (XPathExpressionException ex) {
				throw new ScspException("Error verificant el namespace de les dades específiques: " + ex.getMessage(), ex, CODI_ERROR_NAMESPACE_DADES_ESPECIFIQUES);
			}
			if (nodesAmbNamespace.getLength() == 0) {
				String namespaceTrobat = datosEspecificos.getNamespaceURI() != null ? datosEspecificos.getNamespaceURI() : datosEspecificos.getAttribute("xmlns");
				String codiServei = peticion.getAtributos() != null ? peticion.getAtributos().getCodigoCertificado() : null;
				String missatge = "Les dades específiques del servei " + codiServei + " no tenen el namespace '" +
						NAMESPACE_DATOS_ESPECIFICOS + "' requerit per la llibreria SCSP (namespace trobat: '" +
						(namespaceTrobat == null || namespaceTrobat.isEmpty() ? "cap" : namespaceTrobat) + "')";
				LOGGER.error(missatge);
				throw new ScspException(missatge, CODI_ERROR_NAMESPACE_DADES_ESPECIFIQUES);
			}
		}
	}

	public Peticion crearPeticion(
			String idPeticion,
			List<Solicitud> solicituds,
			boolean gestioXsdActiva,
			boolean iniDadesEspecifiques,
			List<String> pathCampsInicialitzar,
			boolean addDadesEspecifiques) throws Exception {
		String serveiCodi = solicituds.get(0).getServeiCodi();
		Peticion peticion = new Peticion();
		// Afegeix les sol·licituds
		Solicitudes solicitudes = new Solicitudes();
		int indexSolicitud = 1;
		for (Solicitud solicitud: solicituds) {
			solicitudes.getSolicitudTransmision().add(
					crearSolicitudTransmision(
							idPeticion,
							solicituds.size(),
							solicitud,
							indexSolicitud++,
							gestioXsdActiva,
							iniDadesEspecifiques,
							pathCampsInicialitzar,
							addDadesEspecifiques));
		}
		peticion.setSolicitudes(solicitudes);
		// Afegeix els atributs
		Atributos atributos = new Atributos();
		atributos.setCodigoCertificado(serveiCodi);
		atributos.setIdPeticion(idPeticion);
		String timeStamp = DateUtils.parseISO8601(new Date());
		atributos.setTimeStamp(timeStamp);
		atributos.setNumElementos(peticion.getSolicitudes().getSolicitudTransmision().size());
		peticion.setAtributos(atributos);
		return peticion;
	}

	public String generaPeticioXml(Peticion peticio) throws Exception {
		return getXmlHelper().generatePeticioXml(peticio);
	}

	private SolicitudTransmision crearSolicitudTransmision(
			String idPeticion,
			int numSolicitudes,
			Solicitud solicitud,
			int index,
			boolean gestioXsdActiva,
			boolean iniDadesEspecifiques,
			List<String> pathCampsInicialitzar,
			boolean addDadesEspecifiques) throws Exception {
		SolicitudTransmision st = new SolicitudTransmision();
		DatosGenericos datosGenericos = new DatosGenericos();
		Emisor beanEmisor = new Emisor();
		beanEmisor.setNifEmisor(getCifEmisor(solicitud.getServeiCodi()));
		beanEmisor.setNombreEmisor(getNombreEmisor(solicitud.getServeiCodi()));
		datosGenericos.setEmisor(beanEmisor);
		Solicitante solicitante = new Solicitante();
		datosGenericos.setSolicitante(solicitante);
		solicitante.setIdentificadorSolicitante(solicitud.getSolicitantIdentificacio());
		solicitante.setNombreSolicitante(solicitud.getSolicitantNom());
		solicitante.setFinalidad(generarFinalidad(solicitud));
		if (solicitud.getConsentiment().equals(Consentiment.Si))
			solicitante.setConsentimiento(Consentimiento.SI);
		else
			solicitante.setConsentimiento(Consentimiento.LEY);
		Funcionario funcionario = new Funcionario();
		funcionario.setNombreCompletoFuncionario(solicitud.getFuncionariNom());
		funcionario.setNifFuncionario(solicitud.getFuncionariNif());
		solicitante.setFuncionario(funcionario);
		Procedimiento procedimiento = new Procedimiento();
		procedimiento.setCodProcedimiento(solicitud.getProcedimentCodi());
		procedimiento.setNombreProcedimiento(solicitud.getProcedimentNom());
		if (solicitud.getProcedimentValorCampAutomatizado() != null) {
			procedimiento.setAutomatizado(
					solicitud.getProcedimentValorCampAutomatizado() ? "S" : "N");
		}
		if (solicitud.getProcedimentValorCampClaseTramite() != null) {
			procedimiento.setClaseTramite(solicitud.getProcedimentValorCampClaseTramite().intValue());
		}
		solicitante.setProcedimiento(procedimiento);
		solicitante.setUnidadTramitadora(solicitud.getUnitatTramitadora());
		if (getXmlHelper().hasCodigoUnidadTramitadora(
				getServicioDao().select(solicitud.getServeiCodi()),
				gestioXsdActiva)) {
			solicitante.setCodigoUnidadTramitadora(solicitud.getUnitatTramitadoraCodi());
		} else {
			solicitante.setCodigoUnidadTramitadora(null);
		}
		if (solicitud.getExpedientId() != null && solicitud.getExpedientId().length() > 0)
			solicitante.setIdExpediente(solicitud.getExpedientId());
		datosGenericos.setTitular(new Titular());
		if (solicitud.getTitularDocument() != null && solicitud.getTitularDocument().length() > 0) {
			if (solicitud.getTitularDocumentTipus() != null) {
				if (DocumentTipus.CIF.equals(solicitud.getTitularDocumentTipus()))
					datosGenericos.getTitular().setTipoDocumentacion(TipoDocumentacion.CIF);
				else if (DocumentTipus.NIF.equals(solicitud.getTitularDocumentTipus()))
					datosGenericos.getTitular().setTipoDocumentacion(TipoDocumentacion.NIF);
				else if (DocumentTipus.DNI.equals(solicitud.getTitularDocumentTipus()))
					datosGenericos.getTitular().setTipoDocumentacion(TipoDocumentacion.DNI);
				else if (DocumentTipus.Passaport.equals(solicitud.getTitularDocumentTipus()))
					datosGenericos.getTitular().setTipoDocumentacion(TipoDocumentacion.PASAPORTE);
				else if (DocumentTipus.NIE.equals(solicitud.getTitularDocumentTipus()))
					datosGenericos.getTitular().setTipoDocumentacion(TipoDocumentacion.NIE);
			}
			datosGenericos.getTitular().setDocumentacion(solicitud.getTitularDocument());
		}
		if (solicitud.getTitularNom() != null && solicitud.getTitularNom().length() > 0)
			datosGenericos.getTitular().setNombre(solicitud.getTitularNom());
		if (solicitud.getTitularLlinatge1() != null && solicitud.getTitularLlinatge1().length() > 0)
			datosGenericos.getTitular().setApellido1(solicitud.getTitularLlinatge1());
		if (solicitud.getTitularLlinatge2() != null && solicitud.getTitularLlinatge2().length() > 0)
			datosGenericos.getTitular().setApellido2(solicitud.getTitularLlinatge2());
		if (solicitud.getTitularNomComplet() != null && solicitud.getTitularNomComplet().length() > 0)
			datosGenericos.getTitular().setNombreCompleto(solicitud.getTitularNomComplet());
		datosGenericos.setTransmision(new Transmision());
		datosGenericos.getTransmision().setCodigoCertificado(solicitud.getServeiCodi());
		String timeStamp = DateUtils.parseISO8601(new Date());
		datosGenericos.getTransmision().setFechaGeneracion(timeStamp);
		datosGenericos.getTransmision().setIdSolicitud(
				getIdSolicitud(
						idPeticion,
						numSolicitudes,
						index));
		st.setDatosGenericos(datosGenericos);
		if (solicitud.getDadesEspecifiquesElement() != null) {
			st.setDatosEspecificos(solicitud.getDadesEspecifiquesElement());
		}
		boolean ambDadesEspecifiquesMap = solicitud.getDadesEspecifiquesMap() != null && solicitud.getDadesEspecifiquesMap().size() > 0;
		// Si el servei està configurat per incloure sempre el node de dades específiques, es genera
		// encara que no s'hagi informat cap dada. Amb SCSP 5 el xifrat de la petició requereix que
		// el node DatosEspecificos existeixi.
		boolean dadesEspecifiquesBuides = solicitud.getDadesEspecifiquesElement() == null && addDadesEspecifiques;
		if (ambDadesEspecifiquesMap || dadesEspecifiquesBuides) {
			st.setDatosEspecificos(
					getXmlHelper().crearDadesEspecifiques(
							getServicioDao().select(solicitud.getServeiCodi()),
							ambDadesEspecifiquesMap ? solicitud.getDadesEspecifiquesMap() : new HashMap<String, Object>(),
							gestioXsdActiva,
							iniDadesEspecifiques,
							pathCampsInicialitzar,
							addDadesEspecifiques));
		}
		return st;
	}

	private String getIdSolicitud(
			String idPeticion,
			int numSolicitudes,
			int index) {
		if (numSolicitudes == 1) {
			// Si la petició només te una sol·licitud posam com a id de sol·licitud
			// el mateix id que la petició. Això és per evitar que alguns serveis
			// donin el següent error:
			// [0417] El identificador de peticion y el de solicitud no coinciden
			return idPeticion;
		} else {
			return String.format("%06d", index);
		}
	}

	public Emisor getEmisor(String certificado) {
		configurarAccesScsp();
		ServicioDao servicioDao = (ServicioDao)applicationContext.getBean("servicioDao");
		Servicio servicio = servicioDao.select(certificado);
		String cifEmisor = servicio.getEmisor().getCif();

		EmisorCertificadoDao emisorCertificadoDao = (EmisorCertificadoDao)applicationContext.getBean("emisorCertificadoDao");
		EmisorCertificado emisorCertificado = emisorCertificadoDao.selectByCif(cifEmisor);
		String nombreEmisor = emisorCertificado.getNombre();

		Emisor emisor = new Emisor();
		emisor.setNifEmisor(cifEmisor);
		emisor.setNombreEmisor(nombreEmisor);
		return emisor;
	}

	private String getCifEmisor(String certificado) {
		configurarAccesScsp();
		ServicioDao servicioDao = (ServicioDao)applicationContext.getBean("servicioDao");
		Servicio servicio = servicioDao.select(certificado);
		return servicio.getEmisor().getCif();
	}
	private String getNombreEmisor(String certificado) {
		String cifEmisor = getCifEmisor(certificado);
		EmisorCertificadoDao emisorCertificadoDao = (EmisorCertificadoDao)applicationContext.getBean("emisorCertificadoDao");
		EmisorCertificado emisorCertificado = emisorCertificadoDao.selectByCif(cifEmisor);
		return emisorCertificado.getNombre();
	}
	private String generarFinalidad(Solicitud solicitud) {
		if (StringUtils.isBlank(solicitud.getFinalitat())) {
			return solicitud.getProcedimentCodi();
		}
		return solicitud.getFinalitat();
	}

	private ResultatEnviamentPeticio getResultatEnviamentPeticio(
			String idPeticion) throws ScspException {
		ResultatEnviamentPeticio resultat = new ResultatEnviamentPeticio();
		PeticionRespuesta peticionRespuesta = getPeticionRespuestaDao().select(idPeticion);
		if (peticionRespuesta == null) {
			resultat.setErrorRecepcio(true);
			resultat.setEstatDescripcio("No s'ha pogut obtenir la resposta de la petició amb id " + idPeticion);
			return resultat;
		}
		resultat.setEstatCodi(peticionRespuesta.getEstado());
		resultat.setTer(peticionRespuesta.getTer());
		resultat.setErrorRecepcio(!peticionRespuesta.getEstado().startsWith("00"));
		if (resultat.isErrorRecepcio()) {
			String errorDescripcio = peticionRespuesta.getError();
			CodigoError codigoError = getErrorDao().select(peticionRespuesta.getEstado());
			if (codigoError != null) {
				errorDescripcio = MessageFormat.format(codigoError.getDescripcion(), new Object[] {"", "", "", "", ""}) + " (" + peticionRespuesta.getError() + ")";
			} else {
				errorDescripcio = peticionRespuesta.getError();
			}
			resultat.setEstatDescripcio(errorDescripcio);
		} else {
			resultat.setEstatDescripcio(peticionRespuesta.getError());
		}
		List<es.scsp.common.domain.core.Transmision> transmisiones = getTransmisionDao().select(peticionRespuesta);
		if (transmisiones != null) {
			// Ordenar les transmissions per idSolicitud per garantir un ordre consistent
			Collections.sort(transmisiones, new Comparator<es.scsp.common.domain.core.Transmision>() {
				public int compare(es.scsp.common.domain.core.Transmision o1, es.scsp.common.domain.core.Transmision o2) {
					return o1.getIdSolicitud().compareTo(o2.getIdSolicitud());
				}
			});
			String[] idsSolicituds = new String[transmisiones.size()];
			int i = 0;
			for (es.scsp.common.domain.core.Transmision transmision: transmisiones) {
				idsSolicituds[i++] = transmision.getIdSolicitud();
			}
			resultat.setIdsSolicituds(idsSolicituds);
		}
		return resultat;
	}

	private es.scsp.common.domain.core.Transmision getTransmision(
			String idPeticion,
			String idSolicitud) throws ScspException {
		PeticionRespuesta peticionRespuesta = getPeticionRespuestaDao().select(idPeticion);
		es.scsp.common.domain.core.Transmision transmision = getTransmisionDao().select(
				peticionRespuesta,
				idSolicitud);
		return transmision;
	}

	private es.scsp.common.domain.core.Transmision getPrimeraTransmision(
			String idPeticion) throws ScspException {
		PeticionRespuesta peticionRespuesta = getPeticionRespuestaDao().select(idPeticion);
		List<es.scsp.common.domain.core.Transmision> transmisions = getTransmisionDao().select(peticionRespuesta);
		if (transmisions != null && !transmisions.isEmpty())
			return transmisions.get(0);
		else
			return null;
	}

	private String getXmlPeticion(
			String idPeticion) throws Exception {
		PeticionRespuesta peticionRespuesta = getPeticionRespuestaDao().select(idPeticion);
		Token token = getTokenDao().select(
				getTipoMensajeDao().select(TipoMensaje.PETICION),
				peticionRespuesta);
		if (token != null) {
			return getXmlHelper().getXmlPeticion(
					token.getDatos(),
					idPeticion);
		} else {
			return null;
		}
	}

	private String getXmlSolicitudTransmision(
			String idPeticion,
			String idSolicitud) throws Exception {
		PeticionRespuesta peticionRespuesta = getPeticionRespuestaDao().select(idPeticion);
		Token token = getTokenDao().select(
				getTipoMensajeDao().select(TipoMensaje.PETICION),
				peticionRespuesta);
		if (token != null) {
			return getXmlHelper().getXmlSolicitudTransmision(
					token.getDatos(),
					idSolicitud);
		} else {
			return null;
		}
	}

	private String getXmlTransmisionDatos(
			String idPeticion,
			String idSolicitud) throws ScspException {
		es.scsp.common.domain.core.Transmision transmision = getTransmision(
				idPeticion,
				idSolicitud);
		if (transmision != null)
			return transmision.getXmlTransmision();
		else
			return null;
	}

	private OrganismoCesionario getOrganismoCesionarioAmbCif(
			String cif) {
		List<OrganismoCesionario> organismos = getOrganismoCesionarioDao().getAll();
		for (OrganismoCesionario organismo: organismos) {
			if (cif.equals(organismo.getCif())) {
				return organismo;
			}
		}
		return null;
	}

	private ServicioDao getServicioDao() {
		configurarAccesScsp();
		return (ServicioDao)applicationContext.getBean("servicioDao");
	}
	private EmisorCertificadoDao getEmisorCertificadoDao() {
		configurarAccesScsp();
		return (EmisorCertificadoDao)applicationContext.getBean("emisorCertificadoDao");
	}
	private ClavePublicaDao getClavePublicaDao() {
		configurarAccesScsp();
		return (ClavePublicaDao)applicationContext.getBean("clavePublicaDao");
	}
	private ClavePrivadaDao getClavePrivadaDao() {
		configurarAccesScsp();
		return (ClavePrivadaDao)applicationContext.getBean("clavePrivadaDao");
	}
	private PeticionRespuestaDao getPeticionRespuestaDao() {
		configurarAccesScsp();
		return (PeticionRespuestaDao)applicationContext.getBean("peticionRespuestaDao");
	}
	private TransmisionDao getTransmisionDao() {
		configurarAccesScsp();
		return (TransmisionDao)applicationContext.getBean("transmisionDao");
	}
	private ParametroConfiguracionDao getParametroConfiguracionDao() {
		configurarAccesScsp();
		return (ParametroConfiguracionDao)applicationContext.getBean("parametroConfiguracionDao");
	}
	private TipoMensajeDao getTipoMensajeDao() {
		configurarAccesScsp();
		return (TipoMensajeDao)applicationContext.getBean("tipoMensajeDao");
	}
	private TokenDao getTokenDao() {
		configurarAccesScsp();
		return (TokenDao)applicationContext.getBean("tokenDao");
	}
	private OrganismoCesionarioDao getOrganismoCesionarioDao() {
		configurarAccesScsp();
		return (OrganismoCesionarioDao)applicationContext.getBean("organismoCesionarioDao");
	}
	private ServicioOrganismoCesionarioDao getServicioOrganismoCesionarioDao() {
		configurarAccesScsp();
		return (ServicioOrganismoCesionarioDao)applicationContext.getBean("servicioOrganismoCesionarioDao");
	}
	private PinbalDao getPinbalDao() {
		configurarAccesScsp();
		return (PinbalDao)applicationContext.getBean("pinbalDao");
	}
	private ErrorDao getErrorDao() {
		configurarAccesScsp();
		return (ErrorDao)applicationContext.getBean("errorDao");
	}
    private ServeiDao getServeiDao() {
        configurarAccesScsp();
        return (ServeiDao)applicationContext.getBean("serveiDao");
    }

	private ClienteUnico getClienteUnico() {
		configurarAccesScsp();
		// Utilitzar la factory per obtenir la instància correcta segons el perfil actiu
		ClienteUnicoFactory factory = (ClienteUnicoFactory)applicationContext.getBean(ClienteUnicoFactory.class);
		return factory.getClienteUnico();
	}

	private JustificantArbreHelper getJustificantArbrehelper() {
		if (justificantArbrehelper == null) {
			justificantArbrehelper = new JustificantArbreHelper();
			justificantArbrehelper.setMessageSource(messageSource);
		}
		return justificantArbrehelper;
	}
	private XmlHelper getXmlHelper() {
		if (xmlHelper == null) {
			xmlHelper = new XmlHelper();
		}
		return xmlHelper;
	}

	private static boolean accesScspConfigurat = false;
	private synchronized void configurarAccesScsp() {
		try {
			if (!accesScspConfigurat) {
				// Configuració del StaticContextSupport
				StaticContextSupport.setContextInstance(applicationContext);
				accesScspConfigurat = true;
			}
		} catch (ScspException ex) {
			// StaticContextSupport ja estava configurat
			accesScspConfigurat = true;
		}
	}

	private static final Logger LOGGER = LoggerFactory.getLogger(ScspHelper.class);

}
