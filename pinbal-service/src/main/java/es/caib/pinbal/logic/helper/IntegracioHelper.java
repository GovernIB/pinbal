/**
 *
 */
package es.caib.pinbal.logic.helper;

import es.caib.pinbal.logic.intf.dto.IntegracioAccioDto;
import es.caib.pinbal.logic.intf.dto.IntegracioAccioEstatEnumDto;
import es.caib.pinbal.logic.intf.dto.IntegracioAccioParamDto;
import es.caib.pinbal.logic.intf.dto.IntegracioAccioTipusEnumDto;
import es.caib.pinbal.logic.intf.dto.IntegracioDto;
import es.caib.pinbal.logic.intf.service.IntegracioAccioService;
import es.caib.pinbal.persist.entity.Entitat;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Mètodes per a la gestió d'integracions.
 *
 * @author Limit Tecnologies <limit@limit.es>
 */
@RequiredArgsConstructor
@Component
public class IntegracioHelper {

	private final UsuariHelper usuariHelper;

	public static final int DEFAULT_MAX_ACCIONS = 20;
	public static final String USUARI_SISTEMA = "SISTEMA";


	public static final String INTCODI_ARXIU = "ARXIU";
	public static final String INTCODI_FIRMASERV = "FIRMASERV";
	public static final String INTCODI_SERVEIS_SCSP = "SERVEIS_SCSP";
	public static final String INTCODI_ORGANS = "ORGANS";
	public static final String INTCODI_USUARIS = "USUARIS";
	public static final String INTCODI_EXPLOTACIO = "EXPLOTACIO";
	public static final String INTCODI_DADES_COMUNS = "DADES_COMUNS";

	private final IntegracioAccioService integracioAccioService;
	private final LoggerHelper loggerHelper;

	public List<IntegracioDto> findAll() {
		List<IntegracioDto> integracions = new ArrayList<IntegracioDto>();
		integracions.add(novaIntegracio(INTCODI_ARXIU));
		integracions.add(novaIntegracio(INTCODI_FIRMASERV));
		integracions.add(novaIntegracio(INTCODI_SERVEIS_SCSP));
		integracions.add(novaIntegracio(INTCODI_ORGANS));
		integracions.add(novaIntegracio(INTCODI_USUARIS));
		integracions.add(novaIntegracio(INTCODI_EXPLOTACIO));
		integracions.add(novaIntegracio(INTCODI_DADES_COMUNS));
		return integracions;
	}

	public void addAccioOk(String integracioCodi, String descripcio, Map<String, String> parametres, IntegracioAccioTipusEnumDto tipus, long tempsResposta) {
		addAccioOk("--", integracioCodi, descripcio, parametres, tipus, tempsResposta);
	}

	public void addAccioOk(
			String idPeticio,
			String integracioCodi,
			String descripcio,
			Map<String, String> parametres,
			IntegracioAccioTipusEnumDto tipus,
			long tempsResposta) {
		addAccioOk(idPeticio, integracioCodi, descripcio, parametres, tipus, tempsResposta, null);
	}

	// Adaptat per BBDD
	public void addAccioOk(
			String idPeticio,
			String integracioCodi,
			String descripcio,
			Map<String, String> parametres,
			IntegracioAccioTipusEnumDto tipus,
			long tempsResposta,
			String codiEntitat) {

		IntegracioAccioDto accio = new IntegracioAccioDto();
		accio.setIdPeticio(idPeticio);
		accio.setCodiUsuari(getCodiUsuariActual());
		accio.setCodiEntitat(codiEntitat);

//		accio.setIntegracio(novaIntegracio(integracioCodi));
		accio.setCodi(integracioCodi);

		accio.setData(new Date());
		accio.setDescripcio(descripcio);

//		accio.setParametres(parametres);
		accio.setParametres(this.buildParams(parametres));

		accio.setTipus(tipus);
		accio.setTempsResposta(tempsResposta);
		accio.setEstat(IntegracioAccioEstatEnumDto.OK);

//		addAccio(integracioCodi, accio);
		try {
			integracioAccioService.create(accio);
		} catch (Exception e) {
			logger.error("Error guardant accio OK al monitor d'integració ({})", integracioCodi, e);
		}

		loggerHelper.debug(descripcio + ", Parametres: " + parametres + ", Temps resposta: " + tempsResposta, logger, integracioCodi);
//		logger.debug(descripcio + ", Parametres: " + parametres + ", Temps resposta: " + tempsResposta);
	}

//	Adaptat per BBDD
	private List<IntegracioAccioParamDto> buildParams(Map<String, String> parametres) {
		List<IntegracioAccioParamDto> parametresDto = new ArrayList<>();
		if (parametres != null && !parametres.isEmpty()) {
			for (String nom : parametres.keySet()) {
				IntegracioAccioParamDto paramDto = new IntegracioAccioParamDto();
				paramDto.setNom(nom);
				paramDto.setDescripcio(parametres.get(nom));
				parametresDto.add(paramDto);
			}
		}
		return parametresDto;
	}

	public void addAccioError(String integracioCodi, String desc, Map<String, String> params, IntegracioAccioTipusEnumDto tipus, long tempsResposta, String errorDesc, Throwable t) {
		addAccioError("", integracioCodi, desc, params, tipus, tempsResposta, errorDesc, t);
	}

	public void addAccioError(
			String idPeticio,
			String integracioCodi,
			String descripcio,
			Map<String, String> parametres,
			IntegracioAccioTipusEnumDto tipus,
			long tempsResposta,
			String errorDescripcio) {
		addAccioError(
				idPeticio,
				integracioCodi,
				descripcio,
				parametres,
				tipus,
				tempsResposta,
				errorDescripcio,
				null);
	}

	public void addAccioError(
			String idPeticio,
			String integracioCodi,
			String descripcio,
			Map<String, String> parametres,
			IntegracioAccioTipusEnumDto tipus,
			long tempsResposta,
			String errorDescripcio,
			Throwable throwable) {
		addAccioError(idPeticio, integracioCodi, descripcio, parametres, tipus, tempsResposta, errorDescripcio, throwable, null);
	}

//	Adaptat per BBDD
	public void addAccioError(
			String idPeticio,
			String integracioCodi,
			String descripcio,
			Map<String, String> parametres,
			IntegracioAccioTipusEnumDto tipus,
			long tempsResposta,
			String errorDescripcio,
			Throwable throwable,
			String codiEntitat) {

		IntegracioAccioDto accio = new IntegracioAccioDto();
		accio.setIdPeticio(idPeticio != null ? idPeticio : "--");
		accio.setCodiUsuari(getCodiUsuariActual());
		accio.setCodiEntitat(codiEntitat);

//		accio.setIntegracio(novaIntegracio(integracioCodi));
		accio.setCodi(integracioCodi);

		accio.setData(new Date());
		accio.setDescripcio(descripcio);

//		accio.setParametres(parametres);
		accio.setParametres(this.buildParams(parametres));

		accio.setTipus(tipus);
		accio.setTempsResposta(tempsResposta);
		accio.setEstat(IntegracioAccioEstatEnumDto.ERROR);
		accio.setErrorDescripcio(errorDescripcio);
		if (throwable != null){
			accio.setExcepcioMessage(trimToMaxLength(ExceptionUtils.getMessage(throwable), 1000));
			accio.setExcepcioStacktrace(trimToMaxLength(ExceptionUtils.getStackTrace(throwable), 2000));
		}

//		addAccio(integracioCodi, accio);
		try {
			integracioAccioService.create(accio);
		} catch (Exception e) {
			logger.error("Error guardant accio ERROR al monitor d'integració ({})", integracioCodi, e);
		}
	}

	/** Codi de l'entitat per registrar-lo a l'acció del monitor d'integracions. */
	public static String codiEntitat(Entitat entitat) {
		return entitat != null ? entitat.getCodi() : null;
	}

	/**
	 * Usuari que fa l'acció. Sense usuari autenticat (tasques programades) o amb un usuari anònim
	 * es registra com a {@link #USUARI_SISTEMA}.
	 */
	static String getCodiUsuariActual() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || authentication instanceof AnonymousAuthenticationToken
				|| authentication.getName() == null || authentication.getName().trim().isEmpty()) {
			return USUARI_SISTEMA;
		}
		return authentication.getName();
	}

	private String trimToMaxLength (String input, int maxLength){
		if (input != null && input.length() > maxLength) {
			return input.substring(0, maxLength);
		}
		return input;
	}

	private IntegracioDto novaIntegracio(
			String codi) {
		IntegracioDto integracio = new IntegracioDto();
		integracio.setCodi(codi);
		if (INTCODI_ARXIU.equals(codi)) {
			integracio.setNom("Arxiu digital");
		} else if (INTCODI_FIRMASERV.equals(codi)) {
			integracio.setNom("Firma servidor");
		} else if (INTCODI_SERVEIS_SCSP.equals(codi)) {
			integracio.setNom("Serveis SCSP");
		} else if (INTCODI_ORGANS.equals(codi)) {
			integracio.setNom("Organs gestors");
		} else if (INTCODI_USUARIS.equals(codi)) {
			integracio.setNom("Usuaris");
		} else if (INTCODI_EXPLOTACIO.equals(codi)) {
			integracio.setNom("Explotació de dades");
		} else if (INTCODI_DADES_COMUNS.equals(codi)) {
            integracio.setNom("Dades comunes");
        }
		return integracio;
	}

	private static final Logger logger = LoggerFactory.getLogger(IntegracioHelper.class);

}
