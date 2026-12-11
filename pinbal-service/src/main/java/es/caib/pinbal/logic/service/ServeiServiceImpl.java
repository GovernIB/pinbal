/**
 * 
 */
package es.caib.pinbal.logic.service;

import es.caib.pinbal.logic.helper.CacheHelper;
import es.caib.pinbal.logic.helper.DtoMappingHelper;
import es.caib.pinbal.logic.helper.PermisosHelper;
import es.caib.pinbal.logic.helper.PermisosHelper.ObjectIdentifierExtractor;
import es.caib.pinbal.logic.helper.ServeiHelper;
import es.caib.pinbal.logic.helper.ServeiXsdHelper;
import es.caib.pinbal.logic.helper.UsuariHelper;
import es.caib.pinbal.logic.intf.dto.ArbreDto;
import es.caib.pinbal.logic.intf.dto.ClauPrivadaDto;
import es.caib.pinbal.logic.intf.dto.ClauPublicaDto;
import es.caib.pinbal.logic.intf.dto.DadaEspecificaDto;
import es.caib.pinbal.logic.intf.dto.DadaEspecificaDto.TipusDadaComplexaEnum;
import es.caib.pinbal.logic.intf.dto.EmisorDto;
import es.caib.pinbal.logic.intf.dto.EntitatDto;
import es.caib.pinbal.logic.intf.dto.FitxerDto;
import es.caib.pinbal.logic.intf.dto.NodeDto;
import es.caib.pinbal.logic.intf.dto.ProcedimentDto;
import es.caib.pinbal.logic.intf.dto.ProcedimentServeiDto;
import es.caib.pinbal.logic.intf.dto.ServeiBusDto;
import es.caib.pinbal.logic.intf.dto.ServeiCampDto;
import es.caib.pinbal.logic.intf.dto.ServeiCampDto.ServeiCampDtoTipus;
import es.caib.pinbal.logic.intf.dto.ServeiCampGrupDto;
import es.caib.pinbal.logic.intf.dto.ServeiDto;
import es.caib.pinbal.logic.intf.dto.ServeiDto.EntitatTipusDto;
import es.caib.pinbal.logic.intf.dto.ServeiDto.JustificantTipusDto;
import es.caib.pinbal.logic.intf.dto.ServeiJustificantCampDto;
import es.caib.pinbal.logic.intf.dto.ServeiXsdDto;
import es.caib.pinbal.logic.intf.dto.XsdTipusEnumDto;
import es.caib.pinbal.logic.intf.dto.regles.CampFormProperties;
import es.caib.pinbal.logic.intf.dto.regles.ServeiReglaDto;
import es.caib.pinbal.logic.intf.service.ServeiService;
import es.caib.pinbal.logic.intf.service.exception.EntitatNotFoundException;
import es.caib.pinbal.logic.intf.service.exception.NotFoundException;
import es.caib.pinbal.logic.intf.service.exception.ProcedimentNotFoundException;
import es.caib.pinbal.logic.intf.service.exception.ScspException;
import es.caib.pinbal.logic.intf.service.exception.ServeiAmbConsultesException;
import es.caib.pinbal.logic.intf.service.exception.ServeiBusNotFoundException;
import es.caib.pinbal.logic.intf.service.exception.ServeiCampGrupNotFoundException;
import es.caib.pinbal.logic.intf.service.exception.ServeiCampNotFoundException;
import es.caib.pinbal.logic.intf.service.exception.ServeiNotFoundException;
import es.caib.pinbal.logic.regles.ReglaHelper;
import es.caib.pinbal.persist.entity.ClauPrivada;
import es.caib.pinbal.persist.entity.Entitat;
import es.caib.pinbal.persist.entity.EntitatServei;
import es.caib.pinbal.persist.entity.EntitatUsuari;
import es.caib.pinbal.persist.entity.Procediment;
import es.caib.pinbal.persist.entity.ProcedimentServei;
import es.caib.pinbal.persist.entity.Servei;
import es.caib.pinbal.persist.entity.ServeiBus;
import es.caib.pinbal.persist.entity.ServeiCamp;
import es.caib.pinbal.persist.entity.ServeiCamp.ServeiCampTipus;
import es.caib.pinbal.persist.entity.ServeiCampGrup;
import es.caib.pinbal.persist.entity.ServeiConfig;
import es.caib.pinbal.persist.entity.ServeiConfig.EntitatTipus;
import es.caib.pinbal.persist.entity.ServeiConfig.JustificantTipus;
import es.caib.pinbal.persist.entity.ServeiJustificantCamp;
import es.caib.pinbal.persist.entity.ServeiRegla;
import es.caib.pinbal.persist.entity.ServeiXsd;
import es.caib.pinbal.persist.repository.ClauPrivadaRepository;
import es.caib.pinbal.persist.repository.EntitatRepository;
import es.caib.pinbal.persist.repository.EntitatServeiRepository;
import es.caib.pinbal.persist.repository.EntitatUsuariRepository;
import es.caib.pinbal.persist.repository.ProcedimentRepository;
import es.caib.pinbal.persist.repository.ProcedimentServeiRepository;
import es.caib.pinbal.persist.repository.ServeiBusRepository;
import es.caib.pinbal.persist.repository.ServeiCampGrupRepository;
import es.caib.pinbal.persist.repository.ServeiCampRepository;
import es.caib.pinbal.persist.repository.ServeiConfigRepository;
import es.caib.pinbal.persist.repository.ServeiJustificantCampRepository;
import es.caib.pinbal.persist.repository.ServeiReglaRepository;
import es.caib.pinbal.persist.repository.ServeiRepository;
import es.caib.pinbal.persist.repository.ServeiXsdRepository;
import es.caib.pinbal.scsp.ScspHelper;
import es.caib.pinbal.scsp.XmlHelper.DadesEspecifiquesNode;
import es.caib.pinbal.scsp.tree.Node;
import es.caib.pinbal.scsp.tree.Tree;
import es.scsp.common.domain.core.ClavePrivada;
import es.scsp.common.domain.core.ClavePublica;
import es.scsp.common.domain.core.EmisorCertificado;
import es.scsp.common.domain.core.Servicio;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeansException;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.ApplicationListener;
import org.springframework.context.MessageSource;
import org.springframework.context.MessageSourceAware;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.acls.domain.BasePermission;
import org.springframework.security.acls.model.AccessControlEntry;
import org.springframework.security.acls.model.MutableAclService;
import org.springframework.security.acls.model.Permission;
import org.springframework.security.acls.model.Sid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Implementació dels mètodes per a interactuar amb les funcionalitats SCSP.
 * 
 * @author Limit Tecnologies <limit@limit.es>
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class ServeiServiceImpl implements ServeiService, ApplicationContextAware, MessageSourceAware, ApplicationListener<ContextRefreshedEvent> {

	public static final Locale DEFAULT_TRADUCCIO_LOCALE = new Locale("ca", "ES");
	public static final Integer DEFAULT_FIELD_SIZE = 6;

	private final EntitatRepository entitatRepository;
	private final EntitatUsuariRepository entitatUsuariRepository;
	private final ProcedimentRepository procedimentRepository;
	private final ProcedimentServeiRepository procedimentServeiRepository;
	private final ServeiRepository serveiRepository;
	private final ServeiCampRepository serveiCampRepository;
	private final ServeiCampGrupRepository serveiCampGrupRepository;
	private final ServeiConfigRepository serveiConfigRepository;
	private final ServeiBusRepository serveiBusRepository;
	private final ServeiJustificantCampRepository serveiJustificantCampRepository;
	private final EntitatServeiRepository entitatServeiRepository;
	private final ServeiReglaRepository serveiReglaRepository;
	private final ServeiXsdRepository serveiXsdRepository;
	private final ClauPrivadaRepository clauPrivadaRepository;

	private final ServeiHelper serveiHelper;
	private final DtoMappingHelper dtoMappingHelper;
	private final UsuariHelper usuariHelper;
	private final ServeiXsdHelper serveiXsdHelper;
	private final ReglaHelper reglaHelper;
	private final CacheHelper cacheHelper;

	private final MutableAclService aclService;

	private ApplicationContext applicationContext;
	private MessageSource messageSource;
	private ScspHelper scspHelper;
	private ServeiService self;

	@Transactional
	@Override
	public void saveActiu(String serveiCodi, boolean actiu) {
		ServeiConfig serveiConfig = serveiConfigRepository.findByServei(serveiCodi);
		if (serveiConfig == null) {
			// Si no està creat el crea
			serveiConfig = ServeiConfig.getBuilder(
					serveiCodi,
					null,
					null,
					null,
					null,
					JustificantTipus.GENERAT,
					null,
					null,
					false,
					null,
					null,
					null,
					new byte[0],
					false,
					true,
					true,
					false,
                    false,
					actiu).build();
			serveiConfigRepository.save(serveiConfig);
		} else {
			serveiConfig.updateActiu(actiu);
		}

		evictCachesPerServei(serveiCodi);
	}

	@Transactional
	@Override
	public void evictCachesPerServei(String serveiCodi) {
		cacheHelper.evictServeis();
		List<EntitatServei> entitatServeis = entitatServeiRepository.findByServei(serveiCodi);
		for(EntitatServei entitatServei : entitatServeis) {
			cacheHelper.evictServeisEntitat(entitatServei.getEntitat().getCodi());
		}
		List<ProcedimentServei> procedimentServeis = procedimentServeiRepository.findByServei(serveiCodi);
		for (ProcedimentServei procedimentServei: procedimentServeis) {
			cacheHelper.evictServeisProcediment(procedimentServei.getProcediment().getCodi());
		}
	}

	@Transactional
	@Override
	public void scspActualitzarDescripcio(String codi, String descripcio) {
		Servicio servicio = getScspHelper().getServicio(codi);
		if (servicio != null) {
			servicio.setDescripcion(descripcio);
			getScspHelper().saveServicio(servicio);
		}
	}

	@Transactional(readOnly = true)
	@Override
	public String scspDescripcio(String codi) {
		Servicio servicio = getScspHelper().getServicio(codi);
		return servicio != null ? servicio.getDescripcion() : null;
	}

	@Transactional
	@Override
	public ServeiDto save(ServeiDto servei) throws ServeiNotFoundException {
		log.debug("Guardant dades per al servicio SCSP (codi=" + servei.getCodi() + ")");
		Servicio servicioActual = getScspHelper().getServicio(servei.getCodi());
		String aliesClauFirmaAnterior = servicioActual != null && servicioActual.getClaveFirma() != null
				? servicioActual.getClaveFirma().getAlias()
				: null;
		Servicio servicioNou = toServicioScsp(servei);
		getScspHelper().saveServicio(servicioNou);
		String aliesClauFirmaNova = servicioNou.getClaveFirma() != null ? servicioNou.getClaveFirma().getAlias() : null;
		boolean clauFirmaChanged = !Objects.equals(aliesClauFirmaAnterior, aliesClauFirmaNova);
		ServeiConfig serveiConfig = serveiConfigRepository.findByServei(servei.getCodi());
		// Actualitza la configuració del servei
		String rolAntic = null;
		if (serveiConfig == null) {
			// Si no està creat el crea
			serveiConfig = ServeiConfig.getBuilder(
					servei.getCodi(),
					servei.getPinbalCustodiaCodi(),
					servei.getPinbalRoleName(),
					servei.getPinbalCondicioBusClass(),
					toEntitatTipus(servei.getPinbalEntitatTipus()),
					toJustificantTipus(servei.getPinbalJustificantTipus()),
					servei.getPinbalJustificantXpath(),
					servei.getAjuda(),
					servei.isActivaGestioXsd(),
					servei.getMaxPeticionsMinut(),
					servei.getFitxerAjudaNom(),
					servei.getFitxerAjudaMimeType(),
					servei.getFitxerAjudaContingut(),
					servei.isPinbalIniDadesExpecifiques(),
					servei.isPinbalAddDadesEspecifiques(),
					servei.isUseAutoClasse(),
					servei.isEnviarSolicitant(),
                    servei.isUseCertificatEntitat(),
					true).build();
			serveiConfig.setPinbalUnitatDir3FromEntitat(servei.isPinbalUnitatDir3FromEntitat());
			serveiConfig.setFormatNamespacesScsp4(servei.isFormatNamespacesScsp4());
			serveiConfigRepository.save(serveiConfig);
			cacheHelper.evictServeis();
		} else {
			// Si ja està creat l'actualitza
			rolAntic = serveiConfig.getRoleName();
            boolean useCertificatEntitatChanged = serveiConfig.isUseCertificatEntitat() != servei.isUseCertificatEntitat();
			serveiConfig.update(
					servei.getPinbalCustodiaCodi(),
					servei.getPinbalRoleName(),
					servei.getPinbalCondicioBusClass(),
					toEntitatTipus(servei.getPinbalEntitatTipus()),
					toJustificantTipus(servei.getPinbalJustificantTipus()),
					servei.getPinbalJustificantXpath(),
					servei.isPinbalPermesDocumentTipusDni(),
					servei.isPinbalPermesDocumentTipusNif(),
					servei.isPinbalPermesDocumentTipusCif(),
					servei.isPinbalPermesDocumentTipusNie(),
					servei.isPinbalPermesDocumentTipusPas(),
					servei.isPinbalActiuCampNom(),
					servei.isPinbalActiuCampLlinatge1(),
					servei.isPinbalActiuCampLlinatge2(),
					servei.isPinbalActiuCampNomComplet(),
					servei.isPinbalActiuCampDocument(),
					servei.getPinbalUnitatDir3(),
					servei.isPinbalDocumentObligatori(),
					servei.isPinbalComprovarDocument(),
					servei.isActivaGestioXsd(),
					servei.getMaxPeticionsMinut(),
					servei.getAjuda(),
					servei.isPinbalIniDadesExpecifiques(),
					servei.isPinbalAddDadesEspecifiques(),
					servei.isUseAutoClasse(),
					servei.isEnviarSolicitant(),
                    servei.isUseCertificatEntitat());
			serveiConfig.setPinbalUnitatDir3FromEntitat(servei.isPinbalUnitatDir3FromEntitat());
			serveiConfig.setFormatNamespacesScsp4(servei.isFormatNamespacesScsp4());
			if (servei.getFitxerAjudaNom() != null && !servei.getFitxerAjudaNom().isEmpty()) {
				serveiConfig.updateFitxerAjuda(
						servei.getFitxerAjudaNom(),
						servei.getFitxerAjudaMimeType(),
						servei.getFitxerAjudaContingut());
			}
            // La llibreria SCSP signa amb la clau de ServicioOrganismoCesionario, no amb la del
            // Servicio: si canvia la clau de signatura del servei també s'han de resincronitzar.
            if (useCertificatEntitatChanged || clauFirmaChanged) {
                log.info("La clau de signatura del servei {} ha canviat (useCertificatEntitatChanged={}, clauFirmaChanged={}). Actualitzant ServicioOrganismoCesionario...", servei.getCodi(), useCertificatEntitatChanged, clauFirmaChanged);
                actualitzarServiciosOrganismoCesionario(
                        serveiConfig.getId(),
                        servei.isUseCertificatEntitat()
                );
            }
		}
		// Refresca els permisos per accedir al servei
		if (rolAntic != null && !rolAntic.isEmpty()) {
			// Esborra el permis antic (si n'hi ha)
			PermisosHelper.revocarPermisRol(
					rolAntic,
					ServeiConfig.class,
					serveiConfig.getId(),
					BasePermission.READ,
					aclService);
		}
		if (serveiConfig.getRoleName() != null && !serveiConfig.getRoleName().isEmpty()) {
			// Activa el permis nou (si n'hi ha)
			PermisosHelper.assignarPermisRol(
					serveiConfig.getRoleName(),
					ServeiConfig.class,
					serveiConfig.getId(),
					BasePermission.READ,
					aclService);
		}
		return servei;
	}

    // Mètodes per actualitzar els Serveis d'organismes cessionaris
    // ---------------------------------------------------------------------------------------------

    private void actualitzarServiciosOrganismoCesionario(
            Long serveiConfigId,
            boolean useCertificatEntitat) throws ServeiNotFoundException {

        ServeiConfig serveiConfig = serveiConfigRepository.findById(serveiConfigId).orElse(null);
        if (serveiConfig == null) {
            throw new ServeiNotFoundException(serveiConfigId.toString());
        }

        String serveiCodi = serveiConfig.getServei();
        List<EntitatServei> entitatServeis = entitatServeiRepository.findByServei(serveiCodi);
        for (EntitatServei entitatServei : entitatServeis) {
            try {
                // Obtenir clau privada de l'entitat
                String aliesClauFirmaEntitat = null;
                if (useCertificatEntitat) {
                    ClauPrivada clauPrivada = clauPrivadaRepository.findTopByOrganismeCifAndPerEntitatTrueOrderByDataAltaDesc(entitatServei.getEntitat().getCif());
                    aliesClauFirmaEntitat = clauPrivada != null ? clauPrivada.getAlies() : null;
                }

                // Actualitzar SOCs
                scspHelper.actualitzarServeiOrganismoCesionario(entitatServei.getEntitat().getCif(), serveiCodi, aliesClauFirmaEntitat);
            } catch (Exception e) {
                log.error("Error actualitzant SOCs per entitat {} i servei {}: {}", entitatServei.getEntitat().getCif(), serveiCodi, e.getMessage(), e);
            }
        }

    }

	@Transactional
	@Override
	public ServeiDto delete(String serveiCodi) throws ServeiNotFoundException, ServeiAmbConsultesException {
		log.debug("Esborrant dades per al servicio SCSP (codi=" + serveiCodi + ")");
		Servicio servicio = getServicioByCode(serveiCodi);

		if (getScspHelper().servicioHasConsultes(serveiCodi)) {
			log.debug("El servicio SCSP te consultes realitzades (codi=" + serveiCodi + ")");
			throw new ServeiAmbConsultesException();
		}
		ServeiDto servei = toServeiDto(servicio);

		// Eliminar Servicio SCSP
		getScspHelper().deleteServicio(serveiCodi);

		// Eliminar Procediment-Servei
		List<ProcedimentServei> procedimentsServei = procedimentServeiRepository.findByServei(serveiCodi);
		for(ProcedimentServei procedimentServei: procedimentsServei) {
			Procediment procediment = procedimentServei.getProcediment();
			procediment.getServeis().remove(procedimentServei);
			// Esborrar permisos assignats al servei
			PermisosHelper.revocarPermisosServei(
					ProcedimentServei.class,
					procedimentServei.getId(),
					aclService);
			procedimentServeiRepository.deleteAll(procedimentsServei);
			cacheHelper.evictServeisProcediment(procediment.getCodi());
		}

		// Eliminar Entitat-Servei
		List<EntitatServei> entitatsServei = entitatServeiRepository.findByServei(serveiCodi);
		for(EntitatServei entitatServei: entitatsServei) {
			Entitat entitat = entitatServei.getEntitat();
			entitat.getServeis().remove(entitatsServei);
			entitatServeiRepository.deleteById(entitatServei.getId());
			actualitzarServeisScspActiusEntitat(entitat);
			cacheHelper.evictServeisEntitat(entitat.getCodi());
		}

		// Eliminar ServeiConfig
		ServeiConfig serveiConfig = serveiConfigRepository.findByServei(serveiCodi);
		if (serveiConfig != null)
			serveiConfigRepository.delete(serveiConfig);
		cacheHelper.evictDadesEspecifiques(serveiCodi);
		cacheHelper.evictServeis();
		return servei;
	}

	private void actualitzarServeisScspActiusEntitat(Entitat entitat) {
        // Obtenir serveis actius
		List<EntitatServei> entitatServeis = entitatServeiRepository.findByEntitat(entitat);
		Set<String> serveisActius = new HashSet<>();
		for (int i = 0; i < entitatServeis.size(); i++) {
			serveisActius.add(entitatServeis.get(i).getServei());
		}

        // Obtenir clau privada de l'entitat
        ClauPrivada clauPrivada = clauPrivadaRepository.findTopByOrganismeCifAndPerEntitatTrueOrderByDataAltaDesc(entitat.getCif());
        String aliesClauFirmaEntitat = clauPrivada != null ? clauPrivada.getAlies() : null;

        // Actualitzar els serveis per òrgan SCSP
		getScspHelper().actualitzarServiciosActivosOrganismoCesionario(
				entitat.getCif(),
				serveisActius,
                aliesClauFirmaEntitat);
	}

	@Transactional(readOnly = true)
	@Override
	public ServeiDto findAmbCodiPerAdminORepresentant(
			String serveiCodi) throws ServeiNotFoundException {
		log.debug("Obtenint informació del servicio (codi=" + serveiCodi + ") per a administrador o representant");

		Servicio servicio =  getServicioByCode(serveiCodi);
		return toServeiDto(servicio);
	}

	@Transactional(readOnly = true)
	@Override
	public ServeiDto findAmbCodiPerDelegat(
			Long entitatId,
			String serveiCodi) throws ServeiNotFoundException {
		log.debug("Obtenint informació del servicio (codi=" + serveiCodi + ") per al delegat");
		Servicio servicio = getServicioByCode(serveiCodi);
		ServeiConfig serveiConfig = serveiConfigRepository.findByServei(serveiCodi);
		if (serveiConfig != null && serveiConfig.getRoleName() != null && !serveiConfig.getRoleName().isEmpty()) {
			// Si l'accés al servei està restringit per Rol verifica els permisos
			Authentication auth = SecurityContextHolder.getContext().getAuthentication();
			if (PermisosHelper.isGrantedAll(
					serveiConfig.getId(),
					ServeiConfig.class,
					new Permission[] {BasePermission.READ},
					aclService,
					auth)) {
				return toServeiDto(servicio);
			} else {
				log.debug("No té permisos per accedira al servicio (codi=" + serveiCodi + ")");
				throw new ServeiNotFoundException();
			}
		} else {
			// Si l'accés al servei no està restringit el retorna
			return toServeiDto(servicio);
		}
	}

	@Transactional(readOnly = true)
	@Override
	public ServeiDto findById(Long id) {
		log.debug("Cercant el servei (id= " + id + ")");
		return dtoMappingHelper.getMapperFacade().map(
				serveiRepository.findById(id).orElse(null),
				ServeiDto.class);
	}

	@Transactional(readOnly = true)
	@Override
	public List<ServeiDto> findActius() {
		log.debug("Cercant els servicios actius");
		List<ServeiDto> resposta = new ArrayList<ServeiDto>();
		List<Servicio> servicios = getScspHelper().findServicioAll();
		List<String> serveiConfigCodis = serveiConfigRepository.findAllCodis();
		for (Servicio servicio : servicios) {
			if (serveiConfigCodis.contains(servicio.getCodCertificado())) {
				resposta.add(toServeiDto(servicio));
			}
		}
		return resposta;
	}

	@Transactional(readOnly = true)
	@Override
	public List<ServeiDto> findActius(String filtre) {
		log.debug("Cercant els servicios actius amb filtre: " + filtre);
		List<ServeiDto> resposta = new ArrayList<ServeiDto>();
		List<Servicio> servicios = getScspHelper().findServicioAll();
		for (Servicio servicio : servicios) {
			if ((filtre == null || filtre.isEmpty()) ||
					(filtre != null && !filtre.isEmpty() &&
							(servicio.getCodCertificado().toLowerCase().contains(filtre.toLowerCase()) ||
									servicio.getDescripcion().toLowerCase().contains(filtre.toLowerCase()))))
				resposta.add(toServeiDto(servicio));
		}
		return resposta;
	}

	@Transactional(readOnly = true)
	@Override
	public Page<ServeiDto> findAmbFiltrePaginat(
			String codi,
			String descripcio,
			String emisor,
			Boolean activa,
			String scspVersionEsquema,
			Pageable pageable) {
		log.debug("Consulta de serveis segons filtre (codi=" + codi + ", descripcio=" + descripcio + ""
				+ "emisor=" + emisor + " activa=" + activa + ")");

		Page<Servei> paginaServeis = serveiRepository.findByFiltre(
				codi == null || codi.length() == 0,
				codi,
				descripcio == null || descripcio.length() == 0,
				descripcio,
				emisor == null || emisor.length() == 0,
				(emisor != null && emisor.length() > 0) ? Long.parseLong(emisor) : null,
				activa == null,
				activa,
				scspVersionEsquema == null || scspVersionEsquema.length() == 0,
				scspVersionEsquema,
				pageable);

		Page<ServeiDto> paginaDtos = dtoMappingHelper.pageEntities2pageDto(
				paginaServeis,
				ServeiDto.class,
				pageable);
		for (ServeiDto servei : paginaDtos.getContent()) {
			ServeiConfig serveiConfig = serveiConfigRepository.findByServei(servei.getCodi());
			if (serveiConfig != null && serveiConfig.isActiu() == true) {
				servei.setActiu(true);
			} else {
				servei.setActiu(false);
			}
		}

		return paginaDtos;
	}

	@Transactional(readOnly = true)
	@Override
	public Page<ServeiDto> findAmbFiltrePaginat(
			String codi,
			String descripcio,
			String emisor,
			Boolean actiu,
			EntitatDto entitat,
			ProcedimentDto procediment,
			Pageable pageable) {
		log.debug("Consulta de serveis segons filtre (codi=" + codi + ", descripcio=" + descripcio + ""
				+ "emisor=" + emisor + " actiu=" + actiu + ")");
		List<String> serveisEntitat = entitatServeiRepository.findServeisByEntitatId(entitat.getId());
		if (serveisEntitat == null || serveisEntitat.isEmpty()) {
			return new PageImpl<>(new ArrayList<ServeiDto>(), pageable, 0);
		}

		List<String> serveisProcedimentActiusIds = procedimentServeiRepository.findServeisProcedimenActiustServeisIds(
				entitatRepository.findByCodi(entitat.getCodi()),
				procedimentRepository.findById(procediment.getId()).orElse(null)
		);
		if (serveisProcedimentActiusIds != null && serveisProcedimentActiusIds.isEmpty()) {
			serveisProcedimentActiusIds = null;
		}
		Page<Servei> paginaServeis = serveiRepository.findByFiltre(
				serveisEntitat,
				serveisProcedimentActiusIds,
				codi == null || codi.length() == 0,
				codi,
				descripcio == null || descripcio.length() == 0,
				descripcio,
				emisor == null || emisor.length() == 0,
				(emisor != null && emisor.length() > 0) ? Long.parseLong(emisor) : null,
				actiu == null,
				actiu,
				pageable
		);

		List<ProcedimentServei> serveisProcediment = procedimentServeiRepository.findServeisProcediment(
				entitatRepository.findByCodi(entitat.getCodi()),
				procedimentRepository.findById(procediment.getId()).orElse(null)
		);
		List<ServeiConfig> serveisConfig = serveiConfigRepository.findByServeiIn(serveisEntitat);

		Map<String, Object[]> mapServeisProcedient = new HashMap<>();
		for (ProcedimentServei procedimentServei: serveisProcediment) {
			Object[] element = new Object[3];
			element[0] = procedimentServei.getId();
			element[1] = procedimentServei.getProcediment().getCodi();
			mapServeisProcedient.put(procedimentServei.getServei(), element);
		}
		for (ServeiConfig config: serveisConfig) {
			if (mapServeisProcedient.containsKey(config.getServei())) {
				Object[] element = mapServeisProcedient.get(config.getServei());
				element[2] = config.isActiu();
			}
		}

		Page<ServeiDto> paginaDtos = dtoMappingHelper.pageEntities2pageDto(paginaServeis, ServeiDto.class, pageable);
		if (mapServeisProcedient == null || mapServeisProcedient.isEmpty() || paginaDtos.getContent() == null || paginaDtos.getContent().isEmpty()) {
			return paginaDtos;
		}
		for (ServeiDto servei: paginaDtos.getContent()) {
			if (servei != null && servei.getCodi() != null && mapServeisProcedient.containsKey(servei.getCodi())) {
				Object[] serveiData = mapServeisProcedient.get(servei.getCodi());
				Long procedimetServeiId = (Long) serveiData[0];
				String procedimentCodi = (String) serveiData[1];
				boolean serveiActiu = serveiData[2] != null && (Boolean) serveiData[2];
				if (serveiData[2] == null) {
					log.error("No s'ha torbat el ServeiConfig del servei " + servei.getCodi());
				}

				servei.setActiu(serveiActiu);
				servei.setProcedimentCodi(procedimentCodi);
				List<AccessControlEntry> aces = PermisosHelper.getAclSids(
						ProcedimentServei.class,
						procedimetServeiId,
						aclService);
				servei.setUsuarisAmbPermis(aces != null ? eliminarDuplicats(aces).size() : 0);
			}
		}
		return paginaDtos;
	}

	private static List<AccessControlEntry> eliminarDuplicats(List<AccessControlEntry> aces) {
		// Utilitzem un Set per identificar les claus úniques.
		Set<AceKey> uniques = new HashSet<>();
		List<AccessControlEntry> result = new ArrayList<>();

		// Iterem sobre la llista original
		for (AccessControlEntry ace : aces) {
			AceKey key = new AceKey(ace.getAcl(), ace.getSid(), ace.getPermission());
			if (uniques.add(key)) { // Si no està duplicat, afegim
				result.add(ace);
			}
		}

		return result; // Retornem la llista sense duplicats
	}

    // Classe auxiliar per definir els camps que determinen un duplicat
	private static class AceKey {
		private final org.springframework.security.acls.model.Acl acl;
		private final Sid sid;
		private final Permission permission;

		public AceKey(org.springframework.security.acls.model.Acl acl, Sid sid, Permission permission) {
			this.acl = acl;
			this.sid = sid;
			this.permission = permission;
		}

		@Override
		public boolean equals(Object o) {
			if (this == o) return true;
			if (o == null || getClass() != o.getClass()) return false;
			AceKey that = (AceKey) o;
			return acl.equals(that.acl) &&
					sid.equals(that.sid) &&
					permission.equals(that.permission);
		}

		@Override
		public int hashCode() {
			int result = acl.hashCode();
			result = 31 * result + sid.hashCode();
			result = 31 * result + permission.hashCode();
			return result;
		}
	}



	@Transactional(readOnly = true)
	@Override
	public List<ServeiDto> findAmbEntitat(Long entitatId)
			throws EntitatNotFoundException {
		log.debug("Cercant els servicios actius per a l'entitat (id="
				+ entitatId + ")");
		Entitat entitat = entitatRepository.findById(entitatId).orElse(null);
		if (entitat == null) {
			log.debug("No s'ha trobat l'entitat (id=" + entitatId + ")");
			throw new EntitatNotFoundException();
		}
		List<ServeiDto> resposta = new ArrayList<ServeiDto>();
		List<Servicio> servicios = getScspHelper().findServicioAll();
		for (Servicio servicio : servicios) {
			boolean trobat = false;
			for (String servei : entitat.getServeis()) {
				if (servei.equals(servicio.getCodCertificado())) {
					trobat = true;
					break;
				}
			}
			if (trobat)
				resposta.add(toServeiDto(servicio));
		}
		return resposta;
	}

	@Transactional(readOnly = true)
	@Override
	public List<ServeiDto> findAmbEntitat(Long entitatId, String filtre)
			throws EntitatNotFoundException {
		log.debug("Cercant els servicios actius per a l'entitat (id="
				+ entitatId + ") y filtre: " + filtre);
		Entitat entitat = entitatRepository.findById(entitatId).orElse(null);
		if (entitat == null) {
			log.debug("No s'ha trobat l'entitat (id=" + entitatId + ")");
			throw new EntitatNotFoundException();
		}
		List<ServeiDto> resposta = new ArrayList<ServeiDto>();
		List<Servicio> servicios = getScspHelper().findServicioAll();
		for (Servicio servicio : servicios) {
			boolean trobat = false;
			for (String servei : entitat.getServeis()) {
				if (servei.equals(servicio.getCodCertificado()) &&
						((filtre == null || filtre.isEmpty()) ||
								(filtre != null && !filtre.isEmpty() &&
										(servicio.getCodCertificado().toLowerCase().contains(filtre.toLowerCase()) ||
												servicio.getDescripcion().toLowerCase().contains(filtre.toLowerCase()))))) {
					trobat = true;
					break;
				}
			}
			if (trobat)
				resposta.add(toServeiDto(servicio));
		}
		return resposta;
	}

	@Transactional(readOnly = true)
	@Override
	public List<ServeiDto> findAmbEntitatIProcediment(
			Long entitatId,
			Long procedimentId) throws EntitatNotFoundException, ProcedimentNotFoundException {
		log.debug("Cercant els servicios (entitatId=" + entitatId + ", procedimentId=" + procedimentId + ")");
		Entitat entitat = entitatRepository.findById(entitatId).orElse(null);
		if (entitat == null) {
			log.debug("No s'ha trobat l'entitat (id=" + entitatId + ")");
			throw new EntitatNotFoundException();
		}
		Procediment procediment = procedimentRepository.findById(procedimentId).orElse(null);
		if (procediment == null) {
			log.debug("No s'ha trobat el procediment (id=" + procedimentId + ")");
			throw new ProcedimentNotFoundException();
		}
		List<ProcedimentServei> procedimentServeis = procedimentServeiRepository.findByEntitatIdAndProcedimentId(
				entitatId,
				procedimentId);
		List<ServeiDto> resposta = new ArrayList<ServeiDto>();
		List<Servicio> servicios = getScspHelper().findServicioAll();
		for (Servicio servicio : servicios) {
			boolean trobat = false;
			for (ProcedimentServei procedimentServei : procedimentServeis) {
				if (procedimentServei.getServei().equals(servicio.getCodCertificado())) {
					trobat = true;
					break;
				}
			}
			if (trobat)
				resposta.add(toServeiDto(servicio));
		}
		return resposta;
	}

	@Transactional(readOnly = true)
	@Override
	public List<ServeiDto> findAmbProcediment(
			Long procedimentId) throws ProcedimentNotFoundException {
		log.debug("Cercant els servicios (procedimentId=" + procedimentId + ")");
		Procediment procediment = procedimentRepository.findById(procedimentId).orElse(null);
		if (procediment == null) {
			log.debug("No s'ha trobat el procediment (id=" + procedimentId + ")");
			throw new ProcedimentNotFoundException();
		}
		List<ProcedimentServei> procedimentServeis = procedimentServeiRepository.findByProcedimentId(
				procedimentId);
		List<ServeiDto> resposta = new ArrayList<ServeiDto>();
		List<Servicio> servicios = getScspHelper().findServicioAll();
		for (Servicio servicio : servicios) {
			boolean trobat = false;
			for (ProcedimentServei procedimentServei : procedimentServeis) {
				if (procedimentServei.getServei().equals(servicio.getCodCertificado())) {
					trobat = true;
					break;
				}
			}
			if (trobat)
				resposta.add(toServeiDto(servicio));
		}
		return resposta;
	}

	@Transactional(readOnly = true)
	@Override
	public List<ServeiDto> findAmbEntitatIProcediment(
			Long entitatId,
			Long procedimentId,
			String filtre) throws EntitatNotFoundException, ProcedimentNotFoundException {
		log.debug("Cercant els servicios (entitatId=" + entitatId + ", procedimentId=" + procedimentId + ", filtre=" + filtre + "\")");
		Entitat entitat = entitatRepository.findById(entitatId).orElse(null);
		if (entitat == null) {
			log.debug("No s'ha trobat l'entitat (id=" + entitatId + ")");
			throw new EntitatNotFoundException();
		}
		Procediment procediment = procedimentRepository.findById(procedimentId).orElse(null);
		if (procediment == null) {
			log.debug("No s'ha trobat el procediment (id=" + procedimentId + ")");
			throw new ProcedimentNotFoundException();
		}
		List<ProcedimentServei> procedimentServeis = procedimentServeiRepository.findByEntitatIdAndProcedimentId(
				entitatId,
				procedimentId);
		List<ServeiDto> resposta = new ArrayList<ServeiDto>();
		List<Servicio> servicios = getScspHelper().findServicioAll();
		for (Servicio servicio : servicios) {
			boolean trobat = false;
			for (ProcedimentServei procedimentServei : procedimentServeis) {
				if (procedimentServei.getServei().equals(servicio.getCodCertificado()) &&
						((filtre == null || filtre.isEmpty()) ||
								(filtre != null && !filtre.isEmpty() &&
										(servicio.getCodCertificado().toLowerCase().contains(filtre.toLowerCase()) ||
												servicio.getDescripcion().toLowerCase().contains(filtre.toLowerCase()))))) {
					trobat = true;
					break;
				}
			}
			if (trobat)
				resposta.add(toServeiDto(servicio));
		}
		return resposta;
	}

    @Transactional(readOnly = true)
    @Override
    public List<ServeiDto> findAmbEntitatNotInProcediment(
            Long entitatId,
            Long procedimentId) throws EntitatNotFoundException, ProcedimentNotFoundException {
        log.debug("Cercant els serveis (entitatId=" + entitatId + ", procedimentId=" + procedimentId + ")");
        Entitat entitat = entitatRepository.findById(entitatId).orElse(null);
        if (entitat == null) {
            log.debug("No s'ha trobat l'entitat (id=" + entitatId + ")");
            throw new EntitatNotFoundException();
        }
        Procediment procediment = procedimentRepository.findById(procedimentId).orElse(null);
        if (procediment == null) {
            log.debug("No s'ha trobat el procediment (id=" + procedimentId + ")");
            throw new ProcedimentNotFoundException();
        }
        List<ProcedimentServei> procedimentServeis = procedimentServeiRepository.findByEntitatIdAndProcedimentId(
                entitatId,
                procedimentId);
        // Serveis que es troben actualment associats al procediment
        List<String> serveisProcediment = new ArrayList<>();
        if (procedimentServeis != null && !procedimentServeis.isEmpty()) {
            for (ProcedimentServei ps : procedimentServeis) {
                serveisProcediment.add(ps.getServei());
            }
        }
        // Serveis de l'entitat que no es troben actualment al procediment
        List<String> serveis = entitatServeiRepository.findServeisByEntitatId(entitat.getId());
        serveis.removeAll(serveisProcediment);

        List<ServeiDto> resposta = new ArrayList<ServeiDto>();
        List<Servicio> servicios = getScspHelper().findServicioAll();
        for (Servicio servicio : servicios) {
            boolean trobat = false;
            for (String serveiCodi : serveis) {
                if (serveiCodi.equals(servicio.getCodCertificado())) {
                    trobat = true;
                    break;
                }
            }
            if (trobat)
                resposta.add(toServeiDto(servicio));
        }
        return resposta;
    }

	@Transactional(readOnly = true)
	@Override
	public List<ProcedimentServeiDto> findPermesosAmbEntitatIUsuari(
			Long entitatId,
			String usuariCodi) throws EntitatNotFoundException {
		log.debug("Cercant serveis permesos per l'usuari (" +
				"entitatId=" + entitatId + ", " +
				"usuariCodi=" + usuariCodi + ")");
		Entitat entitat = entitatRepository.findById(entitatId).orElse(null);
		if (entitat == null) {
			log.debug("No s'ha trobat l'entitat (id=" + entitatId + ")");
			throw new EntitatNotFoundException();
		}
		List<ProcedimentServei> procedimentServeis = procedimentServeiRepository.findByEntitatId(entitatId);
		PermisosHelper.filterGrantedAll(
				procedimentServeis,
				new ObjectIdentifierExtractor<ProcedimentServei>() {
					public Long getObjectIdentifier(ProcedimentServei object) {
						return object.getId();
					}
				},
				ProcedimentServei.class,
				new Permission[] {BasePermission.READ},
				aclService,
				usuariHelper.generarUsuariAutenticat(
						usuariCodi,
						false));
		List<ProcedimentServeiDto> resposta = new ArrayList<ProcedimentServeiDto>();
		for (ProcedimentServei procedimentServei: procedimentServeis) {
			ProcedimentServeiDto psd = new ProcedimentServeiDto();
			psd.setProcediment(
					dtoMappingHelper.getMapperFacade().map(
							procedimentServei.getProcediment(),
							ProcedimentDto.class));
			psd.setServei(
					toServeiDto(
							getScspHelper().getServicio(
									procedimentServei.getServei())));
			resposta.add(psd);
		}
		return resposta;
	}

	@Transactional(readOnly = true)
	@Override
	public Integer countPermesosAmbEntitatIUsuari(Long entitatId, String usuariCodi) {
		List<ProcedimentServei> procedimentServeis = procedimentServeiRepository.findByEntitatId(entitatId);
		if (procedimentServeis == null || procedimentServeis.isEmpty()) {
			return 0;
		}
		PermisosHelper.filterGrantedAll(
				procedimentServeis,
				new ObjectIdentifierExtractor<ProcedimentServei>() {
					public Long getObjectIdentifier(ProcedimentServei object) {
						return object.getId();
					}
				},
				ProcedimentServei.class,
				new Permission[] {BasePermission.READ},
				aclService,
				usuariHelper.generarUsuariAutenticat(
						usuariCodi,
						false));
		return procedimentServeis.size();
	}

	@Transactional(readOnly = true)
	@Override
	public List<ServeiDto> findPermesosAmbProcedimentPerDelegat(
			Long entitatId,
			Long procedimentId) throws EntitatNotFoundException, ProcedimentNotFoundException {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		log.debug("Cercant serveis permesos pel delegat (entitatId=" + entitatId + ", procedimentId=" + procedimentId + ", usuariCodi=" + auth.getName() + ")");
		return self.getServeiPermesosPerDelegat(entitatId, procedimentId, auth);
	}

	@Cacheable(value = "serveiPermesosPerDelegat", key = "#auth.name + ':' + #entitatId + ':' + #procedimentId")
	@Transactional(readOnly = true)
	@Override
	public List<ServeiDto> getServeiPermesosPerDelegat(Long entitatId, Long procedimentId, Authentication auth) throws EntitatNotFoundException, ProcedimentNotFoundException {
		Entitat entitat = entitatRepository.findById(entitatId).orElse(null);
		if (entitat == null) {
			log.error("No s'ha trobat l'entitat (id=" + entitatId + ")");
			throw new EntitatNotFoundException();
		}
		Procediment procediment = null;
		if (procedimentId != null) {
			procediment = procedimentRepository.findById(procedimentId).orElse(null);
			if (procediment == null)
				throw new ProcedimentNotFoundException();
		}
		EntitatUsuari entitatUsuari = entitatUsuariRepository.findByEntitatIdAndUsuariCodi(
				entitat.getId(),
				auth.getName());
		if (entitatUsuari != null && entitatUsuari.isDelegat() && entitatUsuari.isActiu()) {
			List<String> permesos = serveiHelper.findServeisPermesosPerUsuari(
					entitat.getId(),
					(procediment != null) ? procediment.getCodi() : null,
					auth);
			List<ServeiDto> resposta = new ArrayList<ServeiDto>();
			for (String servei: permesos) {
				resposta.add(toServeiDto(getScspHelper().getServicio(servei)));
			}
			return resposta;
		} else {
			return new ArrayList<ServeiDto>();
		}
	}

	@Transactional(readOnly = true)
	@Override
	public List<EmisorDto> findEmisorAll() {
		log.debug("Obtenint llistat d'emisors SCSP");
		List<EmisorDto> resposta = new ArrayList<EmisorDto>();
		for (EmisorCertificado emisor: getScspHelper().findEmisorCertificadoAll()) {
			EmisorDto dto = new EmisorDto();
			dto.setId(emisor.getId());
			dto.setNom(emisor.getNombre());
			dto.setCif(emisor.getCif());
			resposta.add(dto);
		}
		return resposta;
	}

	@Transactional(readOnly = true)
	@Override
	public List<ClauPublicaDto> findClauPublicaAll() {
		log.debug("Obtenint llistat de claus públiques SCSP");
		List<ClauPublicaDto> resposta = new ArrayList<ClauPublicaDto>();
		for (ClavePublica clavePublica: getScspHelper().findClavePublicaAll()) {
			if (clavePublica != null) {
				ClauPublicaDto dto = new ClauPublicaDto();
				dto.setAlies(clavePublica.getAlias());
				dto.setNom(clavePublica.getNombre());
				dto.setNumSerie(clavePublica.getNumeroSerie());
				resposta.add(dto);
			}
		}
		return resposta;
	}

	@Transactional(readOnly = true)
	@Override
	public List<ClauPrivadaDto> findClauPrivadaAll() {
		log.debug("Obtenint llistat de claus privades SCSP");
		List<ClauPrivadaDto> resposta = new ArrayList<ClauPrivadaDto>();
		for (ClavePrivada clavePrivada: getScspHelper().findClavePrivadaAll()) {
			if (clavePrivada != null) {
				ClauPrivadaDto dto = new ClauPrivadaDto();
				dto.setAlies(clavePrivada.getAlias());
				dto.setNom(clavePrivada.getNombre());
				dto.setNumSerie(clavePrivada.getNumeroSerie());
				resposta.add(dto);
			}
		}
		return resposta;
	}

	@Transactional(readOnly = true)
	@Override
	public ArbreDto<DadaEspecificaDto> generarArbreDadesEspecifiques(
			String serveiCodi) throws ServeiNotFoundException, ScspException {
		log.debug("Generant arbre de dades específiques per al servei (codi=" + serveiCodi + ")");
		Servicio servicio = getServicioByCode(serveiCodi);
		if (servicio == null) {
			log.debug("No s'ha trobat el servicio (codi=" + serveiCodi + ")");
			throw new ServeiNotFoundException();
		}
		try {
			ArbreDto<DadaEspecificaDto> arbre = new ArbreDto<DadaEspecificaDto>();
			Tree<DadesEspecifiquesNode> tree = getScspHelper().generarArbreDadesEspecifiques(
					serveiCodi,
					isGestioXsdActiva(serveiCodi));
			//Tree<DadesEspecifiquesNode> tree = getScspHelper().generarArbreDadesEspecifiques(serveiCodi);
			if (tree != null && tree.getRootElement() != null) {
				NodeDto<DadaEspecificaDto> arrel = new NodeDto<DadaEspecificaDto>();
				copiarArbreDadesEspecifiques(
						tree.getRootElement(),
						arrel,
						new ArrayList<String>());
				arbre.setArrel(arrel);
			}
			return arbre;
		} catch (Exception ex) {
			log.error(
					"Error al generar arbre de dades específiques per al servei (codi=" + serveiCodi + ")",
					ex);
			throw new ScspException(
					"Error al generar arbre de dades específiques per al servei (codi=" + serveiCodi + ")",
					ex);
		}
	}

    /*@Transactional(readOnly = true)
	@Override
	public ArbreDto<DadaEspecificaDto> generarArbreDadesEspecifiques(
			String serveiCodi,
			boolean gestioXsdActiva) throws ServeiNotFoundException, ScspException {
		log.debug("Generant arbre de dades específiques per al servei (codi=" + serveiCodi + ")");
		Servicio servicio = getServicioByCode(serveiCodi);
		if (servicio == null) {
			log.debug("No s'ha trobat el servicio (codi=" + serveiCodi + ")");
			throw new ServeiNotFoundException();
		}
		try {
			ArbreDto<DadaEspecificaDto> arbre = new ArbreDto<DadaEspecificaDto>();
			Tree<DadesEspecifiquesNode> tree;
			if (gestioXsdActiva) {
				tree = getScspHelper().generarArbreDadesEspecifiques(serveiCodi, gestioXsdActiva);
			} else {
				tree = getScspHelper().generarArbreDadesEspecifiques(serveiCodi);
			}
			if (tree != null && tree.getRootElement() != null) {
				NodeDto<DadaEspecificaDto> arrel = new NodeDto<DadaEspecificaDto>();
				copiarArbreDadesEspecifiques(
						tree.getRootElement(),
						arrel,
						new ArrayList<String>());
				arbre.setArrel(arrel);
			}
			return arbre;
		} catch (Exception ex) {
			log.error(
					"Error al generar arbre de dades específiques per al servei (codi=" + serveiCodi + ")",
					ex);
			throw new ScspException(
					"Error al generar arbre de dades específiques per al servei (codi=" + serveiCodi + ")",
					ex);
		}
	}*/

	@Transactional(rollbackFor = ServeiNotFoundException.class)
	@Override
	public ServeiCampDto createServeiCamp(
			String serveiCodi,
			String path) throws ServeiNotFoundException {
		log.debug("Creant camp per al servei (codi=" + serveiCodi + ")");
		Servicio servicio = getServicioByCode(serveiCodi);
		if (servicio == null) {
			log.debug("No s'ha trobat el servicio (codi=" + serveiCodi + ")");
			throw new ServeiNotFoundException();
		}
		List<ServeiCamp> camps = serveiCampRepository.findByServeiAndGrupOrderByOrdreAsc(
				serveiCodi,
				true,
				null);
		ServeiCamp serveiCamp = null;
		for (ServeiCamp camp: camps) {
			if (camp.getPath().equals(path)) {
				serveiCamp = camp;
				break;
			}
		}
		// Només crea el camp si no existeix.
		// Si el camp ja està creat no fa res.
		if (serveiCamp == null) {
			serveiCamp = ServeiCamp.getBuilder(
					serveiCodi,
					path,
					camps.size(),
					DEFAULT_FIELD_SIZE).build();
			if (esServeiCampEnum(serveiCodi, path)) {
				serveiCamp.updateTipus(ServeiCampTipus.ENUM);
				// Configura les descripcions de les opcions del enumerat
				// amb els valor per defecte.
				try {
					Tree<DadesEspecifiquesNode> tree = getScspHelper().generarArbreDadesEspecifiques(
							serveiCodi,
							isGestioXsdActiva(serveiCodi));
					DadesEspecifiquesNode nodeEnum = trobarNodeAmbPath(
							tree.getRootElement(),
							path,
							new ArrayList<String>());
					serveiCamp.updateEnumDescripcions(
							nodeEnum.getEnumValues().toArray(new String[nodeEnum.getEnumValues().size()]));
				} catch (Exception ex) {
					log.error(
							"Error al generar arbre de dades específiques per al servei (codi=" + serveiCodi + ")",
							ex);
				}
			}
			cacheHelper.evictDadesEspecifiques(serveiCodi);
			if (ServeiCampTipus.isEnumOLloc(serveiCamp.getTipus())) {
				cacheHelper.evictEnumeratsPerServei(serveiCamp.getServei());
			}
		}
		return dtoMappingHelper.getMapperFacade().map(
				serveiCampRepository.save(serveiCamp),
				ServeiCampDto.class);
	}

	@Transactional(rollbackFor = ServeiCampNotFoundException.class)
	@Override
	public ServeiCampDto updateServeiCamp(
			ServeiCampDto modificat) throws ServeiCampNotFoundException {
		log.debug("Modificant el camp (id=" + modificat.getId() + ") del servei");
		ServeiCamp serveiCamp = serveiCampRepository.findById(modificat.getId()).orElse(null);
		if (serveiCamp == null) {
			log.debug("No s'ha trobat el camp (id=" + modificat.getId() + ") del servei");
			throw new ServeiCampNotFoundException();
		}
		ServeiCamp campPare = null;
		if (modificat.getCampPare() != null) {
			campPare = serveiCampRepository.findById(modificat.getCampPare().getId()).orElse(null);
		}
		ServeiCamp validacioDataCmpCamp2 = null;
		if (modificat.getValidacioDataCmpCamp2() != null) {
			validacioDataCmpCamp2 = serveiCampRepository.findById(modificat.getValidacioDataCmpCamp2().getId())
					.orElse(null);
		}
		serveiCamp.update(
				toServeiTipus(modificat.getTipus()),
				modificat.getEtiqueta(),
				modificat.getMida(),
				modificat.getValorPerDefecte(),
				modificat.getComentari(),
				modificat.getEnumDescripcions(),
				modificat.getDataFormat(),
				campPare,
				modificat.getValorPare(),
				serveiCamp.getGrup(),
				modificat.isInicialitzar(),
				modificat.isObligatori(),
				modificat.isModificable(),
				modificat.isVisible(),
				modificat.getValidacioRegexp(),
				modificat.getValidacioMin(),
				modificat.getValidacioMax(),
				modificat.getValidacioDataCmpOperacio(),
				validacioDataCmpCamp2,
				modificat.getValidacioDataCmpNombre(),
				modificat.getValidacioDataCmpTipus());
		cacheHelper.evictDadesEspecifiques(serveiCamp.getServei());
		if (ServeiCampTipus.isEnumOLloc(serveiCamp.getTipus())) {
			cacheHelper.evictEnumeratsPerServei(serveiCamp.getServei());
		}
		return dtoMappingHelper.getMapperFacade().map(
				serveiCamp,
				ServeiCampDto.class);
	}

	@Transactional(rollbackFor = ServeiCampNotFoundException.class)
	@Override
	public ServeiCampDto deleteServeiCamp(Long serveiCampId) throws ServeiCampNotFoundException {
		log.debug("Esborrant el camp (id=" + serveiCampId + ") del servei");
		ServeiCamp perEsborrar = serveiCampRepository.findById(serveiCampId).orElse(null);
		if (perEsborrar == null) {
			log.debug("No s'ha trobat el camp (id=" + serveiCampId + ") del servei");
			throw new ServeiCampNotFoundException();
		}
		// Si te camps fills esborra la dependència de cada fill del
		// camp que volem esborrar
		for (ServeiCamp fill: perEsborrar.getCampsFills())
			fill.deleteCampPare();
		// Esborra el camp
		serveiCampRepository.delete(perEsborrar);
		// Reordena els altres camps del servei
		List<ServeiCamp> serveis = serveiCampRepository.findByServeiAndGrupOrderByOrdreAsc(
				perEsborrar.getServei(),
				perEsborrar.getGrup() == null,
				perEsborrar.getGrup());
		for (int i = 0; i < serveis.size(); i++)
			serveis.get(i).updateOrdre(i);
		cacheHelper.evictDadesEspecifiques(perEsborrar.getServei());
		return dtoMappingHelper.getMapperFacade().map(
				perEsborrar,
				ServeiCampDto.class);
	}

	@Transactional(rollbackFor = ServeiCampNotFoundException.class)
	@Override
	public void moveServeiCamp(
			String serveiCodi,
			Long serveiCampId,
			int indexDesti) throws ServeiCampNotFoundException {
		log.debug("Movent el camp del servei (codi=" + serveiCodi + ", serveiCampId=" + serveiCampId + ", " + indexDesti + ")");
		ServeiCamp perMoure = serveiCampRepository.findById(serveiCampId).orElse(null);
		if (perMoure == null) {
			log.debug("No s'ha trobat el camp (id=" + serveiCampId + ") del servei");
			throw new ServeiCampNotFoundException();
		}
		List<ServeiCamp> camps = serveiCampRepository.findByServeiAndGrupOrderByOrdreAsc(
				serveiCodi,
				perMoure.getGrup() == null,
				perMoure.getGrup());
		int indexOrigen = perMoure.getOrdre();
		if (indexOrigen >= camps.size()) {
			log.debug("No s'ha trobat el camp (index=" + indexOrigen + ") del servei (codi=" + serveiCodi + ")");
			throw new ServeiCampNotFoundException();
		}
		if (indexOrigen != indexDesti) {
			camps.add(indexDesti, camps.remove(indexOrigen));
			for (int i = 0; i < camps.size(); i++)
				camps.get(i).updateOrdre(i);
			// Les dades específiques (API de recobriment) es retornen ordenades i estan en caché
			cacheHelper.evictDadesEspecifiques(perMoure.getServei());
		}
	}

	@Transactional(rollbackFor = {ServeiCampNotFoundException.class, ServeiCampGrupNotFoundException.class})
	@Override
	public void agrupaServeiCamp(
			Long serveiCampId,
			Long serveiCampGrupId) throws ServeiCampNotFoundException, ServeiCampGrupNotFoundException {
		log.debug("Agrupant el camp (serveiCampId=" + serveiCampId + ", serveiCampGrupId=" + serveiCampGrupId + ")");
		ServeiCamp perAgrupar = serveiCampRepository.findById(serveiCampId).orElse(null);
		if (perAgrupar == null) {
			log.debug("No s'ha trobat el camp (id=" + serveiCampId + ")");
			throw new ServeiCampNotFoundException();
		}
		ServeiCampGrup grupOrigen = perAgrupar.getGrup();
		// Canvia el grup
		ServeiCampGrup grupDesti = null;
		if (serveiCampGrupId != null) {
			grupDesti = serveiCampGrupRepository.findById(serveiCampGrupId).orElse(null);
			if (grupDesti == null) {
				log.debug("No s'ha trobat el grup (id=" + serveiCampGrupId + ")");
				throw new ServeiCampGrupNotFoundException();
			}
		}
		List<ServeiCamp> campsGrupDesti = serveiCampRepository.findByServeiAndGrupOrderByOrdreAsc(
				perAgrupar.getServei(),
				grupDesti == null,
				grupDesti);
		perAgrupar.updateGrup(grupDesti);
		perAgrupar.updateOrdre(campsGrupDesti.size());
		// Reordena el grup d'origen
		List<ServeiCamp> campsGrupOrigen = serveiCampRepository.findByServeiAndGrupOrderByOrdreAsc(
				perAgrupar.getServei(),
				grupOrigen == null,
				grupOrigen);
		for (int i = 0; i < campsGrupOrigen.size(); i++)
			campsGrupOrigen.get(i).updateOrdre(i);

		cacheHelper.evictDadesEspecifiques(perAgrupar.getServei());
	}

	@Transactional(readOnly = true)
	@Override
	public List<ServeiCampDto> findServeiCamps(String serveiCodi) throws ServeiNotFoundException {
		log.debug("Cercant els camps pel servicio (codi=" + serveiCodi + ")");
		Servicio servicio = getServicioByCode(serveiCodi);
		if (servicio == null) {
			log.debug("No s'ha trobat el servicio (codi=" + serveiCodi + ")");
			throw new ServeiNotFoundException();
		}
		List<ServeiCamp> camps = serveiCampRepository.findByServeiOrderByGrupOrdreAsc(serveiCodi);
		return dtoMappingHelper.getMapperFacade().mapAsList(
				camps,
				ServeiCampDto.class);
	}

	@Transactional
	@Override
	public void marcarArrelResposta(String serveiCodi, String path) {
		log.debug("Marcar arrelResposta per al servei (codi=" + serveiCodi + ") i path=" + path);
		// Desa el path seleccionat a ServeiConfig en lloc de marcar un camp
		ServeiConfig cfg = serveiConfigRepository.findByServei(serveiCodi);
		if (cfg != null) {
            cfg.setArrelRespostaPath(path);
            serveiConfigRepository.save(cfg);
        }
	}

	@Transactional
	@Override
	public void desmarcarArrelResposta(String serveiCodi) {
		log.debug("Desmarcar arrelResposta per al servei (codi=" + serveiCodi + ")");
		ServeiConfig cfg = serveiConfigRepository.findByServei(serveiCodi);
		if (cfg != null) {
			cfg.setArrelRespostaPath(null);
			serveiConfigRepository.save(cfg);
		}
	}

	@Transactional(readOnly = true)
	@Override
	public String getArrelRespostaPath(String serveiCodi) {
		ServeiConfig cfg = serveiConfigRepository.findByServei(serveiCodi);
		return cfg != null ? cfg.getArrelRespostaPath() : null;
	}

	@Transactional(rollbackFor = ServeiNotFoundException.class)
	@Override
	public ServeiCampGrupDto createServeiCampGrup(ServeiCampGrupDto serveiCampGrup) throws ServeiNotFoundException {
		log.debug("Creant nou grup de camps (serveiCodi=" + serveiCampGrup.getServei() + ", nom=" + serveiCampGrup.getNom() + ")");
		Servicio servicio = getScspHelper().getServicio(serveiCampGrup.getServei());
		if (servicio == null) {
			log.debug("No s'ha trobat el servicio (codi=" + serveiCampGrup.getServei() + ")");
			throw new ServeiNotFoundException();
		}
		ServeiCampGrup pare = null;
		if (serveiCampGrup.getPareId() != null) {
			pare = serveiCampGrupRepository.findById(serveiCampGrup.getPareId()).orElse(null);
		}
		int grupsExistents = serveiCampGrupRepository.countByServeiAndPareOrderByOrdreAsc(
				serveiCampGrup.getServei(),
				pare == null,
				pare);
		ServeiCampGrup perCrear = ServeiCampGrup.getBuilder(
				serveiCampGrup.getServei(),
				pare,
				serveiCampGrup.getNom(),
				serveiCampGrup.getAjuda(),
				grupsExistents).build();
		return dtoMappingHelper.getMapperFacade().map(
				serveiCampGrupRepository.save(perCrear),
				ServeiCampGrupDto.class);
	}

	@Transactional(rollbackFor = ServeiCampGrupNotFoundException.class)
	@Override
	public ServeiCampGrupDto updateServeiCampGrup(ServeiCampGrupDto serveiCampGrup) throws ServeiCampGrupNotFoundException {
		log.debug("Modificant grup de camps (id=" + serveiCampGrup.getId() + ")");
		ServeiCampGrup perModificar = serveiCampGrupRepository.findById(serveiCampGrup.getId()).orElse(null);
		if (perModificar == null) {
			log.debug("No s'ha trobat el grup de camps (id=" + serveiCampGrup.getId() + ")");
			throw new ServeiCampGrupNotFoundException();
		}
		perModificar.update(serveiCampGrup.getNom(), serveiCampGrup.getAjuda());
		cacheHelper.evictDadesEspecifiques(perModificar.getServei());
		return dtoMappingHelper.getMapperFacade().map(
				perModificar,
				ServeiCampGrupDto.class);
	}

	@Transactional(rollbackFor = ServeiCampGrupNotFoundException.class)
	@Override
	public ServeiCampGrupDto deleteServeiCampGrup(Long serveiCampGrupId) throws ServeiCampGrupNotFoundException {
		log.debug("Esborrant grup de camps (id=" + serveiCampGrupId + ")");
		ServeiCampGrup perEsborrar = serveiCampGrupRepository.findById(serveiCampGrupId).orElse(null);
		if (perEsborrar == null) {
			log.debug("No s'ha trobat el grup de camps (id=" + serveiCampGrupId + ")");
			throw new ServeiCampGrupNotFoundException();
		}
		// Esborra els subgrups
		List<ServeiCampGrup> subgrups = serveiCampGrupRepository.findByServeiAndPareOrderByOrdreAsc(perEsborrar.getServei(), false, perEsborrar);
		for (ServeiCampGrup subgrup: subgrups) {
			deleteServeiCampGrup(subgrup.getId());
		}
		// Deslliga els camps del grup per a evitar esborrar-los, i reordena
		int index = serveiCampRepository.countByServeiAndGrupOrderByOrdreAsc(
				perEsborrar.getServei(),
				perEsborrar.getPare() == null,
				perEsborrar.getPare());
		for (ServeiCamp camp: perEsborrar.getCamps()) {
			camp.updateGrup(perEsborrar.getPare());
			camp.updateOrdre(index++);
			if (perEsborrar.getPare() != null) {
				perEsborrar.getPare().getCamps().add(camp);
			}
		}
		perEsborrar.getCamps().clear();
		perEsborrar.updatePare(null);
		serveiCampGrupRepository.flush();
		// Esborra el grup
		serveiCampGrupRepository.deleteById(perEsborrar.getId());
		cacheHelper.evictDadesEspecifiques(perEsborrar.getServei());
		return dtoMappingHelper.getMapperFacade().map(
				perEsborrar,
				ServeiCampGrupDto.class);
	}

	@Transactional(rollbackFor = ServeiCampGrupNotFoundException.class)
	@Override
	public void moveServeiCampGrup(
			Long serveiCampGrupId,
			boolean up) throws ServeiCampGrupNotFoundException {
		log.debug("Movent grup de camps (id=" + serveiCampGrupId + ", up=" + up + ")");
		ServeiCampGrup perMoure = serveiCampGrupRepository.findById(serveiCampGrupId).orElse(null);
		if (perMoure == null) {
			log.debug("No s'ha trobat el grup de camps (id=" + serveiCampGrupId + ")");
			throw new ServeiCampGrupNotFoundException();
		}
		List<ServeiCampGrup> grups = serveiCampGrupRepository.findByServeiAndPareOrderByOrdreAsc(
				perMoure.getServei(),
				perMoure.getPare() == null,
				perMoure.getPare());
		if (up && perMoure.getOrdre() > 0) {
			grups.get(perMoure.getOrdre() - 1).updateOrdre(perMoure.getOrdre());
			perMoure.updateOrdre(perMoure.getOrdre() - 1);
		}
		if (!up && perMoure.getOrdre() < grups.size() - 1) {
			grups.get(perMoure.getOrdre() + 1).updateOrdre(perMoure.getOrdre());
			perMoure.updateOrdre(perMoure.getOrdre() + 1);
		}
		// L'ordre dels camps a les dades específiques depèn de l'ordre dels grups
		cacheHelper.evictDadesEspecifiques(perMoure.getServei());
	}

	@Transactional(readOnly = true)
	@Override
	public List<ServeiCampGrupDto> findServeiCampGrups(String serveiCodi) throws ServeiNotFoundException {
		log.debug("Cercant els grups de camps pel servicio (codi=" + serveiCodi + ")");
		Servicio servicio = getServicioByCode(serveiCodi);
		if (servicio == null) {
			log.debug("No s'ha trobat el servicio (codi=" + serveiCodi + ")");
			throw new ServeiNotFoundException();
		}
		List<ServeiCampGrup> serveiCampGrups = serveiCampGrupRepository.findByServeiAndPareIsNullOrderByOrdreAsc(serveiCodi);
		return dtoMappingHelper.getMapperFacade().mapAsList(
				serveiCampGrups,
				ServeiCampGrupDto.class);
	}

	@Transactional(readOnly = true)
	@Override
	public List<ServeiCampGrupDto> findServeiCampGrupsAndSubgrups(String serveiCodi) throws ServeiNotFoundException {
		log.debug("Cercant els grups i subgrups de camps pel servicio (codi=" + serveiCodi + ")");
		Servicio servicio = getServicioByCode(serveiCodi);
		if (servicio == null) {
			log.debug("No s'ha trobat el servicio (codi=" + serveiCodi + ")");
			throw new ServeiNotFoundException();
		}
		List<ServeiCampGrup> serveiCampGrups = serveiCampGrupRepository.findByServei(serveiCodi);
		return dtoMappingHelper.getMapperFacade().mapAsList(
				serveiCampGrups,
				ServeiCampGrupDto.class);
	}

	@Transactional(readOnly = true)
	@Override
	public ServeiCampGrupDto serveiCampGrupFindByNom(String serveiCodi, String nom) {
		return dtoMappingHelper.getMapperFacade().map(
				serveiCampGrupRepository.findByNom(serveiCodi, nom),
				ServeiCampGrupDto.class);
	}

	@Transactional(rollbackFor = ServeiNotFoundException.class)
	@Override
	public ServeiBusDto createServeiBus(
			ServeiBusDto creat) throws ServeiNotFoundException, EntitatNotFoundException {
		log.debug("Creant redirecció del bus pel servicio (codi=" + creat.getServei() + ")");
		Servicio servicio = getScspHelper().getServicio(creat.getServei());
		if (servicio == null) {
			log.debug("No s'ha trobat el servicio (codi=" + creat.getServei() + ")");
			throw new ServeiNotFoundException();
		}
		Entitat entitat = entitatRepository.findById(creat.getEntitat().getId()).orElse(null);
		if (entitat == null) {
			log.debug("No s'ha trobat l'entitat (codi=" + creat.getEntitat().getId() + ")");
			throw new EntitatNotFoundException();
		}
		ServeiBus serveiBus = ServeiBus.getBuilder(
				creat.getServei(),
				creat.getUrlDesti(),
				entitat).build();
		return dtoMappingHelper.getMapperFacade().map(
				serveiBusRepository.save(serveiBus),
				ServeiBusDto.class);
	}

	@Transactional(rollbackFor = ServeiBusNotFoundException.class)
	@Override
	public ServeiBusDto updateServeiBus(
			ServeiBusDto modificat) throws ServeiBusNotFoundException, EntitatNotFoundException {
		log.debug("Modificant redirecció del bus pel servicio (codi=" + modificat.getServei() + ")");
		ServeiBus serveiBus = serveiBusRepository.findById(modificat.getId()).orElse(null);
		if (serveiBus == null) {
			log.debug("No s'ha trobat la redirecció del bus (id=" + modificat.getId() + ")");
			throw new ServeiBusNotFoundException();
		}
		Entitat entitat = entitatRepository.findById(modificat.getEntitat().getId()).orElse(null);
		if (entitat == null) {
			log.debug("No s'ha trobat l'entitat (codi=" + modificat.getEntitat().getId() + ")");
			throw new EntitatNotFoundException();
		}
		serveiBus.update(
				modificat.getUrlDesti(),
				entitat);
		return dtoMappingHelper.getMapperFacade().map(
				serveiBus,
				ServeiBusDto.class);
	}

	@Transactional(rollbackFor = ServeiBusNotFoundException.class)
	@Override
	public ServeiBusDto deleteServeiBus(
			Long serveiBusId) throws ServeiBusNotFoundException {
		log.debug("Esborrant redirecció del bus (id=" + serveiBusId + ")");
		ServeiBus serveiBus = serveiBusRepository.findById(serveiBusId).orElse(null);
		if (serveiBus == null) {
			log.debug("No s'ha trobat la redirecció del bus (id=" + serveiBusId + ")");
			throw new ServeiBusNotFoundException();
		}
		// Esborra el registre
		serveiBusRepository.delete(serveiBus);
		// Retorna el registre antic
		return dtoMappingHelper.getMapperFacade().map(
				serveiBus,
				ServeiBusDto.class);
	}

	@Transactional(readOnly = true)
	@Override
	public ServeiBusDto findServeiBusById(Long id) throws ServeiBusNotFoundException {
		log.debug("Obtenint la redirecció del bus (id=" + id + ")");
		ServeiBus serveiBus = serveiBusRepository.findById(id).orElse(null);
		if (serveiBus == null) {
			log.debug("No s'ha trobat la redirecció del bus (id=" + id + ")");
			throw new ServeiBusNotFoundException();
		}
		return dtoMappingHelper.getMapperFacade().map(
				serveiBus,
				ServeiBusDto.class);
	}

	@Transactional(readOnly = true)
	@Override
	public List<ServeiBusDto> findServeisBus(String serveiCodi) throws ServeiNotFoundException {
		log.debug("Obtenint les redireccions del bus pel servicio (codi=" + serveiCodi + ")");
		Servicio servicio = getServicioByCode(serveiCodi);
		if (servicio == null) {
			log.debug("No s'ha trobat el servicio (codi=" + serveiCodi + ")");
			throw new ServeiNotFoundException();
		}
		return dtoMappingHelper.getMapperFacade().mapAsList(
				serveiBusRepository.findByServeiOrderByIdAsc(serveiCodi),
				ServeiBusDto.class);
	}

	@Transactional(rollbackFor = ServeiNotFoundException.class)
	@Override
	public void addServeiJustificantCamp(ServeiJustificantCampDto camp) throws ServeiNotFoundException {
		log.debug("Traducció del camp de dades específiques (codi=" + camp.getServei() + ", campPath=" + camp.getXpath() + ")");
		Servicio servicio = getScspHelper().getServicio(camp.getServei());
		if (servicio == null) {
			log.debug("No s'ha trobat el servicio (codi=" + camp.getServei() + ")");
			throw new ServeiNotFoundException();
		}
		ServeiJustificantCamp serveiTraduccio = serveiJustificantCampRepository.findByServeiAndXpathAndLocaleIdiomaAndLocaleRegio(
				camp.getServei(),
				camp.getXpath(),
				DEFAULT_TRADUCCIO_LOCALE.getLanguage(),
				DEFAULT_TRADUCCIO_LOCALE.getCountry());
		if (serveiTraduccio != null) {
			if (camp.getTraduccio() != null && !camp.getTraduccio().isEmpty()) {
				serveiTraduccio.update(camp.getTraduccio(), camp.isDocument());
			} else {
				serveiJustificantCampRepository.delete(serveiTraduccio);
			}
		} else if (!StringUtils.isBlank(camp.getTraduccio())) {
			serveiTraduccio = ServeiJustificantCamp.getBuilder(
					camp.getServei(),
					camp.getXpath(),
					DEFAULT_TRADUCCIO_LOCALE.getLanguage(),
					DEFAULT_TRADUCCIO_LOCALE.getCountry(),
					camp.getTraduccio(),
					camp.isDocument()).build();
			serveiJustificantCampRepository.save(serveiTraduccio);
		}
	}

	@Transactional(readOnly = true)
	@Override
	public List<ServeiJustificantCampDto> findServeiJustificantCamps(
			String serveiCodi) throws ServeiNotFoundException {
		log.debug("Obtenint els camps de dades específiques traduits pel servei (codi=" + serveiCodi + ")");
		Servicio servicio = getServicioByCode(serveiCodi);
		if (servicio == null) {
			log.debug("No s'ha trobat el servicio (codi=" + serveiCodi + ")");
			throw new ServeiNotFoundException();
		}
		return dtoMappingHelper.getMapperFacade().mapAsList(
				serveiJustificantCampRepository.findByServeiAndLocaleIdiomaAndLocaleRegio(
						serveiCodi,
						DEFAULT_TRADUCCIO_LOCALE.getLanguage(),
						DEFAULT_TRADUCCIO_LOCALE.getCountry()),
				ServeiJustificantCampDto.class);
	}

	@Transactional(readOnly = true)
	@Override
	public List<ServeiXsdDto> xsdFindByServei(String serveiCodi) throws IOException, ServeiNotFoundException {
		log.debug("Obtenint tots els fitxers XSD per a un servei (serveiCodi=" + serveiCodi + ")");
		Servicio servicio = getServicioByCode(serveiCodi);

		List<ServeiXsd> serveiXsds = serveiXsdRepository.findByServei(servicio.getCodCertificado());
		return dtoMappingHelper.getMapperFacade().mapAsList(serveiXsds, ServeiXsdDto.class);

//		return serveiXsdHelper.findAll(servicio.getCodCertificado());
	}

	@Transactional(readOnly = true)
	@Override
	public List<String> getRolsConfigurats() {
		log.debug("Obtenint tots els rols configurats per als diferents serveis");
		List<String> resposta = new ArrayList<String>();
		List<ServeiConfig> serveiConfigs = serveiConfigRepository.findAll();
		for (ServeiConfig serveiConfig: serveiConfigs) {
			if (serveiConfig.getRoleName() != null)
				resposta.add(serveiConfig.getRoleName());
		}
        /*List<ServeiCampDto> camps = dtoMappingHelper.getMapperFacade().mapAsList(
				serveiCampRepository.findAll(),
				ServeiCampDto.class);
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		XMLEncoder encoder = new XMLEncoder(baos);
		encoder.writeObject(camps);
		encoder.close();
		System.out.println(">>> " + baos.toString());*/
		return resposta;
	}

	@Override
	public void setApplicationContext(
			ApplicationContext applicationContext) throws BeansException {
		this.applicationContext = applicationContext;
	}

	@Override
	public void setMessageSource(MessageSource messageSource) {
		this.messageSource = messageSource;
	}

    @Override
    public void onApplicationEvent(ContextRefreshedEvent contextRefreshedEvent) {
        try {
            this.self = applicationContext.getBean(ServeiService.class);
            try {
                log.debug("[TR-DIAG] self injected on ContextRefreshed. Is AOP proxy? {} | JDK? {} | CGLIB? {}",
                        org.springframework.aop.support.AopUtils.isAopProxy(self),
                        org.springframework.aop.support.AopUtils.isJdkDynamicProxy(self),
                        org.springframework.aop.support.AopUtils.isCglibProxy(self));
            } catch (Throwable ignore) { }
        } catch (Throwable t) {
            log.warn("[TR-DIAG] Could not obtain self proxy on ContextRefreshed: {}", t.toString());
        }
    }

	@Override
	public void xsdDelete(String codi, XsdTipusEnumDto tipus) throws IOException {
		log.debug("Esborra un fitxer XSD per a un servei (" +
				"codi=" + codi + ", " +
				"tipus=" + tipus + ")");

		ServeiXsd serveiXsd = serveiXsdRepository.findByServeiAndTipus(codi, tipus);
		if (serveiXsd != null) {
			String filePath = serveiXsd.getPath() + File.separator + serveiXsd.getNomArxiu();
			// Borrar xsd de la taula de XSDs
			serveiXsdRepository.delete(serveiXsd);
			// Eliminar l'XSD del disc
			try {
				new File(filePath).delete();
			} catch (Exception e) {
				log.error("No s'ha eliminat el fitxer físic de disc", e);
			}
			cacheHelper.evictEnumeratsPerServei(codi);
		}

//		Servicio servei = scspHelper.getServicio(codi);
//		serveiXsdHelper.esborrarXsd(servei.getCodCertificado(), tipus);
	}

	@Override
	public FitxerDto xsdDescarregar(String codi, XsdTipusEnumDto tipus) throws IOException {
		log.debug("Descarrega un fitxer XSD per a un servei (" +
				"codi=" + codi + ", " +
				"tipus=" + tipus + ")");
		ServeiXsd serveiXsd = serveiXsdRepository.findByServeiAndTipus(codi, tipus);
		String filePath = serveiXsd.getPath() + File.separator + serveiXsd.getNomArxiu();
		FitxerDto fitxer = new FitxerDto();
		fitxer.setNom(serveiXsd.getNomArxiu());
		fitxer.setContingut(IOUtils.toByteArray(new FileInputStream(filePath)));
		fitxer.setContentType("text/xml");
		return fitxer;

//		Servicio servei = scspHelper.getServicio(codi);
//		return serveiXsdHelper.descarregarXsd(servei, tipus);
	}

	@Override
	public void xsdCreate(String codi, ServeiXsdDto xsd, byte[] contingut) throws IOException {
		log.debug("Afegeix un fitxer XSD per a un servei (" +
				"codi=" + codi + ", " +
				"xsd=" + xsd.getNomArxiu() + ")");

		ServeiXsd serveiXsd = serveiXsdRepository.findByServeiAndTipus(codi, xsd.getTipus());
		String nomArxiu = serveiXsdHelper.getXsdTipusNom(xsd.getTipus());
		String serveiPath = serveiXsdHelper.getPathPerServei(codi);

		if (serveiXsd == null) {
			serveiXsd = ServeiXsd.builder()
					.servei(codi)
					.tipus(xsd.getTipus())
					.nomArxiu(nomArxiu)
					.path(serveiPath)
					.dataModificacio(new Date())
					.build();
		} else {
			File oldFile = new File(serveiXsd.getPath() + File.separator + serveiXsd.getNomArxiu());
			oldFile.delete();
			serveiXsd.updateServeiXsd();
		}

		// Actualitza el fitxer al disc
		String filePath = serveiPath + File.separator + nomArxiu;
		File file = new File(filePath);
		file.getParentFile().mkdirs();
		FileOutputStream outputStream = new FileOutputStream(filePath);
		outputStream.write(contingut);
		outputStream.close();
		serveiXsdRepository.save(serveiXsd);

		cacheHelper.evictEnumeratsPerServei(codi);
//		Servicio servei = scspHelper.getServicio(codi);
//		serveiXsdHelper.modificarXsd(servei, xsd, contingut);
	}

	@Transactional
	@Override
	public void updateVersio(String codi) {
		try {
			ServeiConfig serveiConfig = serveiConfigRepository.findByServei(codi);
			serveiConfig.setVersion(serveiConfig.getVersion() + 1);
			serveiConfigRepository.save(serveiConfig);
		} catch (Exception e) {
			log.error("No s'ha pogut actualitzar la data de modificació del serveiConfig", e);
		}
	}

	@Transactional(readOnly = true)
	@Override
	public List<ServeiDto> findAll() {
		log.debug("Cercant els serveis actius");
		List<ServeiDto> resposta = new ArrayList<ServeiDto>();
		List<Servicio> servicios = getScspHelper().findServicioAll();
		for (Servicio servicio : servicios) {
			resposta.add(toServeiDto(servicio));
		}
		return resposta;
	}

    @Override
	@Transactional(readOnly = true)
    public ServeiReglaDto serveiReglaFindByNom(Long serveiId, String nom) {
        return dtoMappingHelper.getMapperFacade().map(
				serveiReglaRepository.findByNom(serveiId, nom),
				ServeiReglaDto.class);
    }

    @Override
	@Transactional(readOnly = true)
    public ServeiReglaDto serveiReglaFindById(Long reglaId) {
//		Servei servei = serveiRepository.findOne(serveiId);
//		if (servei == null)
//			throw new ServeiNotFoundException();
		return dtoMappingHelper.getMapperFacade().map(
				serveiReglaRepository.findById(reglaId).orElse(null),
				ServeiReglaDto.class);
    }

	@Override
	@Transactional
	public ServeiReglaDto serveiReglaCreate(String serveiCodi, ServeiReglaDto reglaDto) throws ServeiNotFoundException {
		Servei servei = getServeiByCodi(serveiCodi);
		Integer seguentOrdre = serveiReglaRepository.getSeguentOrdre(servei.getId());
		seguentOrdre = seguentOrdre == null ? 0 : seguentOrdre + 1;
		ServeiRegla regla = ServeiRegla.builder()
				.nom(reglaDto.getNom())
				.ordre(seguentOrdre)
				.modificat(reglaDto.getModificat())
				.modificatValor(reglaDto.getModificatValor())
				.afectatValor(reglaDto.getAfectatValor())
				.accio(reglaDto.getAccio())
				.servei(servei)
				.build();
		return dtoMappingHelper.getMapperFacade().map(serveiReglaRepository.save(regla), ServeiReglaDto.class);
	}

	@Override
	@Transactional
	public ServeiReglaDto serveiReglaUpdate(String serveiCodi, ServeiReglaDto reglaDto) throws ServeiNotFoundException {
		Servei servei = getServeiByCodi(serveiCodi);
		ServeiRegla regla = serveiReglaRepository.findById(reglaDto.getId()).orElse(null);
		if (regla == null)
			throw new NotFoundException(reglaDto.getId(), ServeiRegla.class);

		regla.setNom(reglaDto.getNom());
		regla.setModificat(reglaDto.getModificat());
		regla.setModificatValor(reglaDto.getModificatValor());
		regla.setAfectatValor(reglaDto.getAfectatValor());
		regla.setAccio(reglaDto.getAccio());
		return dtoMappingHelper.getMapperFacade().map(serveiReglaRepository.save(regla), ServeiReglaDto.class);
	}

	@Override
	@Transactional
	public void serveiReglaDelete(String serveiCodi, Long reglaId) throws ServeiNotFoundException {
		Servei servei = getServeiByCodi(serveiCodi);
		ServeiRegla regla = serveiReglaRepository.findById(reglaId).orElse(null);
		if (regla == null)
			throw new NotFoundException(reglaId, ServeiRegla.class);
		serveiReglaRepository.delete(regla);
	}

	@Override
	@Transactional
	public boolean serveiReglaMoure(Long reglaId, int posicio) {
		log.debug("Moguent la regla (reglaId=" + reglaId + ", posicio=" + posicio + ")");
		boolean ret = false;
		ServeiRegla regla = serveiReglaRepository.findById(reglaId).orElse(null);
		if (regla == null)
			throw new NotFoundException(reglaId, ServeiRegla.class);

		List<ServeiRegla> regles = serveiReglaRepository.findByServeiOrderByOrdreAsc(regla.getServei());
		if(posicio != regles.indexOf(regla)) {
			regles.remove(regla);
			regles.add(posicio, regla);
			int i = 0;
			for (ServeiRegla r : regles) {
				r.setOrdre(i++);
				serveiReglaRepository.save(r);
			}
		}
		return ret;
	}

	@Override
	@Transactional
	public List<ServeiReglaDto> serveiReglesFindAll(String serveiCodi) throws ServeiNotFoundException {
		Servei servei = getServeiByCodi(serveiCodi);
		List<ServeiRegla> regles = serveiReglaRepository.findByServeiOrderByOrdreAsc(servei);
		return dtoMappingHelper.getMapperFacade().mapAsList(regles, ServeiReglaDto.class);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Long> findCampIdsByReglesServei(String serveiCodi) throws ServeiNotFoundException {
		Servei servei = getServeiByCodi(serveiCodi);
		return serveiReglaRepository.findCampsRegles(serveiCodi);
	}

	@Override
	@Transactional(readOnly = true)
	public List<Long> findGrupIdsByReglesServei(String serveiCodi) throws ServeiNotFoundException {
//		Servei servei = getServeiByCodi(serveiCodi);
		return serveiReglaRepository.findGrupsRegles(serveiCodi);
	}

	@Override
	@Transactional(readOnly = true)
	public List<CampFormProperties> getCampsByserveiRegla(String serveiCodi, String[] campsModificats) throws ServeiNotFoundException {
		Servei servei = getServeiByCodi(serveiCodi);
		Set<String> modificats = new HashSet<>();
		if (campsModificats != null) {
			modificats.addAll(Arrays.asList(campsModificats));
		}
		return reglaHelper.getCampFormProperties(servei, modificats);
	}

	@Override
	@Transactional(readOnly = true)
	public List<CampFormProperties> getGrupsByserveiRegla(String serveiCodi, String[] grupsModificats) throws ServeiNotFoundException {
		Servei servei = getServeiByCodi(serveiCodi);
		Set<String> modificats = new HashSet<>();
		if (grupsModificats != null) {
			modificats.addAll(Arrays.asList(grupsModificats));
		}
		return reglaHelper.getGrupFormProperties(servei, modificats);
	}	
	
	@Override
	public List<ServeiDto> getServeis(String text) {		
		List<Servei> serveiList = serveiRepository.findByCodiAndDescripcioLikeText(text);		
		List<ServeiDto> serveiDtoList = new ArrayList<ServeiDto>();
		for (Servei servei: serveiList) {
			ServeiDto serveiDto = new ServeiDto();
			serveiDto.setId(servei.getId());
			serveiDto.setCodi(servei.getCodi());
			serveiDto.setDescripcio(servei.getDescripcio());
			serveiDtoList.add(serveiDto);
		}		
		return serveiDtoList;		
	}
	
	@Override
	@Transactional
	public ServeiDto getServeiDtoByCodi(String serveiCodi) throws ServeiNotFoundException {
		Servicio servicio = getServicioByCode(serveiCodi);
		ServeiDto serveiDto = toServeiDto(servicio);
		return serveiDto;		
	}
	
	private Servei getServeiByCodi(String serveiCodi) throws ServeiNotFoundException {
		List<Servei> serveis = serveiRepository.findByCode(serveiCodi);
		if (serveis.size() == 0) {
			log.debug("No s'ha trobat el servicio (codi=" + serveiCodi + ")");
			throw new ServeiNotFoundException();
		}
		return serveis.get(0);
	}

	private Servicio toServicioScsp(ServeiDto dto) {
		Servicio servicio = getScspHelper().getServicio(dto.getCodi());
		if (servicio == null) {
			servicio = new Servicio();
		}
		servicio.setCodCertificado(dto.getCodi());
		servicio.setDescripcion(dto.getDescripcio());
		if (dto.getScspEmisor() != null && dto.getScspEmisor().getCif() != null) {
			EmisorDto emisor = dto.getScspEmisor();
			for (EmisorCertificado emisorCertificado: getScspHelper().findEmisorCertificadoAll()) {
				if (emisor.getCif().equals(emisorCertificado.getCif())) {
					servicio.setEmisor(emisorCertificado);
					break;
				}
			}
		}
		servicio.setFechaAlta(dto.getScspFechaAlta());
		servicio.setFechaBaja(dto.getScspFechaBaja());
		servicio.setCaducidad(dto.getScspCaducidad());
		servicio.setUrlSincrona(dto.getScspUrlSincrona());
		servicio.setUrlAsincrona(dto.getScspUrlAsincrona());
		servicio.setActionSincrona(dto.getScspActionSincrona());
		servicio.setActionAsincrona(dto.getScspActionAsincrona());
		servicio.setActionSolicitud(dto.getScspActionSolicitud());
		servicio.setVersionEsquema(dto.getScspVersionEsquema());
		servicio.setTipoSeguridad(dto.getScspTipoSeguridad());
		if (dto.getScspClaveFirma() == null || dto.getScspClaveFirma().getAlies() == null || dto.getScspClaveFirma().getAlies().isEmpty()) {
			servicio.setClaveFirma(null);
		} else {
			ClauPrivadaDto clauPrivada = dto.getScspClaveFirma();
			for (ClavePrivada clavePrivada: getScspHelper().findClavePrivadaAll()) {
				if (clauPrivada.getAlies().equals(clavePrivada.getAlias())) {
					servicio.setClaveFirma(clavePrivada);
					break;
				}
			}
		}
		if (dto.getScspClaveCifrado() == null || dto.getScspClaveCifrado().getAlies() == null || dto.getScspClaveCifrado().getAlies().isEmpty()) {
			servicio.setClaveCifrado(null);
		} else {
			ClauPublicaDto clauPublica = dto.getScspClaveCifrado();
			for (ClavePublica clavePublica: getScspHelper().findClavePublicaAll()) {
				if (clauPublica.getAlies().equals(clavePublica.getAlias())) {
					servicio.setClaveCifrado(clavePublica);
					break;
				}
			}
		}
		servicio.setXpathCifradoSincrono(dto.getScspXpathCifradoSincrono());
		servicio.setXpathCifradoAsincrono(dto.getScspXpathCifradoAsincrono());
		servicio.setAlgoritmoEncriptacion(dto.getScspAlgoritmoCifrado());
		servicio.setValidacionFirma(dto.getScspValidacionFirma());
		servicio.setPrefijoPeticion(dto.getScspPrefijoPeticion());
		servicio.setEsquemas(dto.getScspEsquemas());
		servicio.setNumeroMaximoReenvios(dto.getScspNumeroMaximoReenvios());
		servicio.setMaxSolicitudesPeticion(dto.getScspMaxSolicitudesPeticion());
		servicio.setPrefijoIdTransmision(dto.getScspPrefijoIdTransmision());
		servicio.setXpathCodigoError(dto.getScspXpathCodigoError());
		servicio.setXpathLiteralError(dto.getScspXpathLiteralError());
		servicio.setTimeout(dto.getScspTimeout());
		return servicio;
	}

	private ServeiDto toServeiDto(Servicio servicio) {
		ServeiDto dto = new ServeiDto();
		dto.setCodi(servicio.getCodCertificado());
		dto.setId(servicio.getId());
		dto.setDescripcio(servicio.getDescripcion());
		if (servicio.getEmisor() != null) {
			EmisorDto emisor = new EmisorDto();
			EmisorCertificado emisorCertificado = servicio.getEmisor();
			emisor.setCif(emisorCertificado.getCif());
			emisor.setNom(
					getScspHelper().getEmisorNombre(emisorCertificado.getCif()));
			dto.setScspEmisor(emisor);
		}
		dto.setScspFechaAlta(servicio.getFechaAlta());
		dto.setScspFechaBaja(servicio.getFechaBaja());
		dto.setScspCaducidad(servicio.getCaducidad());
		dto.setScspUrlSincrona(servicio.getUrlSincrona());
		dto.setScspUrlAsincrona(servicio.getUrlAsincrona());
		dto.setScspActionSincrona(servicio.getActionSincrona());
		dto.setScspActionAsincrona(servicio.getActionAsincrona());
		dto.setScspActionSolicitud(servicio.getActionSolicitud());
		dto.setScspVersionEsquema(servicio.getVersionEsquema());
		dto.setScspTipoSeguridad(servicio.getTipoSeguridad());
		if (servicio.getClaveFirma() != null) {
			ClauPrivadaDto clauPrivada = new ClauPrivadaDto();
			ClavePrivada clavePrivada = servicio.getClaveFirma();
			clauPrivada.setAlies(clavePrivada.getAlias());
			clauPrivada.setNom(
					getScspHelper().getClavePrivadaNombre(clavePrivada.getAlias()));
			clauPrivada.setNumSerie(
					getScspHelper().getClavePrivadaNumeroSerie(clavePrivada.getAlias()));
			dto.setScspClaveFirma(clauPrivada);
		}
		if (servicio.getClaveCifrado() != null) {
			ClauPublicaDto clauPublica = new ClauPublicaDto();
			ClavePublica clavePublica = servicio.getClaveCifrado();
			clauPublica.setAlies(clavePublica.getAlias());
			clauPublica.setNom(
					getScspHelper().getClavePublicaNombre(clavePublica.getAlias()));
			clauPublica.setNumSerie(
					getScspHelper().getClavePublicaNumeroSerie(clavePublica.getAlias()));
			dto.setScspClaveCifrado(clauPublica);
		}
		dto.setScspXpathCifradoSincrono(servicio.getXpathCifradoSincrono());
		dto.setScspXpathCifradoAsincrono(servicio.getXpathCifradoAsincrono());
		dto.setScspAlgoritmoCifrado(servicio.getAlgoritmoEncriptacion());
		dto.setScspValidacionFirma(servicio.getValidacionFirma());
		dto.setScspPrefijoPeticion(servicio.getPrefijoPeticion());
		dto.setScspEsquemas(servicio.getEsquemas());
		dto.setScspNumeroMaximoReenvios(servicio.getNumeroMaximoReenvios());
		dto.setScspMaxSolicitudesPeticion(servicio.getMaxSolicitudesPeticion());
		dto.setScspPrefijoIdTransmision(servicio.getPrefijoIdTransmision());
		dto.setScspXpathCodigoError(servicio.getXpathCodigoError());
		dto.setScspXpathCodigoError(servicio.getXpathLiteralError());
		dto.setScspTimeout(servicio.getTimeout());
		ServeiConfig serveiConfig = serveiConfigRepository.findByServei(servicio.getCodCertificado());
		if (serveiConfig != null) {
			dto.setPinbalCustodiaCodi(serveiConfig.getCustodiaCodi());
			dto.setPinbalRoleName(serveiConfig.getRoleName());
			dto.setPinbalCondicioBusClass(serveiConfig.getCondicioBusClass());
			if (serveiConfig.getEntitatTipus() != null)
				dto.setPinbalEntitatTipus(
						EntitatTipusDto.valueOf(
								serveiConfig.getEntitatTipus().toString()));
			if (serveiConfig.getJustificantTipus() != null)
				dto.setPinbalJustificantTipus(
						JustificantTipusDto.valueOf(
								serveiConfig.getJustificantTipus().toString()));
			dto.setPinbalJustificantXpath(serveiConfig.getJustificantXpath());
			dto.setPinbalPermesDocumentTipusDni(serveiConfig.isPermesDocumentTipusDni());
			dto.setPinbalPermesDocumentTipusNif(serveiConfig.isPermesDocumentTipusNif());
			dto.setPinbalPermesDocumentTipusCif(serveiConfig.isPermesDocumentTipusCif());
			dto.setPinbalPermesDocumentTipusNie(serveiConfig.isPermesDocumentTipusNie());
			dto.setPinbalPermesDocumentTipusPas(serveiConfig.isPermesDocumentTipusPas());
			dto.setPinbalActiuCampNom(serveiConfig.isActiuCampNom());
			dto.setPinbalActiuCampLlinatge1(serveiConfig.isActiuCampLlinatge1());
			dto.setPinbalActiuCampLlinatge2(serveiConfig.isActiuCampLlinatge2());
			dto.setPinbalActiuCampNomComplet(serveiConfig.isActiuCampNomComplet());
			dto.setPinbalActiuCampDocument(serveiConfig.isActiuCampDocument());
			dto.setPinbalUnitatDir3(serveiConfig.getPinbalUnitatDir3());
			dto.setPinbalDocumentObligatori(serveiConfig.isDocumentObligatori());
			dto.setPinbalComprovarDocument(serveiConfig.isComprovarDocument());
			dto.setActivaGestioXsd(serveiConfig.isActivaGestioXsd());
			dto.setMaxPeticionsMinut(serveiConfig.getMaxPeticionsMinut());
			dto.setAjuda(serveiConfig.getAjuda());
			dto.setFitxerAjudaNom(serveiConfig.getFitxerAjudaNom());
			dto.setFitxerAjudaMimeType(serveiConfig.getFitxerAjudaMimeType());
			dto.setFitxerAjudaContingut(serveiConfig.getFitxerAjudaContingut());
			dto.setPinbalUnitatDir3FromEntitat(serveiConfig.isPinbalUnitatDir3FromEntitat());
			dto.setPinbalIniDadesExpecifiques(serveiConfig.isIniDadesEspecifiques());
			dto.setPinbalAddDadesEspecifiques(serveiConfig.isAddDadesEspecifiques());
			dto.setUseAutoClasse(serveiConfig.isUseAutoClasse());
			dto.setEnviarSolicitant(serveiConfig.isEnviarSolicitant());
            dto.setUseCertificatEntitat(serveiConfig.isUseCertificatEntitat());
			dto.setFormatNamespacesScsp4(serveiConfig.isFormatNamespacesScsp4());

			dto.setDataDarreraActualitzacio(serveiConfig.getLastModifiedDate().isPresent()
					? toDate(serveiConfig.getLastModifiedDate().get())
					: null);
		}
		dto.setNumeroProcedimentsAssociats(procedimentRepository.countByServei(servicio.getCodCertificado()));
		return dto;
	}

	private Date toDate(LocalDateTime localDateTime) {
		if (localDateTime == null)
			return null;

		return Date.from(localDateTime.atZone(ZoneId.of("Europe/Madrid")).toInstant());
	}

	private void copiarArbreDadesEspecifiques(
			Node<DadesEspecifiquesNode> source,
			NodeDto<DadaEspecificaDto> target,
			List<String> path) {
		if (source.getData() != null) {
			DadaEspecificaDto dada = new DadaEspecificaDto();
			dada.setPath(path.toArray(new String[path.size()]));
			dada.setNom(source.getData().getNom());
			if (source.getData().getEnumValues().size() > 0)
				dada.setEnumeracioValors(
						source.getData().getEnumValues().toArray(
								new String[source.getData().getEnumValues().size()]));
			dada.setComplexa(source.getData().isComplex());
			dada.setTipusDadaComplexa(TipusDadaComplexaEnum.getTipus(source.getData().getGroupType()));
            dada.setTipus(source.getData().getTipus());
			target.setDades(dada);
		}
		if (source.getNumberOfChildren() > 0) {
			for (Node<DadesEspecifiquesNode> child: source.getChildren()) {
				NodeDto<DadaEspecificaDto> fill = new NodeDto<DadaEspecificaDto>();
				path.add(source.getData().getNom());
				copiarArbreDadesEspecifiques(child, fill, path);
				path.remove(path.size() - 1);
				target.addFill(fill);
			}
		}
	}

	private DadesEspecifiquesNode trobarNodeAmbPath(
			Node<DadesEspecifiquesNode> source,
			String pathToFind,
			List<String> currentPath) {
		if (source.getData() != null) {
			DadaEspecificaDto dada = new DadaEspecificaDto();
			dada.setPath(currentPath.toArray(new String[currentPath.size()]));
			dada.setNom(source.getData().getNom());
			if (dada.getPathAmbSeparadorDefault().equals(pathToFind))
				return source.getData();
		}
		if (source.getNumberOfChildren() > 0) {
			for (Node<DadesEspecifiquesNode> child: source.getChildren()) {
				currentPath.add(source.getData().getNom());
				DadesEspecifiquesNode trobat = trobarNodeAmbPath(child, pathToFind, currentPath);
				if (trobat != null)
					return trobat;
				currentPath.remove(currentPath.size() - 1);
			}
		}
		return null;
	}

	private boolean esServeiCampEnum(String serveiCodi, String path) {
		if (path != null) {
			try {
				ArbreDto<DadaEspecificaDto> arbreDadesEspecifiques = generarArbreDadesEspecifiques(serveiCodi);
				List<NodeDto<DadaEspecificaDto>> llistatDadesEspecifiques = arbreDadesEspecifiques.toList();
				for (NodeDto<DadaEspecificaDto> node: llistatDadesEspecifiques) {
					DadaEspecificaDto dadaEspecifica = node.getDades();
					if (path.equals(dadaEspecifica.getPathAmbSeparadorDefault())) {
						return dadaEspecifica.isEnumeracio();
					}
				}
			} catch (Exception ex) {
				log.warn("Error al obtenir l'arbre de dades específiques per al servei (codi=" + serveiCodi + ")");
			}
		}
		return false;
	}

	private ServeiCampTipus toServeiTipus(ServeiCampDtoTipus dtoTipus) {
		if (ServeiCampDtoTipus.TEXT.equals(dtoTipus)) {
			return ServeiCampTipus.TEXT;
		} else if (ServeiCampDtoTipus.NUMERIC.equals(dtoTipus)) {
			return ServeiCampTipus.NUMERIC;
		} else if (ServeiCampDtoTipus.DATA.equals(dtoTipus)) {
			return ServeiCampTipus.DATA;
		} else if (ServeiCampDtoTipus.ENUM.equals(dtoTipus)) {
			return ServeiCampTipus.ENUM;
		} else if (ServeiCampDtoTipus.PROVINCIA.equals(dtoTipus)) {
			return ServeiCampTipus.PROVINCIA;
		} else if (ServeiCampDtoTipus.MUNICIPI_3.equals(dtoTipus)) {
			return ServeiCampTipus.MUNICIPI_3;
		} else if (ServeiCampDtoTipus.MUNICIPI_5.equals(dtoTipus)) {
			return ServeiCampTipus.MUNICIPI_5;
		} else if (ServeiCampDtoTipus.ETIQUETA.equals(dtoTipus)) {
			return ServeiCampTipus.ETIQUETA;
		} else if (ServeiCampDtoTipus.BOOLEA.equals(dtoTipus)) {
			return ServeiCampTipus.BOOLEA;
		} else if (ServeiCampDtoTipus.DOC_IDENT.equals(dtoTipus)) {
			return ServeiCampTipus.DOC_IDENT;
		}
		return ServeiCampTipus.valueOf(dtoTipus.name());
	}

	private EntitatTipus toEntitatTipus(EntitatTipusDto dtoTipus) {
		if (EntitatTipusDto.GOVERN.equals(dtoTipus)) {
			return EntitatTipus.GOVERN;
		} else if (EntitatTipusDto.CONSELL.equals(dtoTipus)) {
			return EntitatTipus.CONSELL;
		} else if (EntitatTipusDto.AJUNTAMENT.equals(dtoTipus)) {
			return EntitatTipus.AJUNTAMENT;
		}
		return null;
	}

	private JustificantTipus toJustificantTipus(JustificantTipusDto dtoTipus) {
		if (JustificantTipusDto.GENERAT.equals(dtoTipus)) {
			return JustificantTipus.GENERAT;
		} else if (JustificantTipusDto.ADJUNT_PDF_BASE64.equals(dtoTipus)) {
			return JustificantTipus.ADJUNT_PDF_BASE64;
		}
		return null;
	}

	private ScspHelper getScspHelper() {
		if (scspHelper == null) {
			scspHelper = new ScspHelper(
					applicationContext,
					messageSource);
		}
		return scspHelper;
	}

	/**
	 * Obté una instància Servicio a partir del codi.
	 *
	 * Es fa amb dues consultes per integrar correctament la llibreria scsp
	 *
	 * @param serveiCodi
	 * @return
	 * @throws ServeiNotFoundException
	 */
	private Servicio getServicioByCode(String serveiCodi) throws ServeiNotFoundException {
		List<Servei> serveis = serveiRepository.findByCode(serveiCodi);
		if (serveis.size() == 0) {
			log.debug("No s'ha trobat el servicio (codi=" + serveiCodi + ")");
			throw new ServeiNotFoundException();
		}

		Servicio servicio =  getScspHelper().getServicioById(serveis.get(0).getId());
		if (servicio == null) {
			log.debug("No s'ha trobat el servicio SCSP (codi=" + serveiCodi + ")");
			throw new ServeiNotFoundException();
		}
		return servicio;
	}

	private boolean isGestioXsdActiva(String serveiCodi) {
		ServeiConfig serveiConfig = serveiConfigRepository.findByServei(serveiCodi);
		return serveiConfig != null && serveiConfig.isActivaGestioXsd();
	}

}
