/**
 *
 */
package es.caib.pinbal.api.interna.controller.recobriment.v2;

import io.swagger.v3.oas.annotations.Hidden;
import es.caib.pinbal.api.interna.controller.PinbalHalRestController;
import es.caib.pinbal.api.interna.openapi.interficies.recobriment.v2.RecobrimentRestV2Intf;
import es.caib.pinbal.client.procediments.ProcedimentBasic;
import es.caib.pinbal.client.recobriment.model.ScspJustificante;
import es.caib.pinbal.client.recobriment.v2.DadaEspecifica;
import es.caib.pinbal.client.recobriment.v2.DadaEspecificaBasic;
import es.caib.pinbal.client.recobriment.v2.Entitat;
import es.caib.pinbal.client.recobriment.v2.EstatEnum;
import es.caib.pinbal.client.recobriment.v2.GrupDadesEspecifiques;
import es.caib.pinbal.client.recobriment.v2.PeticioAsincrona;
import es.caib.pinbal.client.recobriment.v2.PeticioConfirmacioAsincrona;
import es.caib.pinbal.client.recobriment.v2.PeticioRespostaAsincrona;
import es.caib.pinbal.client.recobriment.v2.PeticioRespostaSincrona;
import es.caib.pinbal.client.recobriment.v2.PeticioSincrona;
import es.caib.pinbal.client.recobriment.v2.Regla;
import es.caib.pinbal.client.recobriment.v2.ValorEnum;
import es.caib.pinbal.client.serveis.ServeiBasic;
import es.caib.pinbal.logic.intf.dto.apiresponse.ServiceExecutionException;
import es.caib.pinbal.logic.intf.service.RecobrimentService;
import es.caib.pinbal.logic.intf.service.exception.AccessDenegatException;
import es.caib.pinbal.logic.intf.service.exception.ConsultaNotFoundException;
import es.caib.pinbal.logic.intf.service.exception.EntitatNotFoundException;
import es.caib.pinbal.logic.intf.service.exception.ProcedimentNotFoundException;
import es.caib.pinbal.logic.intf.service.exception.RecobrimentLimitSuperatException;
import es.caib.pinbal.logic.intf.service.exception.ResourceNotFoundException;
import es.caib.pinbal.logic.intf.service.exception.ServeiCampNotFoundException;
import es.caib.pinbal.logic.intf.service.exception.ServeiNotFoundException;
import es.caib.pinbal.logic.intf.service.exception.ServeiRespostaNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UrlPathHelper;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Controlador pel servei REST de recobriment.
 *
 * @author Limit Tecnologies <limit@limit.es>
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/recobriment/v2")
public class RecobrimentRestV2Controller extends PinbalHalRestController implements RecobrimentRestV2Intf {


	private final RecobrimentService recobrimentService;

	// Obtencio de entitats
	// /////////////////////////////////////////////////////////////

	/**
	 * Si es modifica aquest endpoint, actualitzar també la documentació OpenAPI
	 * definida a la interfície RecobrimentRestV2Intf.
	 */
	@Override
	@RequestMapping(value = "/entitats", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<List<Entitat>> getEntitats() {
		try {
			List<Entitat> entitats = recobrimentService.getEntitats();

			if (entitats == null || entitats.isEmpty() ) {
				return new ResponseEntity<List<Entitat>>(HttpStatus.NO_CONTENT);
			}
			return new ResponseEntity<List<Entitat>>(entitats, HttpStatus.OK);
		} catch (AccessDeniedException | AccessDenegatException ade) {
			throw new AccessDenegatException(Arrays.asList("PBL_WS"));
		} catch (Exception ex) {
			if (isEjbAccessDenegat(ex)) {
				throw new AccessDenegatException(Arrays.asList("PBL_WS"));
			}
			log.error("Error obtenint les entitats", ex);
			throw new ServiceExecutionException(ex.getMessage(), ex);
		}
	}

	// Obtencio de procediments
	// /////////////////////////////////////////////////////////////

	/**
	 * Si es modifica aquest endpoint, actualitzar també la documentació OpenAPI
	 * definida a la interfície RecobrimentRestV2Intf.
	 */
	@Override
	@RequestMapping(value = "/entitats/{entitatCodi}/procediments", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<List<ProcedimentBasic>> getProcediments(@PathVariable("entitatCodi") String entitatCodi) {
		try {
			List<ProcedimentBasic> procediments = recobrimentService.getProcediments(entitatCodi);

			if (procediments == null || procediments.isEmpty() ) {
				return new ResponseEntity<>(HttpStatus.NO_CONTENT);
			}
			return new ResponseEntity<>(procediments, HttpStatus.OK);
		} catch (EntitatNotFoundException e) {
			throw new ResourceNotFoundException(e.getDefaultMessage(), e);
		} catch (AccessDeniedException | AccessDenegatException ade) {
			throw new AccessDenegatException(Arrays.asList("PBL_WS"));
		} catch (Exception ex) {
			if (isEjbAccessDenegat(ex)) {
				throw new AccessDenegatException(Arrays.asList("PBL_WS"));
			}
			log.error("Error obtenint els procediments", ex);
			throw new ServiceExecutionException(ex.getMessage(), ex);
		}
	}

	// Obtenció de serveis
	// /////////////////////////////////////////////////////////////

	/**
	 * Si es modifica aquest endpoint, actualitzar també la documentació OpenAPI
	 * definida a la interfície RecobrimentRestV2Intf.
	 */
	@Override
	@RequestMapping(value = "/serveis", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<List<ServeiBasic>> getServeis(
			@RequestParam(name = "ambPermisos", required = false, defaultValue = "false") boolean ambPermisos) {
		try {
			List<ServeiBasic> serveis = recobrimentService.getServeis(ambPermisos);

			if (serveis == null || serveis.isEmpty() ) {
				return new ResponseEntity<>(HttpStatus.NO_CONTENT);
			}
			return new ResponseEntity<>(serveis, HttpStatus.OK);
		} catch (AccessDeniedException | AccessDenegatException ade) {
			throw new AccessDenegatException(Arrays.asList("PBL_WS"));
		} catch (Exception ex) {
			if (isEjbAccessDenegat(ex)) {
				throw new AccessDenegatException(Arrays.asList("PBL_WS"));
			}
			log.error("Error obtenint els serveis", ex);
			throw new ServiceExecutionException(ex.getMessage(), ex);
		}
	}

	/**
	 * Si es modifica aquest endpoint, actualitzar també la documentació OpenAPI
	 * definida a la interfície RecobrimentRestV2Intf.
	 */
	@Override
	@RequestMapping(value = "/entitats/{entitatCodi}/serveis", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<List<ServeiBasic>> getServeisPerEntitat(
			@PathVariable("entitatCodi") String entitatCodi,
			@RequestParam(name = "ambPermisos", required = false, defaultValue = "false") boolean ambPermisos) {
		try {
			List<ServeiBasic> serveis = recobrimentService.getServeisByEntitat(entitatCodi, ambPermisos);

			if (serveis == null || serveis.isEmpty() ) {
				return new ResponseEntity<>(HttpStatus.NO_CONTENT);
			}
			return new ResponseEntity<>(serveis, HttpStatus.OK);
		} catch (EntitatNotFoundException e) {
			throw new ResourceNotFoundException(e.getDefaultMessage(), e);
		} catch (AccessDeniedException | AccessDenegatException ade) {
			throw new AccessDenegatException(Arrays.asList("PBL_WS"));
		} catch (Exception ex) {
			if (isEjbAccessDenegat(ex)) {
				throw new AccessDenegatException(Arrays.asList("PBL_WS"));
			}
			log.error("Error obtenint els serveis per entitat", ex);
			throw new ServiceExecutionException(ex.getMessage(), ex);
		}
	}

	/**
	 * Si es modifica aquest endpoint, actualitzar també la documentació OpenAPI
	 * definida a la interfície RecobrimentRestV2Intf.
	 */
	@Override
	@RequestMapping(value = "/entitats/{entitatCodi}/procediments/{procedimentCodi}/serveis", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<List<ServeiBasic>> getServeisPerProcediment(
			@PathVariable("entitatCodi") String entitatCodi,
			@PathVariable("procedimentCodi") String procedimentCodi,
			@RequestParam(name = "ambPermisos", required = false, defaultValue = "false") boolean ambPermisos) {
		try {
			List<ServeiBasic> serveis = recobrimentService.getServeisByProcediment(entitatCodi, procedimentCodi, ambPermisos);

			if (serveis == null || serveis.isEmpty() ) {
				return new ResponseEntity<>(HttpStatus.NO_CONTENT);
			}
			return new ResponseEntity<>(serveis, HttpStatus.OK);
		} catch (ProcedimentNotFoundException e) {
			throw new ResourceNotFoundException(e.getDefaultMessage(), e);
		} catch (AccessDeniedException | AccessDenegatException ade) {
			throw new AccessDenegatException(Arrays.asList("PBL_WS"));
		} catch (Exception ex) {
			if (isEjbAccessDenegat(ex)) {
				throw new AccessDenegatException(Arrays.asList("PBL_WS"));
			}
			log.error("Error obtenint els serveis per procediment", ex);
			throw new ServiceExecutionException(ex.getMessage(), ex);
		}
	}

	// Obtenció de dades específiques
	// /////////////////////////////////////////////////////////////

	/**
	 * Si es modifica aquest endpoint, actualitzar també la documentació OpenAPI
	 * definida a la interfície RecobrimentRestV2Intf.
	 */
	@Override
	@RequestMapping(value = "/serveis/{serveiCodi}/dadesEspecifiques", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<List<DadaEspecifica>> getDadesEspecifiques(@PathVariable("serveiCodi") String serveiCodi) {
		try {
			List<DadaEspecifica> dadesEspecifiques = recobrimentService.getDadesEspecifiquesByServei(serveiCodi);

			if (dadesEspecifiques == null || dadesEspecifiques.isEmpty()) {
				return new ResponseEntity<>(HttpStatus.NO_CONTENT);
			}
			return new ResponseEntity<>(dadesEspecifiques, HttpStatus.OK);
		} catch (ServeiNotFoundException e) {
			throw new ResourceNotFoundException(e.getDefaultMessage(), e);
		} catch (AccessDeniedException | AccessDenegatException ade) {
			throw new AccessDenegatException(Arrays.asList("PBL_WS"));
		} catch (Exception ex) {
			if (isEjbAccessDenegat(ex)) {
				throw new AccessDenegatException(Arrays.asList("PBL_WS"));
			}
			log.error("Error obtenint les dades especifiques del servei " + serveiCodi, ex);
			throw new ServiceExecutionException(ex.getMessage(), ex);
		}
	}

	/**
	 * Si es modifica aquest endpoint, actualitzar també la documentació OpenAPI
	 * definida a la interfície RecobrimentRestV2Intf.
	 */
	@Override
	@RequestMapping(value = "/serveis/{serveiCodi}/grups", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<List<GrupDadesEspecifiques>> getGrups(@PathVariable("serveiCodi") String serveiCodi) {
		try {
			List<GrupDadesEspecifiques> grups = recobrimentService.getGrupsByServei(serveiCodi);

			if (grups == null || grups.isEmpty()) {
				return new ResponseEntity<>(HttpStatus.NO_CONTENT);
			}
			return new ResponseEntity<>(grups, HttpStatus.OK);
		} catch (ServeiNotFoundException e) {
			throw new ResourceNotFoundException(e.getDefaultMessage(), e);
		} catch (AccessDeniedException | AccessDenegatException ade) {
			throw new AccessDenegatException(Arrays.asList("PBL_WS"));
		} catch (Exception ex) {
			if (isEjbAccessDenegat(ex)) {
				throw new AccessDenegatException(Arrays.asList("PBL_WS"));
			}
			log.error("Error obtenint els grups del servei " + serveiCodi, ex);
			throw new ServiceExecutionException(ex.getMessage(), ex);
		}
	}

	/**
	 * Si es modifica aquest endpoint, actualitzar també la documentació OpenAPI
	 * definida a la interfície RecobrimentRestV2Intf.
	 */
	@Override
	@RequestMapping(value = "/serveis/{serveiCodi}/regles", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<List<Regla>> getRegles(@PathVariable("serveiCodi") String serveiCodi) {
		try {
			List<Regla> regles = recobrimentService.getReglesByServei(serveiCodi);

			if (regles == null || regles.isEmpty()) {
				return new ResponseEntity<>(HttpStatus.NO_CONTENT);
			}
			return new ResponseEntity<>(regles, HttpStatus.OK);
		} catch (ServeiNotFoundException e) {
			throw new ResourceNotFoundException(e.getDefaultMessage(), e);
		} catch (AccessDeniedException | AccessDenegatException ade) {
			throw new AccessDenegatException(Arrays.asList("PBL_WS"));
		} catch (Exception ex) {
			if (isEjbAccessDenegat(ex)) {
				throw new AccessDenegatException(Arrays.asList("PBL_WS"));
			}
			log.error("Error obtenint les regles del servei " + serveiCodi, ex);
			throw new ServiceExecutionException(ex.getMessage(), ex);
		}
	}

    /**
     * Si es modifica aquest endpoint, actualitzar també la documentació OpenAPI
     * definida a la interfície RecobrimentRestV2Intf.
     */
    @Override
    @RequestMapping(value = "/serveis/{serveiCodi}/dadesEspecifiquesResposta", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<DadaEspecificaBasic>> getDadesEspecifiquesResposta(@PathVariable("serveiCodi") String serveiCodi) {
        try {
            List<DadaEspecificaBasic> dadesEspecifiques = recobrimentService.getDadesEspecifiquesByServeiResposta(serveiCodi);

            if (dadesEspecifiques == null || dadesEspecifiques.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            return new ResponseEntity<>(dadesEspecifiques, HttpStatus.OK);
        } catch (ServeiNotFoundException e) {
            throw new ResourceNotFoundException(e.getDefaultMessage(), e);
        } catch (ServeiRespostaNotFoundException e) {
            throw new ResourceNotFoundException(e.getDefaultMessage(), e);
        } catch (AccessDeniedException | AccessDenegatException ade) {
            throw new AccessDenegatException(Arrays.asList("PBL_WS"));
        } catch (Exception ex) {
            if (isEjbAccessDenegat(ex)) {
                throw new AccessDenegatException(Arrays.asList("PBL_WS"));
            }
            log.error("Error obtenint les dades especifiques del servei " + serveiCodi, ex);
            throw new ServiceExecutionException(ex.getMessage(), ex);
        }
    }

	/**
	 * Si es modifica aquest endpoint, actualitzar també la documentació OpenAPI
	 * definida a la interfície RecobrimentRestV2Intf.
	 */
	@Override
	@Hidden
	@RequestMapping(value = "/serveis/{serveiCodi}/camps/**", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<List<ValorEnum>> getValorsEnum(
			@PathVariable("serveiCodi") String serveiCodi,
			@RequestParam(required = false) String filtre,
			HttpServletRequest request
	) {
		String fullPath = new UrlPathHelper().getPathWithinApplication(request);

		String basePath = "/recobriment/v2/serveis/" + serveiCodi + "/camps";
		if (!fullPath.startsWith(basePath)) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
		String remainingPath = fullPath.substring(basePath.length());
		if (remainingPath.startsWith("/")) {
			remainingPath = remainingPath.substring(1);
		}

		// Verificar si el camí restant està buit per evitar errors
		if (remainingPath.isEmpty()) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}

		// Processar el camí restant (per exemple, dividir-lo o processar-lo segons el format)
		String[] pathSegments = remainingPath.split("/enumerat/");
		if (pathSegments.length != 2) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST); // Camí mal format
		}

		String campCodi = pathSegments[0]; // Primera part abans de "/enumerat/"
		String enumCodi = pathSegments[1]; // Segona part després de "/enumerat/"

		return getValorsEnum(serveiCodi, campCodi, enumCodi, filtre);

	}

	/**
	 * Si es modifica aquest endpoint, actualitzar també la documentació OpenAPI
	 * definida a la interfície RecobrimentRestV2Intf.
	 */
	@Override
	@RequestMapping(value = "/serveis/{serveiCodi}/camps/{campCodi}/enumerat/{enumCodi}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<List<ValorEnum>> getValorsEnum(
			@PathVariable("serveiCodi") String serveiCodi,
			@PathVariable("campCodi") String campCodi,
			@PathVariable("enumCodi") String enumCodi,
			@RequestParam(required = false)String filtre) {
		try {
			// Decodificació del camp si conté caràcters especials
			campCodi = java.net.URLDecoder.decode(campCodi, "UTF-8");

			List<ValorEnum> valorsEnum = recobrimentService.getValorsEnumByServei(serveiCodi, campCodi, enumCodi, filtre);

			if (valorsEnum == null || valorsEnum.isEmpty()) {
				return new ResponseEntity<>(HttpStatus.NO_CONTENT);
			}
			return new ResponseEntity<>(valorsEnum, HttpStatus.OK);
		} catch (ServeiNotFoundException e) {
			throw new ResourceNotFoundException(e.getDefaultMessage(), e);
		} catch (ServeiCampNotFoundException ce) {
			throw new ResourceNotFoundException(ce.getDefaultMessage(), ce);
		} catch (AccessDeniedException | AccessDenegatException ade) {
			throw new AccessDenegatException(Arrays.asList("PBL_WS"));
		} catch (Exception ex) {
			if (isEjbAccessDenegat(ex)) {
				throw new AccessDenegatException(Arrays.asList("PBL_WS"));
			}
			log.error("Error obtenint els valors de l'enumerat " + enumCodi + " del camp " + campCodi + " del servei " + serveiCodi, ex);
			throw new ServiceExecutionException(ex.getMessage(), ex);
		}
	}

	// Realització de consultes
	// /////////////////////////////////////////////////////////////

	/**
	 * Si es modifica aquest endpoint, actualitzar també la documentació OpenAPI
	 * definida a la interfície RecobrimentRestV2Intf.
	 */
	@Override
	@RequestMapping(value= "/serveis/{serveiCodi}/peticioSincrona", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<PeticioRespostaSincrona> peticioSincrona(
			@PathVariable("serveiCodi") String serveiCodi,
			@RequestBody PeticioSincrona peticio) {
		try {
			Map<String, List<String>> errors = recobrimentService.validatePeticio(serveiCodi, peticio);
			if (!errors.isEmpty()) {
				PeticioRespostaSincrona respuesta = PeticioRespostaSincrona.builder()
						.error(true)
						.errorsValidacio(errors)
						.estat(EstatEnum.ERROR)
						.missatge("S'han produït errors en la validació de les dades de la petició.")
						.build();
				return new ResponseEntity<>(respuesta, HttpStatus.OK);
			}
			PeticioRespostaSincrona respuesta = recobrimentService.peticionSincrona(peticio);
			return new ResponseEntity<>(respuesta, HttpStatus.OK);
		} catch (RecobrimentLimitSuperatException ex) {
			log.warn("Límit de consultes superat en la petició síncrona al servei " + serveiCodi + ": " + ex.getMessage());
			PeticioRespostaSincrona respuesta = PeticioRespostaSincrona.builder()
					.error(true)
					.estat(EstatEnum.ERROR)
					.missatge(ex.getMessage())
					.build();
			return new ResponseEntity<>(respuesta, HttpStatus.TOO_MANY_REQUESTS);
		} catch (Exception ex) {
			if (isEjbAccessDenegat(ex)) {
				throw new AccessDenegatException(Arrays.asList("PBL_WS"));
			}
			log.error("Error realitzant petició síncrona al servei " + serveiCodi, ex);
			throw new ServiceExecutionException(ex.getMessage(), ex);
		}
	}

	/**
	 * Si es modifica aquest endpoint, actualitzar també la documentació OpenAPI
	 * definida a la interfície RecobrimentRestV2Intf.
	 */
	@Override
	@RequestMapping(value= "/serveis/{serveiCodi}/peticioAsincrona", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<PeticioConfirmacioAsincrona> peticioAsincrona(
			@PathVariable("serveiCodi") String serveiCodi,
			@RequestBody PeticioAsincrona peticio) {
		try{
			Map<String, List<String>> errors = recobrimentService.validatePeticio(serveiCodi, peticio);
			if (!errors.isEmpty()) {
				PeticioConfirmacioAsincrona respuesta = PeticioConfirmacioAsincrona.builder()
						.error(true)
						.errorsValidacio(errors)
						.estat(EstatEnum.ERROR)
						.missatge("S'han produït errors en la validació de les dades de la petició.")
						.build();
				return new ResponseEntity<>(respuesta, HttpStatus.OK);
			}
			PeticioConfirmacioAsincrona respuesta = recobrimentService.peticionAsincrona(peticio);
			return new ResponseEntity<>(respuesta, HttpStatus.OK);
		} catch (RecobrimentLimitSuperatException ex) {
			log.warn("Límit de consultes superat en la petició asíncrona al servei " + serveiCodi + ": " + ex.getMessage());
			PeticioConfirmacioAsincrona respuesta = PeticioConfirmacioAsincrona.builder()
					.error(true)
					.estat(EstatEnum.ERROR)
					.missatge(ex.getMessage())
					.build();
			return new ResponseEntity<>(respuesta, HttpStatus.TOO_MANY_REQUESTS);
		} catch (Exception ex) {
			if (isEjbAccessDenegat(ex)) {
				throw new AccessDenegatException(Arrays.asList("PBL_WS"));
			}
			log.error("Error realitzant petició asíncrona al servei " + serveiCodi, ex);
			throw new ServiceExecutionException(ex.getMessage(), ex);
		}
	}

	// Obtenció de respostes
	// /////////////////////////////////////////////////////////////

	/**
	 * Si es modifica aquest endpoint, actualitzar també la documentació OpenAPI
	 * definida a la interfície RecobrimentRestV2Intf.
	 */
	@Override
	@RequestMapping(value= "/consultes/{idPeticio}/resposta", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<PeticioRespostaAsincrona> getResposta(@PathVariable("idPeticio") String idPeticio) {

		PeticioRespostaAsincrona resposta = null;
		try {
			resposta = recobrimentService.getResposta(idPeticio);
			if (resposta == null) {
				return new ResponseEntity<>(HttpStatus.NO_CONTENT);
			}
			return new ResponseEntity<>(resposta, HttpStatus.OK);
		} catch (ConsultaNotFoundException ce) {
			throw  new ResourceNotFoundException(ce.getMessage(), ce);
		} catch (Exception ex) {
			if (isEjbAccessDenegat(ex)) {
				throw new AccessDenegatException(Arrays.asList("PBL_WS"));
			}
			log.error("Error consultat resposta de la petició " + idPeticio, ex);
			throw new ServiceExecutionException(ex.getMessage(), ex);
		}

	}

	/**
	 * Si es modifica aquest endpoint, actualitzar també la documentació OpenAPI
	 * definida a la interfície RecobrimentRestV2Intf.
	 */
	@Override
	@RequestMapping(value= "/consultes/{idPeticio}/solicitud/{idSolicitud}/justificant", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ScspJustificante> getJustificant(
			@PathVariable("idPeticio") String idPeticio,
			@PathVariable("idSolicitud") String idSolicitud) throws Exception {

		ScspJustificante justificant = null;
		try {
			justificant = recobrimentService.getJustificant(idPeticio, idSolicitud);
			if (justificant == null) {
				return new ResponseEntity<>(HttpStatus.NO_CONTENT);
			}
			return new ResponseEntity<>(justificant, HttpStatus.OK);
		} catch (ConsultaNotFoundException ce) {
			throw new ResourceNotFoundException(ce.getMessage(), ce);
		} catch (AccessDenegatException ade) {
			throw ade;
		} catch (Exception ex) {
			if (isEjbAccessDenegat(ex)) {
				throw new AccessDenegatException(Arrays.asList("PBL_WS"));
			}
			// Desencapsular possibles EJBException
			Exception unwrapped = unwrapException(ex);
			if (unwrapped instanceof ConsultaNotFoundException) {
				throw new ResourceNotFoundException(unwrapped.getMessage(), unwrapped);
			}
			if (unwrapped instanceof AccessDenegatException) {
				throw (AccessDenegatException) unwrapped;
			}
			log.error("Error obtenint el justificant de la petició " + idPeticio + ", solicitud " + idSolicitud, unwrapped);
			throw new ServiceExecutionException(unwrapped.getMessage(), unwrapped);
		}
	}

	/**
	 * Si es modifica aquest endpoint, actualitzar també la documentació OpenAPI
	 * definida a la interfície RecobrimentRestV2Intf.
	 */
	@Override
	@RequestMapping(value= "/consultes/{idPeticio}/solicitud/{idSolicitud}/justificantImprimible", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<ScspJustificante> getJustificantImprimible(
			@PathVariable("idPeticio") String idPeticio,
			@PathVariable("idSolicitud") String idSolicitud) throws Exception {

		ScspJustificante justificant = null;
		try {
			justificant = recobrimentService.getJustificantImprimible(idPeticio, idSolicitud);
			if (justificant == null) {
				return new ResponseEntity<>(HttpStatus.NO_CONTENT);
			}
			return new ResponseEntity<>(justificant, HttpStatus.OK);
		} catch (ConsultaNotFoundException ce) {
			throw  new ResourceNotFoundException(ce.getMessage(), ce);
		} catch (AccessDenegatException ade) {
			throw ade;
		} catch (Exception ex) {
			if (isEjbAccessDenegat(ex)) {
				throw new AccessDenegatException(Arrays.asList("PBL_WS"));
			}
			// Desencapsular possibles EJBException
			Exception unwrapped = unwrapException(ex);
			if (unwrapped instanceof ConsultaNotFoundException) {
				throw new ResourceNotFoundException(unwrapped.getMessage(), unwrapped);
			}
			if (unwrapped instanceof AccessDenegatException) {
				throw (AccessDenegatException) unwrapped;
			}
			log.error("Error obtenint el justificant imprimible de la petició " + idPeticio + ", solicitud " + idSolicitud, unwrapped);
			throw new ServiceExecutionException(unwrapped.getMessage(), unwrapped);
		}
	}

	/**
	 * Si es modifica aquest endpoint, actualitzar també la documentació OpenAPI
	 * definida a la interfície RecobrimentRestV2Intf.
	 */
	@Override
	@RequestMapping(value= "/consultes/{idPeticio}/solicitud/{idSolicitud}/justificantCsv", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<String> getJustificantCsv(
			@PathVariable("idPeticio") String idPeticio,
			@PathVariable("idSolicitud") String idSolicitud) throws Exception {
		String justificanteCsv = null;
		try {
			justificanteCsv = recobrimentService.getJustificantCsv(idPeticio, idSolicitud);
			if (justificanteCsv == null) {
				return new ResponseEntity<>(HttpStatus.NO_CONTENT);
			}
			return new ResponseEntity<>(justificanteCsv, HttpStatus.OK);
		} catch (ConsultaNotFoundException ce) {
			throw  new ResourceNotFoundException(ce.getMessage(), ce);
		} catch (Exception ex) {
			if (isEjbAccessDenegat(ex)) {
				throw new AccessDenegatException(Arrays.asList("PBL_WS"));
			}
			log.error("Error obtenint el csv del justificant de la petició " + idPeticio + ", solicitud " + idSolicitud, ex);
			throw new ServiceExecutionException(ex.getMessage(), ex);
		}
	}

	/**
	 * Si es modifica aquest endpoint, actualitzar també la documentació OpenAPI
	 * definida a la interfície RecobrimentRestV2Intf.
	 */
	@Override
	@RequestMapping(value= "/consultes/{idPeticio}/solicitud/{idSolicitud}/justificantUuid", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<String> getJustificantUuid(
			@PathVariable("idPeticio") String idPeticio,
			@PathVariable("idSolicitud") String idSolicitud) throws Exception {
		String justificantUuid = null;
		try {
			justificantUuid = recobrimentService.getJustificantUuid(idPeticio, idSolicitud);
			if (justificantUuid == null) {
				return new ResponseEntity<>(HttpStatus.NO_CONTENT);
			}
			return new ResponseEntity<>(justificantUuid, HttpStatus.OK);
		} catch (ConsultaNotFoundException ce) {
			throw  new ResourceNotFoundException(ce.getMessage(), ce);
		} catch (Exception ex) {
			if (isEjbAccessDenegat(ex)) {
				throw new AccessDenegatException(Arrays.asList("PBL_WS"));
			}
			log.error("Error obtenint l'UUID del justificant de la petició " + idPeticio + ", solicitud " + idSolicitud, ex);
			throw new ServiceExecutionException(ex.getMessage(), ex);
		}
	}

	/**
	 * Indica si l'excepció (o alguna de les seves causes) és una EJBAccessException, és a dir,
	 * que el contenidor ha denegat la crida a l'EJB perquè l'usuari no té el rol requerit (@RolesAllowed).
	 * Es compara pel nom de classe per evitar dependències de javax.ejb.
	 */
	private boolean isEjbAccessDenegat(Throwable ex) {
		for (Throwable t = ex; t != null; t = (t.getCause() != t) ? t.getCause() : null) {
			if ("javax.ejb.EJBAccessException".equals(t.getClass().getName())) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Desencapsula excepcions que poden venir dins d'un EJBException.
	 * Si l'excepció és un EJBException, retorna la causa. Sinó, retorna l'excepció original.
	 * Utilitza reflexió per evitar dependències de javax.ejb.
	 */
	private Exception unwrapException(Exception ex) {
		// Comprovar si és un EJBException per nom de classe
		if (ex.getClass().getName().equals("javax.ejb.EJBException")) {
			try {
				// Utilitzar reflexió per cridar getCausedByException()
				java.lang.reflect.Method method = ex.getClass().getMethod("getCausedByException");
				Exception cause = (Exception) method.invoke(ex);
				if (cause != null) {
					return cause;
				}
			} catch (Exception e) {
				// Si falla la reflexió, continuar amb el mètode estàndard
				log.debug("No s'ha pogut desencapsular EJBException via reflexió", e);
			}
		}

		// També desencapsular RuntimeException o qualsevol excepció que tingui causa
		Throwable cause = ex.getCause();
		if (cause instanceof Exception) {
			return (Exception) cause;
		}

		return ex;
	}

}
