/**
 *
 */
package es.caib.pinbal.logic.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.lowagie.text.Document;
import com.lowagie.text.pdf.PdfCopy;
import com.lowagie.text.pdf.PdfReader;
import es.caib.pinbal.client.dadesobertes.DadesObertesResposta;
import es.caib.pinbal.client.dadesobertes.DadesObertesRespostaConsulta;
import es.caib.pinbal.logic.helper.ArbreRespostaDocumentHelper;
import es.caib.pinbal.logic.helper.ArxiuHelper;
import es.caib.pinbal.logic.helper.ConfigHelper;
import es.caib.pinbal.logic.helper.ConsultaHelper;
import es.caib.pinbal.logic.helper.DtoMappingHelper;
import es.caib.pinbal.logic.helper.EmailReportEstatHelper;
import es.caib.pinbal.logic.helper.ExcelHelper;
import es.caib.pinbal.logic.helper.IntegracioHelper;
import es.caib.pinbal.logic.helper.LoggerHelper;
import es.caib.pinbal.logic.helper.PermisosHelper;
import es.caib.pinbal.logic.helper.PeticioScspEstadistiquesHelper;
import es.caib.pinbal.logic.helper.PeticioScspHelper;
import es.caib.pinbal.logic.helper.PluginHelper;
import es.caib.pinbal.logic.helper.ServeiHelper;
import es.caib.pinbal.logic.helper.SubsistemaMetricHelper;
import es.caib.pinbal.logic.helper.UsuariHelper;
import es.caib.pinbal.logic.helper.UtilsHelper;
import es.caib.pinbal.logic.helper.mock.JustificantHelperFactory;
import es.caib.pinbal.logic.intf.dto.ArbreRespostaDto;
import es.caib.pinbal.logic.intf.dto.CarregaDto;
import es.caib.pinbal.logic.intf.dto.ConsultaDto;
import es.caib.pinbal.logic.intf.dto.ConsultaDto.Consentiment;
import es.caib.pinbal.logic.intf.dto.ConsultaFiltreDto;
import es.caib.pinbal.logic.intf.dto.ConsultaOpenDataDto;
import es.caib.pinbal.logic.intf.dto.EmisorDto;
import es.caib.pinbal.logic.intf.dto.EntitatDto;
import es.caib.pinbal.logic.intf.dto.EstadisticaDto;
import es.caib.pinbal.logic.intf.dto.EstadistiquesFiltreDto;
import es.caib.pinbal.logic.intf.dto.EstadistiquesFiltreDto.EstadistiquesAgrupacioDto;
import es.caib.pinbal.logic.intf.dto.EstatTipus;
import es.caib.pinbal.logic.intf.dto.FitxerDto;
import es.caib.pinbal.logic.intf.dto.InformeGeneralEstatDto;
import es.caib.pinbal.logic.intf.dto.InformeProcedimentServeiDto;
import es.caib.pinbal.logic.intf.dto.InformeRepresentantFiltreDto;
import es.caib.pinbal.logic.intf.dto.IntegracioAccioTipusEnumDto;
import es.caib.pinbal.logic.intf.dto.JustificantDto;
import es.caib.pinbal.logic.intf.dto.JustificantEstat;
import es.caib.pinbal.logic.intf.dto.RecobrimentSolicitudDto;
import es.caib.pinbal.logic.intf.dto.RespostaAtributsDto;
import es.caib.pinbal.logic.intf.dto.arxiu.ArxiuDetallDto;
import es.caib.pinbal.logic.intf.service.ConsultaService;
import es.caib.pinbal.logic.intf.service.exception.AccesExternException;
import es.caib.pinbal.logic.intf.service.exception.ConsultaNotFoundException;
import es.caib.pinbal.logic.intf.service.exception.ConsultaScspComunicacioException;
import es.caib.pinbal.logic.intf.service.exception.ConsultaScspEstatException;
import es.caib.pinbal.logic.intf.service.exception.ConsultaScspException;
import es.caib.pinbal.logic.intf.service.exception.ConsultaScspGeneracioException;
import es.caib.pinbal.logic.intf.service.exception.ConsultaScspRespostaException;
import es.caib.pinbal.logic.intf.service.exception.EntitatNotFoundException;
import es.caib.pinbal.logic.intf.service.exception.JustificantGeneracioException;
import es.caib.pinbal.logic.intf.service.exception.ProcedimentNotFoundException;
import es.caib.pinbal.logic.intf.service.exception.ProcedimentServeiNotFoundException;
import es.caib.pinbal.logic.intf.service.exception.ScspException;
import es.caib.pinbal.logic.intf.service.exception.ServeiNotAllowedException;
import es.caib.pinbal.logic.intf.service.exception.ValidacioDadesPeticioException;
import es.caib.pinbal.persist.entity.Consulta;
import es.caib.pinbal.persist.entity.Entitat;
import es.caib.pinbal.persist.entity.EntitatUsuari;
import es.caib.pinbal.persist.entity.Procediment;
import es.caib.pinbal.persist.entity.ProcedimentServei;
import es.caib.pinbal.persist.entity.ScspToken;
import es.caib.pinbal.persist.entity.ScspTokenId;
import es.caib.pinbal.persist.entity.Servei;
import es.caib.pinbal.persist.entity.Usuari;
import es.caib.pinbal.persist.entity.explotacio.EstadisticaKey;
import es.caib.pinbal.persist.entity.explotacio.ExplotConsultaDimensio;
import es.caib.pinbal.persist.entity.explotacio.ExplotConsultaDimensioEntity;
import es.caib.pinbal.persist.entity.explotacio.ExplotConsultaFets;
import es.caib.pinbal.persist.entity.explotacio.ExplotConsultaFetsEntity;
import es.caib.pinbal.persist.entity.explotacio.ExplotTempsEntity;
import es.caib.pinbal.persist.entity.llistat.LlistatConsulta;
import es.caib.pinbal.persist.repository.ConsultaRepository;
import es.caib.pinbal.persist.repository.EntitatRepository;
import es.caib.pinbal.persist.repository.EntitatUsuariRepository;
import es.caib.pinbal.persist.repository.ProcedimentRepository;
import es.caib.pinbal.persist.repository.ProcedimentServeiRepository;
import es.caib.pinbal.persist.repository.ServeiJustificantCampRepository;
import es.caib.pinbal.persist.repository.ServeiRepository;
import es.caib.pinbal.persist.repository.SuperConsultaRepository;
import es.caib.pinbal.persist.repository.TokenRepository;
import es.caib.pinbal.persist.repository.UsuariRepository;
import es.caib.pinbal.persist.repository.dadesobertes.DadesObertesConsultaRepository;
import es.caib.pinbal.persist.repository.explotacio.ExplotConsultaDimensioRepository;
import es.caib.pinbal.persist.repository.explotacio.ExplotConsultaFetsRepository;
import es.caib.pinbal.persist.repository.explotacio.ExplotTempsRepository;
import es.caib.pinbal.persist.repository.llistat.LlistatConsultaRepository;
import es.caib.pinbal.plugin.SistemaExternException;
import es.caib.pinbal.plugin.usuari.DadesUsuari;
import es.caib.pinbal.scsp.JustificantArbreHelper.ElementArbre;
import es.caib.pinbal.scsp.PropertiesHelper;
import es.caib.pinbal.scsp.Resposta;
import es.caib.pinbal.scsp.ResultatEnviamentPeticio;
import es.caib.pinbal.scsp.ScspHelper;
import es.caib.pinbal.scsp.Solicitud;
import es.caib.pluginsib.arxiu.api.Expedient;
import es.caib.pluginsib.arxiu.api.ExpedientEstat;
import es.scsp.bean.common.confirmacion.ConfirmacionPeticion;
import es.scsp.common.domain.core.EmisorCertificado;
import es.scsp.common.domain.core.Servicio;
import es.scsp.common.task.PollingTask;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.exception.JDBCConnectionException;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.ApplicationListener;
import org.springframework.context.MessageSource;
import org.springframework.context.MessageSourceAware;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.jdbc.CannotGetJdbcConnectionException;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.acls.domain.PrincipalSid;
import org.springframework.security.acls.model.AccessControlEntry;
import org.springframework.security.acls.model.MutableAclService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionCallbackWithoutResult;
import org.springframework.transaction.support.TransactionTemplate;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.ws.soap.SOAPFaultException;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.sql.SQLRecoverableException;
import java.sql.SQLTransientConnectionException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static es.caib.pinbal.logic.intf.dto.ConsultaDto.DocumentTipus;
import static org.apache.commons.lang.StringUtils.isBlank;

/**
 * Implementació dels mètodes per a gestionar les consultes al SCSP.
 *
 * @author Limit Tecnologies <limit@limit.es>
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class ConsultaServiceImpl implements ConsultaService, ApplicationContextAware, MessageSourceAware, ApplicationListener<ContextRefreshedEvent> {

	private static final String ROLE_ADMIN = "PBL_ADMIN";
	private static final String ROLE_REPRES = "PBL_REPRES";
	private static final int REVISIO_ESTAT_PETICIO_MAX_INTENTS = 2;
	private static final long REVISIO_ESTAT_PETICIO_RETRY_DELAY_MS = 100L;

	private final ConsultaRepository consultaRepository;
    private final DadesObertesConsultaRepository dadesObertesConsultaRepository;
	private final EntitatRepository entitatRepository;
	private final EntitatUsuariRepository entitatUsuariRepository;
    private final ExplotConsultaDimensioRepository explotConsultaDimensioRepository;
    private final ExplotConsultaFetsRepository explotConsultaFetsRepository;
	private final ExplotTempsRepository explotTempsRepository;
    private final LlistatConsultaRepository llistatConsultaRepository;
	private final ProcedimentRepository procedimentRepository;
	private final ProcedimentServeiRepository procedimentServeiRepository;
    private final ServeiJustificantCampRepository serveiJustificantCampRepository;
    private final ServeiRepository serveiRepository;
    private final SuperConsultaRepository superConsultaRepository;
	private final TokenRepository tokenRepository;
	private final UsuariRepository usuariRepository;

	private final ConfigHelper configHelper;
	private final ConsultaHelper consultaHelper;
	private final DtoMappingHelper dtoMappingHelper;
	private final EmailReportEstatHelper emailReportEstatHelper;
	private final ExcelHelper excelHelper;
	private final IntegracioHelper integracioHelper;
	private final JustificantHelperFactory justificantHelperFactory;
	private final PeticioScspEstadistiquesHelper peticioScspEstadistiquesHelper;
	private final PeticioScspHelper peticioScspHelper;
	private final PluginHelper pluginHelper;
	private final ServeiHelper serveiHelper;
	private final UsuariHelper usuariHelper;

	private final MutableAclService aclService;
	private final PlatformTransactionManager transactionManager;
	private final LoggerHelper loggerHelper;


	private ConsultaService self;
    private ApplicationContext applicationContext;
	private MessageSource messageSource;
	private ScspHelper scspHelper;

	private Map<Long, Object> justificantLocks = new HashMap<Long, Object>();


	@Override
    public ConsultaDto peticioSincrona(ConsultaDto consulta) throws ProcedimentServeiNotFoundException, ServeiNotAllowedException, ConsultaScspException, ConsultaNotFoundException {
        String servei = consulta.getServeiCodi();
        try {
            long startTime = System.currentTimeMillis();
            ConsultaDto resposta = null;
            if (isOptimitzarTransaccionsNovaConsulta()) {
                ConsultaDto consultaInit = self.novaConsultaInit(consulta);
                self.novaConsultaEnviament(consultaInit.getId(), consulta);
                resposta = self.novaConsultaEstat(consultaInit.getId());
            } else {
                resposta = self.novaConsulta(consulta);
            }
            if (resposta.isEstatError()) {
                SubsistemaMetricHelper.addErrorOperation("CWS", servei);
            } else {
                SubsistemaMetricHelper.addSuccessOperation("CWS", servei, System.currentTimeMillis() - startTime);
            }
            return resposta;
        } catch (Exception e) {
            SubsistemaMetricHelper.addErrorOperation("CWS", servei);
            throw e;
        }
    }

    @Override
    public ConsultaDto peticioAsincrona(ConsultaDto consulta) throws ProcedimentServeiNotFoundException, ServeiNotAllowedException, ConsultaScspException, ValidacioDadesPeticioException {
        String servei = consulta.getServeiCodi();
        try {
            long startTime = System.currentTimeMillis();
            ConsultaDto resposta = self.novaConsultaMultiple(consulta);
            if (resposta.isEstatError()) {
                SubsistemaMetricHelper.addErrorOperation("CWA", servei);
            } else {
                SubsistemaMetricHelper.addSuccessOperation("CWA", servei, System.currentTimeMillis() - startTime);
            }
            return resposta;
        } catch (Exception e) {
            SubsistemaMetricHelper.addErrorOperation("CWA", servei);
            throw e;
        }
    }

    @Transactional(rollbackFor = {ProcedimentServeiNotFoundException.class, ServeiNotAllowedException.class, ConsultaScspException.class})
	@Override
	public ConsultaDto novaConsulta(
			ConsultaDto consulta) throws ProcedimentServeiNotFoundException, ServeiNotAllowedException, ConsultaScspException {
		LoggerHelper.getInstance().info("Executant consulta del servei (codi=" + consulta.getServeiCodi() + "): " + consulta, log, LoggerHelper.LoggingTipus.CONSULTA.name(), consulta.getServeiCodi());
		String accioDescripcio = "Consulta del servei " + consulta.getServeiCodi();
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("codi", consulta.getServeiCodi());
		long t0 = System.currentTimeMillis();
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		copiarPropertiesToDb();
		ProcedimentServei procedimentServei = procedimentServeiRepository.findByProcedimentIdAndServei(
				consulta.getProcedimentId(),
				consulta.getServeiCodi());
		if (procedimentServei == null || !procedimentServei.isActiu()) {
			log.error("No s'ha trobat el servei (codi=" + consulta.getServeiCodi() + ") del procediment (id=" + consulta.getProcedimentId() + ")");
			throw new ProcedimentServeiNotFoundException();
		}
		Procediment procediment = procedimentServei.getProcediment();
		Servei serveiScsp = procedimentServei.getServeiScsp();

		accioParams.put("procediment", procediment != null ? procediment.getCodi() + " - " + procediment.getNom() : "");
		accioParams.put("servei", serveiScsp != null ? serveiScsp.getCodi() + " - " + serveiScsp.getDescripcio() : "");
		if (procediment.getCodiSiaOrigen() != null) {
			accioParams.put("codiSiaOrigen", procediment.getCodiSiaOrigen());
		}
		Entitat entitat = procediment.getEntitat();
		if (!serveiHelper.isServeiPermesPerUsuari(
				entitat,
				procediment,
				consulta.getServeiCodi())) {
			log.error("L'usuari no te accés al servei (codi=" + auth.getName() + ")");
			throw new ServeiNotAllowedException();
		}
		Consulta conslt = null;
		String idPeticion = null;
		try {
			idPeticion = getScspHelper().generarIdPeticion(consulta.getServeiCodi());
			LoggerHelper.getInstance().info("Generada idPeticio (" + idPeticion + ") per consulta del servei (codi=" + consulta.getServeiCodi() + ")", log, LoggerHelper.LoggingTipus.CONSULTA.name(), consulta.getServeiCodi());
			String titularDocumentTipus = null;
			if (consulta.getTitularDocumentTipus() != null) {
				titularDocumentTipus = consulta.getTitularDocumentTipus().toString();
			}
			conslt = Consulta.getBuilder(
							idPeticion,
							consulta.getFuncionariNom(),
							consulta.getFuncionariNif(),
							titularDocumentTipus,
							consulta.getTitularDocumentNum(),
							consulta.getTitularNom(),
							consulta.getTitularLlinatge1(),
							consulta.getTitularLlinatge2(),
							consulta.getTitularNomComplet(),
							consulta.getDepartamentNom(),
							procedimentServei,
							consulta.getFinalitat(),
							consulta.getConsentiment(),
							consulta.getExpedientId(),
							false,
							false,
							null).
					build();
			peticioScspHelper.processarIEmmagatzemarDadesEspecifiques(
					conslt,
					consulta.getDadesEspecifiques());
			LoggerHelper.getInstance().info("Processades i emmagatzemades les dades especifiques. idPeticio (" + idPeticion + ")", log, LoggerHelper.LoggingTipus.CONSULTA.name(), consulta.getServeiCodi());
			if (peticioScspHelper.isEnviarConsultaServei(conslt, false)) {
				LoggerHelper.getInstance().info("Enviarem la consulta. idPeticio (" + idPeticion + ")", log, LoggerHelper.LoggingTipus.CONSULTA.name(), consulta.getServeiCodi());
				conslt.updateEstat(EstatTipus.Processant);
				ResultatEnviamentPeticio resultat = peticioScspHelper.enviarPeticioScsp(
						conslt,
						Arrays.asList(peticioScspHelper.convertirEnSolicitud(conslt)),
						true,
						conslt.isRecobriment(),
						getScspHelper());
				if (resultat.getIdsSolicituds() != null && resultat.getIdsSolicituds().length > 0) {
					conslt.updateScspSolicitudId(resultat.getIdsSolicituds()[0]);
				}
				LoggerHelper.getInstance().info("Consulta realitzada. Estat del resultat: " + resultat.getEstatCodi() + ". idPeticio (" + idPeticion + ")", log, LoggerHelper.LoggingTipus.CONSULTA.name(), consulta.getServeiCodi());
				peticioScspHelper.updateEstatConsulta(conslt, resultat, accioParams);
				if (resultat.isError()) {
					integracioHelper.addAccioError(
							idPeticion,
							IntegracioHelper.INTCODI_SERVEIS_SCSP,
							accioDescripcio,
							accioParams,
							IntegracioAccioTipusEnumDto.ENVIAMENT,
							System.currentTimeMillis() - t0,
							"[" + resultat.getErrorCodi() + "] " + resultat.getErrorDescripcio(),
							(Throwable)null,
							IntegracioHelper.codiEntitat(entitat));
				} else {
					integracioHelper.addAccioOk(
							idPeticion,
							IntegracioHelper.INTCODI_SERVEIS_SCSP,
							accioDescripcio,
							accioParams,
							IntegracioAccioTipusEnumDto.ENVIAMENT,
							System.currentTimeMillis() - t0,
							IntegracioHelper.codiEntitat(entitat));
				}
			}
			Consulta saved = consultaRepository.save(conslt);
			LoggerHelper.getInstance().info("Consulta guardada. idPeticio (" + idPeticion + ")", log, LoggerHelper.LoggingTipus.CONSULTA.name(), consulta.getServeiCodi());
			consultaHelper.propagaCreacioConsulta(saved);
			LoggerHelper.getInstance().info("Consulta propagada. idPeticio (" + idPeticion + ")", log, LoggerHelper.LoggingTipus.CONSULTA.name(), consulta.getServeiCodi());
			return dtoMappingHelper.getMapperFacade().map(
					saved,
					ConsultaDto.class);
		} catch (ConsultaScspException ex) {
			log.error("Error processant la consulta. idPeticio (" + idPeticion + ")", ex);
			return processarConsultaScspException(
					ex,
					conslt,
					accioDescripcio,
					accioParams,
					t0);
		}
	}

	@Transactional(rollbackFor = {ProcedimentServeiNotFoundException.class, ServeiNotAllowedException.class, ConsultaScspException.class})
	@Override
	public ConsultaDto novaConsultaInit(
			ConsultaDto consulta) throws ProcedimentServeiNotFoundException, ServeiNotAllowedException, ConsultaScspGeneracioException {
		LoggerHelper.getInstance().info("Executant consulta del servei (init) (codi=" + consulta.getServeiCodi() + "): " + consulta, log, LoggerHelper.LoggingTipus.CONSULTA.name(), consulta.getServeiCodi());
		String accioDescripcio = "Consulta del servei "  + consulta.getServeiCodi() + " (init)";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("codi", consulta.getServeiCodi());
		long t0 = System.currentTimeMillis();
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		copiarPropertiesToDb();
		ProcedimentServei procedimentServei = procedimentServeiRepository.findByProcedimentIdAndServei(
				consulta.getProcedimentId(),
				consulta.getServeiCodi());
		if (procedimentServei == null || !procedimentServei.isActiu()) {
			log.error("(init) No s'ha trobat el servei (codi=" + consulta.getServeiCodi() + ") del procediment (id=" + consulta.getProcedimentId() + ")");
			throw new ProcedimentServeiNotFoundException();
		}
		if (!serveiHelper.isServeiPermesPerUsuari(
				procedimentServei.getProcediment().getEntitat(),
				procedimentServei.getProcediment(),
				consulta.getServeiCodi())) {
			log.error("(init) L'usuari no te accés al servei (codi=" + auth.getName() + ")");
			throw new ServeiNotAllowedException();
		}
		String idPeticion = getScspHelper().generarIdPeticion(consulta.getServeiCodi());
		LoggerHelper.getInstance().info("(init) Generada idPeticio (" + idPeticion + ") per consulta del servei (codi=" + consulta.getServeiCodi() + ")", log, LoggerHelper.LoggingTipus.CONSULTA.name(), consulta.getServeiCodi());

		Procediment procediment = procedimentServei.getProcediment();
		Servei serveiScsp = procedimentServei.getServeiScsp();

		accioParams.put("procediment", procediment != null ? procediment.getCodi() + " - " + procediment.getNom() : "");
		accioParams.put("servei", serveiScsp != null ? serveiScsp.getCodi() + " - " + serveiScsp.getDescripcio() : "");
		if (procediment.getCodiSiaOrigen() != null) {
			accioParams.put("codiSiaOrigen", procediment.getCodiSiaOrigen());
		}

		integracioHelper.addAccioOk(
				idPeticion,
				IntegracioHelper.INTCODI_SERVEIS_SCSP,
				accioDescripcio,
				accioParams,
				IntegracioAccioTipusEnumDto.ENVIAMENT,
				System.currentTimeMillis() - t0,
				IntegracioHelper.codiEntitat(procediment.getEntitat()));
		String titularDocumentTipus = null;
		if (consulta.getTitularDocumentTipus() != null)
			titularDocumentTipus = consulta.getTitularDocumentTipus().toString();
		Consulta constl = Consulta.getBuilder(
						idPeticion,
						consulta.getFuncionariNom(),
						consulta.getFuncionariNif(),
						titularDocumentTipus,
						consulta.getTitularDocumentNum(),
						consulta.getTitularNom(),
						consulta.getTitularLlinatge1(),
						consulta.getTitularLlinatge2(),
						consulta.getTitularNomComplet(),
						consulta.getDepartamentNom(),
						procedimentServei,
						consulta.getFinalitat(),
						consulta.getConsentiment(),
						consulta.getExpedientId(),
						false,
						false,
						null).
				build();
		Consulta saved = consultaRepository.save(constl);
		LoggerHelper.getInstance().info("(init) Consulta desada. idPeticio (" + idPeticion + ")", log, LoggerHelper.LoggingTipus.CONSULTA.name(), consulta.getServeiCodi());
		consultaHelper.propagaCreacioConsulta(saved);
		LoggerHelper.getInstance().info("(init) Consulta propagada. idPeticio (" + idPeticion + ")", log, LoggerHelper.LoggingTipus.CONSULTA.name(), consulta.getServeiCodi());
		return dtoMappingHelper.getMapperFacade().map(
				saved,
				ConsultaDto.class);
	}

	@Transactional
	@Override
	public void novaConsultaEnviament(
			Long consultaId,
			ConsultaDto consulta) throws ProcedimentServeiNotFoundException, ConsultaNotFoundException, ConsultaScspException {
		String idPeticion = consulta.getScspPeticionId();
		LoggerHelper.getInstance().info("Executant consulta del servei (enviament) (idPeticion=" + idPeticion + ")", log, LoggerHelper.LoggingTipus.CONSULTA.name(), consulta.getServeiCodi());
		String accioDescripcio = "Consulta del servei " + consulta.getServeiCodi() + " (enviament)";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("consultaId", consultaId.toString());
		long t0 = System.currentTimeMillis();
		ProcedimentServei procedimentServei = procedimentServeiRepository.findByProcedimentIdAndServei(
				consulta.getProcedimentId(),
				consulta.getServeiCodi());
		if (procedimentServei == null || !procedimentServei.isActiu()) {
			log.error("(enviament) No s'ha trobat el servei (codi=" + consulta.getServeiCodi() + ") del procediment (id=" + consulta.getProcedimentId() + ") per la peticio: " + idPeticion);
			throw new ProcedimentServeiNotFoundException();
		}
		accioParams.put("procediment", procedimentServei.getProcediment() != null ? procedimentServei.getProcediment().getCodi() + " - " + procedimentServei.getProcediment().getNom() : "");
		accioParams.put("servei", procedimentServei.getServeiScsp() != null ? procedimentServei.getServeiScsp().getCodi() + " - " + procedimentServei.getServeiScsp().getDescripcio() : "");
		Consulta conslt = consultaRepository.findById(consultaId).orElse(null);
		if (conslt == null) {
			log.debug("No s'ha trobat la consulta (id=" + consultaId + ")");
			throw new ConsultaNotFoundException();
		}
		try {
			peticioScspHelper.processarIEmmagatzemarDadesEspecifiques(
					conslt,
					consulta.getDadesEspecifiques());
			LoggerHelper.getInstance().info("(enviament) Processades i emmagatzemades les dades especifiques. idPeticio (" + idPeticion + ")", log, LoggerHelper.LoggingTipus.CONSULTA.name(), consulta.getServeiCodi());
			if (peticioScspHelper.isEnviarConsultaServei(conslt, false)) {
				LoggerHelper.getInstance().info("(enviament) Enviarem la consulta. idPeticio (" + idPeticion + ")", log, LoggerHelper.LoggingTipus.CONSULTA.name(), consulta.getServeiCodi());
				conslt.updateEstat(EstatTipus.Processant);
				consultaHelper.propagaCanviConsulta(conslt);
				LoggerHelper.getInstance().info("(enviament) Consulta canvi propagada. idPeticio (" + idPeticion + ")", log, LoggerHelper.LoggingTipus.CONSULTA.name(), consulta.getServeiCodi());
				ResultatEnviamentPeticio resultat = peticioScspHelper.enviarPeticioScsp(
						conslt,
						Arrays.asList(peticioScspHelper.convertirEnSolicitud(conslt)),
						true,
						conslt.isRecobriment(),
						getScspHelper());
				LoggerHelper.getInstance().info("Consulta realitzada. Estat del resultat: " + resultat.getEstatCodi() + ". idPeticio (" + idPeticion + ")", log, LoggerHelper.LoggingTipus.CONSULTA.name(), consulta.getServeiCodi());
				accioParams.put("idPeticion", idPeticion);
				accioParams.put("idSolicitud", consulta.getScspSolicitudId());
				accioParams.put("estat", "[" + resultat.getEstatCodi() + "] " + resultat.getEstatDescripcio());
				if (resultat.isError()) {
					integracioHelper.addAccioError(
							conslt.getScspPeticionId(),
							IntegracioHelper.INTCODI_SERVEIS_SCSP,
							accioDescripcio,
							accioParams,
							IntegracioAccioTipusEnumDto.ENVIAMENT,
							System.currentTimeMillis() - t0,
							"[" + resultat.getErrorCodi() + "] " + resultat.getErrorDescripcio(),
							(Throwable)null,
							IntegracioHelper.codiEntitat(conslt.getEntitat()));
				} else {
					integracioHelper.addAccioOk(
							conslt.getScspPeticionId(),
							IntegracioHelper.INTCODI_SERVEIS_SCSP,
							accioDescripcio,
							accioParams,
							IntegracioAccioTipusEnumDto.ENVIAMENT,
							System.currentTimeMillis() - t0,
							IntegracioHelper.codiEntitat(conslt.getEntitat()));
				}
			}
		} catch (ConsultaScspException ex) {
			log.error("Error enviant consulta (idPeticion=" + idPeticion + ")", ex);
			processarConsultaScspException(
					ex,
					conslt,
					accioDescripcio,
					accioParams,
					t0);
		}
	}

	@Transactional(rollbackFor = {ConsultaScspException.class})
	@Override
	public ConsultaDto novaConsultaEstat(
			Long consultaId) throws ConsultaNotFoundException, ConsultaScspException {
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("consultaId", consultaId.toString());
		long t0 = System.currentTimeMillis();
		Consulta consulta = consultaRepository.findById(consultaId).orElse(null);
		if (consulta == null) {
			log.error("(estat) No s'ha trobat la consulta (id=" + consultaId + ")");
			throw new ConsultaNotFoundException();
		}
		LoggerHelper.getInstance().info("Executant consulta del servei (estat) (consultaId=" + consultaId + ")", log, LoggerHelper.LoggingTipus.CONSULTA.name(), consulta.getServeiCodi());
		String idPeticion = consulta.getScspPeticionId();
		String accioDescripcio = "Consulta del servei " + consulta.getServeiCodi() +" (estat)";
		if (consulta.getProcedimentServei() != null) {
			ProcedimentServei procedimentServei = consulta.getProcedimentServei();
			accioParams.put("procediment", consulta.getProcedimentServei().getProcediment() != null ? procedimentServei.getProcediment().getCodi() + " - " + procedimentServei.getProcediment().getNom() : "");
			accioParams.put("servei", procedimentServei.getServeiScsp() != null ? procedimentServei.getServeiScsp().getCodi() + " - " + procedimentServei.getServeiScsp().getDescripcio() : "");
		}
		try {
			// Si l'estat de la consulta és pendent aleshores voldrà dir que la petició encara no s'ha
			// enviat i no te sentit refrescar el seu estat.
			if (consulta.getEstat() != EstatTipus.Pendent) {
				LoggerHelper.getInstance().info("(estat) Obtenir resultat enviament. ScspPeticionId (" + idPeticion + ")", log, LoggerHelper.LoggingTipus.CONSULTA.name(), consulta.getServeiCodi());
				ResultatEnviamentPeticio resultat = getScspHelper().recuperarResultatEnviamentPeticio(idPeticion);
				if (resultat.getIdsSolicituds() != null && resultat.getIdsSolicituds().length > 0) {
					consulta.updateScspSolicitudId(resultat.getIdsSolicituds()[0]);
					consultaHelper.propagaCanviConsulta(consulta);
					LoggerHelper.getInstance().info("(estat) Consulta canvi propagada. idPeticio (" + idPeticion + ")", log, LoggerHelper.LoggingTipus.CONSULTA.name(), consulta.getServeiCodi());
				}
				// Si l'estat de la consulta és Error vol dir que l'error s'ha processat amb anterioritat
				// i no és necessari actualitzar l'estat. Si l'estat s'actualitza segurament el posarà com
				// a pendent i no seria l'estat correcte.
				if (consulta.getEstat() != EstatTipus.Error) {
					peticioScspHelper.updateEstatConsulta(consulta, resultat, accioParams);
					LoggerHelper.getInstance().info("(estat) Estat actualitzat. idPeticio (" + idPeticion + ")", log, LoggerHelper.LoggingTipus.CONSULTA.name(), consulta.getServeiCodi());
				}

			}
			integracioHelper.addAccioOk(
					consulta.getScspPeticionId(),
					IntegracioHelper.INTCODI_SERVEIS_SCSP,
					accioDescripcio,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					IntegracioHelper.codiEntitat(consulta.getEntitat()));
			return dtoMappingHelper.getMapperFacade().map(
					consulta,
					ConsultaDto.class);
		} catch (Exception ex) {
			String errorDescripcio = "Error al obtenir l'estat de la petició corresponent a la consulta (consultaId=" + consultaId + ")";
			log.error(errorDescripcio + ". idPeticio (" + idPeticion + ")", ex);
			integracioHelper.addAccioError(
					consulta.getScspPeticionId(),
					IntegracioHelper.INTCODI_SERVEIS_SCSP,
					accioDescripcio,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex,
					IntegracioHelper.codiEntitat(consulta.getEntitat()));
			throw new ConsultaScspEstatException(consulta.getScspPeticionId(), ex);
		}
	}

	@Transactional(rollbackFor = {ProcedimentServeiNotFoundException.class, ServeiNotAllowedException.class, ConsultaScspException.class})
	@Override
	public ConsultaDto novaConsultaMultiple(
			ConsultaDto consulta) throws ValidacioDadesPeticioException, ProcedimentServeiNotFoundException, ServeiNotAllowedException, ConsultaScspException {
		LoggerHelper.getInstance().info("Executant consulta del servei (codi=" + consulta.getServeiCodi() + "): " + consulta, log, LoggerHelper.LoggingTipus.CONS_MULT.name(), consulta.getServeiCodi());
		String accioDescripcio = "Consulta múltiple del servei " + consulta.getServeiCodi();
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("codi", consulta.getServeiCodi());
		long t0 = System.currentTimeMillis();
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		copiarPropertiesToDb();
		ProcedimentServei procedimentServei = procedimentServeiRepository.findByProcedimentIdAndServei(
				consulta.getProcedimentId(),
				consulta.getServeiCodi());
		if (procedimentServei == null || !procedimentServei.isActiu()) {
			log.error("No s'ha trobat el servei (codi=" + consulta.getServeiCodi() + ") del procediment (id=" + consulta.getProcedimentId() + ")");
			throw new ProcedimentServeiNotFoundException();
		}

		Procediment procediment = procedimentServei.getProcediment();
		Servei serveiScsp = procedimentServei.getServeiScsp();

		accioParams.put("procediment", procediment != null ? procediment.getCodi() + " - " + procediment.getNom() : "");
		accioParams.put("servei", serveiScsp != null ? serveiScsp.getCodi() + " - " + serveiScsp.getDescripcio() : "");
		if (procediment.getCodiSiaOrigen() != null) {
			accioParams.put("codiSiaOrigen", procediment.getCodiSiaOrigen());
		}

		if (!serveiHelper.isServeiPermesPerUsuari(
				procedimentServei.getProcediment().getEntitat(),
				procedimentServei.getProcediment(),
				consulta.getServeiCodi())) {
			LoggerHelper.getInstance().info("L'usuari no te accés al servei (codi=" + auth.getName() + ")", log, LoggerHelper.LoggingTipus.CONS_MULT.name(), consulta.getServeiCodi());
			throw new ServeiNotAllowedException();
		}
		Consulta conslt = null;
		String idPeticion = null;
		try {
			idPeticion = getScspHelper().generarIdPeticion(consulta.getServeiCodi());
			conslt = Consulta.getBuilder(
							idPeticion,
							consulta.getFuncionariNom(),
							consulta.getFuncionariNif(),
							null,
							null,
							null,
							null,
							null,
							null,
							consulta.getDepartamentNom(),
							procedimentServei,
							null,
							null,
							null,
							false,
							true,
							null).
					build();
			conslt.updateEstat(EstatTipus.Pendent);
			List<Solicitud> solicituds = peticioScspHelper.convertirEnMultiplesSolicituds(consulta, procedimentServei);
			LoggerHelper.getInstance().info("Consulta convertida en múltiples solicituds (idPeticio: " + idPeticion + ")", log, LoggerHelper.LoggingTipus.CONS_MULT.name(), consulta.getServeiCodi());
			ResultatEnviamentPeticio resultat = peticioScspHelper.enviarPeticioScsp(
					conslt,
					solicituds,
					false,
					conslt.isRecobriment(),
					getScspHelper());
			LoggerHelper.getInstance().info("Consulta enviada (idPeticio: " + idPeticion + ")", log, LoggerHelper.LoggingTipus.CONS_MULT.name(), consulta.getServeiCodi());
			peticioScspHelper.updateEstatConsulta(conslt, resultat, accioParams);
			LoggerHelper.getInstance().info("Consulta actualitzat estat (idPeticio: " + idPeticion + ")", log, LoggerHelper.LoggingTipus.CONS_MULT.name(), consulta.getServeiCodi());
			if (resultat.isError()) {
				integracioHelper.addAccioError(
						idPeticion,
						IntegracioHelper.INTCODI_SERVEIS_SCSP,
						accioDescripcio,
						accioParams,
						IntegracioAccioTipusEnumDto.ENVIAMENT,
						System.currentTimeMillis() - t0,
						"[" + resultat.getErrorCodi() + "] " + resultat.getErrorDescripcio(),
						(Throwable)null,
						IntegracioHelper.codiEntitat(procedimentServei.getProcediment().getEntitat()));
			} else {
				integracioHelper.addAccioOk(
						idPeticion,
						IntegracioHelper.INTCODI_SERVEIS_SCSP,
						accioDescripcio,
						accioParams,
						IntegracioAccioTipusEnumDto.ENVIAMENT,
						System.currentTimeMillis() - t0,
						IntegracioHelper.codiEntitat(procedimentServei.getProcediment().getEntitat()));
			}
			Consulta saved = consultaRepository.save(conslt);
			consultaHelper.propagaCreacioConsulta(saved);
			LoggerHelper.getInstance().info("Consulta propagada (idPeticio: " + idPeticion + ")", log, LoggerHelper.LoggingTipus.CONS_MULT.name(), consulta.getServeiCodi());
			int solicitudIndex = 0;
			for (Solicitud solicitud: solicituds) {
				String titularDocumentTipus = null;
				if (solicitud.getTitularDocumentTipus() != null)
					titularDocumentTipus = solicitud.getTitularDocumentTipus().toString();
				Consulta cs = Consulta.getBuilder(
								idPeticion,
								consulta.getFuncionariNom(),
								consulta.getFuncionariNif(),
								titularDocumentTipus,
								solicitud.getTitularDocument(),
								solicitud.getTitularNom(),
								solicitud.getTitularLlinatge1(),
								solicitud.getTitularLlinatge2(),
								solicitud.getTitularNomComplet(),
								consulta.getDepartamentNom(),
								procedimentServei,
								solicitud.getFinalitat(),
								(solicitud.getConsentiment() == es.caib.pinbal.scsp.Consentiment.Llei) ? Consentiment.Llei : Consentiment.Si,
								solicitud.getExpedientId(),
								false,
								false,
								conslt).
						build();
				cs.updateScspSolicitudId(resultat.getIdsSolicituds()[solicitudIndex++]);
				peticioScspHelper.updateEstatConsulta(cs, resultat, null);
				consultaRepository.save(cs);
				consultaHelper.propagaCreacioConsulta(cs);
				LoggerHelper.getInstance().info("Consulta individual propagada (idPeticio: " + cs.getId() + ")", log, LoggerHelper.LoggingTipus.CONS_MULT.name(), consulta.getServeiCodi());
			}
			return dtoMappingHelper.getMapperFacade().map(
					saved,
					ConsultaDto.class);
		} catch (ConsultaScspException ex) {
			log.error("Error realitzant consulta múltiple", ex);
			return processarConsultaScspException(
					ex,
					conslt,
					accioDescripcio,
					accioParams,
					t0);
		}
	}

	@Transactional(rollbackFor = {EntitatNotFoundException.class, ProcedimentNotFoundException.class, ProcedimentNotFoundException.class, AccesExternException.class, ServeiNotAllowedException.class, ConsultaScspException.class})
	@Override
	public ConsultaDto novaConsultaRecobriment(
			String serveiCodi,
			RecobrimentSolicitudDto solicitud) throws EntitatNotFoundException, ProcedimentNotFoundException, ProcedimentServeiNotFoundException, ServeiNotAllowedException, ConsultaScspException {
		LoggerHelper.getInstance().info("Executant consulta del servei via recobriment (entitatCif=" + solicitud.getEntitatCif() + ", procedimentCodi=" + solicitud.getProcedimentCodi() + ", serveiCodi=" + serveiCodi + ")", log, LoggerHelper.LoggingTipus.CONS_REC.name(), serveiCodi);
		String accioDescripcio = "Consulta del servei " + serveiCodi + " via recobriment";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("entitatCif", solicitud.getEntitatCif());
		accioParams.put("procedimentCodi", solicitud.getProcedimentCodi());
		accioParams.put("serveiCodi", serveiCodi);
		long t0 = System.currentTimeMillis();
		copiarPropertiesToDb();
		String entitatCif = solicitud.getEntitatCif();
		String procedimentCodi = solicitud.getProcedimentCodi();
		Entitat entitat = entitatRepository.findByCif(entitatCif);
		if (entitat == null) {
			log.error("No s'ha trobat l'entitat (entitatCif=" + entitatCif + ")");
			throw new EntitatNotFoundException();
		}
		Procediment procediment = procedimentRepository.findByEntitatAndCodi(entitat, procedimentCodi);
		if (procediment == null) {
			log.error("No s'ha trobat el procediment (entitatCif=" + entitatCif + ", procedimentCodi=" + procedimentCodi + ")");
			throw new ProcedimentNotFoundException();
		}
		ProcedimentServei procedimentServei = procedimentServeiRepository.findByProcedimentIdAndServei(
				procediment.getId(),
				serveiCodi);
		if (procedimentServei == null || !procedimentServei.isActiu()) {
			log.error("No s'ha trobat el servei (serveiCodi=" + serveiCodi + ") del procediment (id=" + procediment.getId() + ")");
			throw new ProcedimentServeiNotFoundException();
		}

		Servei serveiScsp = procedimentServei.getServeiScsp();
		accioParams.put("procediment", procediment != null ? procediment.getCodi() + " - " + procediment.getNom() : "");
		accioParams.put("servei", serveiScsp != null ? serveiScsp.getCodi() + " - " + serveiScsp.getDescripcio() : "");
		if (procediment.getCodiSiaOrigen() != null) {
			accioParams.put("codiSiaOrigen", procediment.getCodiSiaOrigen());
		}

		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		usuariHelper.init(auth.getName());
		if (!serveiHelper.isServeiPermesPerUsuari(
				entitat,
				procediment,
				serveiCodi)) {
			log.error("L'usuari no te accés al servei (usuari=" + auth.getName() + ")");
			throw new ServeiNotAllowedException();
		}
		Consulta conslt = null;
		String idPeticion = null;
		try {
			idPeticion = getScspHelper().generarIdPeticion(serveiCodi);
			LoggerHelper.getInstance().info("Generada idPeticio (" + idPeticion + ") per consulta del servei (codi=" + serveiCodi + ")", log, LoggerHelper.LoggingTipus.CONS_REC.name(), serveiCodi);
			conslt = Consulta.getBuilder(
							idPeticion,
							solicitud.getFuncionariNom(),
							solicitud.getFuncionariNif(),
							(solicitud.getTitularDocumentTipus() != null) ? solicitud.getTitularDocumentTipus().toString() : null,
							solicitud.getTitularDocumentNum(),
							solicitud.getTitularNom(),
							solicitud.getTitularLlinatge1(),
							solicitud.getTitularLlinatge2(),
							solicitud.getTitularNomComplet(),
							solicitud.getDepartamentNom(),
							procedimentServei,
							solicitud.getFinalitat(),
							solicitud.getConsentiment(),
							solicitud.getExpedientId(),
							true,
							false,
							null).
					build();
			conslt.updateJustificantGestionatPerAplicacio(solicitud.isJustificantGestionatPerAplicacio());
			conslt.updateEstat(EstatTipus.Pendent);
			Solicitud solicitudEnviar = peticioScspHelper.convertirEnSolicitud(
					entitat,
					procediment,
					serveiCodi,
					solicitud.getFuncionariNom(),
					solicitud.getFuncionariNif(),
					solicitud.getTitularDocumentTipus(),
					solicitud.getTitularDocumentNum(),
					solicitud.getTitularNom(),
					solicitud.getTitularLlinatge1(),
					solicitud.getTitularLlinatge2(),
					solicitud.getTitularNomComplet(),
					solicitud.getFinalitat(),
					solicitud.getConsentiment(),
					solicitud.getDepartamentNom(),
					solicitud.getUnitatTramitadoraCodi(),
					solicitud.getExpedientId(),
					solicitud.getDadesEspecifiques(),
					procedimentServei,
					getScspHelper());
			if (solicitud.getDadesEspecifiques() != null) {
				try {
					conslt.updateDadesEspecifiques(nodeToJson(solicitud.getDadesEspecifiques()));
				} catch (Exception e) {
					log.error("No s'ha pogut generar el json de dades específiques a partir de l'xml.", e);
				}
			}
			LoggerHelper.getInstance().info("Solicitud generada. idPeticio (" + idPeticion + ")", log, LoggerHelper.LoggingTipus.CONS_REC.name(), serveiCodi);
			ResultatEnviamentPeticio resultat = peticioScspHelper.enviarPeticioScsp(
					conslt,
					Arrays.asList(solicitudEnviar),
					true,
					conslt.isRecobriment(),
					getScspHelper());
			if (resultat.getIdsSolicituds() != null && resultat.getIdsSolicituds().length > 0) {
				conslt.updateScspSolicitudId(resultat.getIdsSolicituds()[0]);
			}
			LoggerHelper.getInstance().info("Consulta realitzada. Estat del resultat: " + resultat.getEstatCodi() + ". idPeticio (" + idPeticion + ")", log, LoggerHelper.LoggingTipus.CONS_REC.name(), serveiCodi);
			peticioScspHelper.updateEstatConsulta(conslt, resultat, accioParams);
			if (resultat.isError()) {
				integracioHelper.addAccioError(
						idPeticion,
						IntegracioHelper.INTCODI_SERVEIS_SCSP,
						accioDescripcio,
						accioParams,
						IntegracioAccioTipusEnumDto.ENVIAMENT,
						System.currentTimeMillis() - t0,
						"[" + resultat.getErrorCodi() + "] " + resultat.getErrorDescripcio(),
						(Throwable)null,
						IntegracioHelper.codiEntitat(entitat));
			} else {
				integracioHelper.addAccioOk(
						idPeticion,
						IntegracioHelper.INTCODI_SERVEIS_SCSP,
						accioDescripcio,
						accioParams,
						IntegracioAccioTipusEnumDto.ENVIAMENT,
						System.currentTimeMillis() - t0,
						IntegracioHelper.codiEntitat(entitat));
			}
			Consulta saved = consultaRepository.save(conslt);
			LoggerHelper.getInstance().info("Consulta guardada. idPeticio (" + idPeticion + ")", log, LoggerHelper.LoggingTipus.CONS_REC.name(), serveiCodi);
			consultaHelper.propagaCreacioConsulta(saved);
			LoggerHelper.getInstance().info("Consulta propagada. idPeticio (" + idPeticion + ")", log, LoggerHelper.LoggingTipus.CONS_REC.name(), serveiCodi);
			ConsultaDto resposta = dtoMappingHelper.getMapperFacade().map(
					saved,
					ConsultaDto.class);
			if (resultat.isError()) {
				// Si la petició ha produit un error ompl els camps per permetre
				// al recobriment generar el missatge amb informació de l'error.
				resposta.setRespostaEstadoCodigo(resultat.getErrorCodi());
				resposta.setRespostaEstadoError(resultat.getErrorDescripcio());
			} else {
				// Si no hi ha error genera el justificant
                /*justificantHelperFactory.getJustificantHelper().generarCustodiarJustificantPendent(
						saved,
						getScspHelper());*/
			}
			return resposta;
		} catch (ConsultaScspException ex) {
			log.error("Error processant la consulta via recobriment. idPeticio (" + idPeticion + ")", ex);
			return processarConsultaScspException(
					ex,
					conslt,
					accioDescripcio,
					accioParams,
					t0);
		}
	}

	private String nodeToJson(Node node) throws Exception {
		ObjectMapper mapper = new ObjectMapper();
		ObjectNode jsonNode = mapper.createObjectNode();
		String path = "";

		nodeToJson(node, "", jsonNode, mapper);
		return jsonNode.toString();
	}

	private void nodeToJson(Node node, String path, ObjectNode jsonNode, ObjectMapper mapper) throws Exception {

		NodeList nodeList = node.getChildNodes();
		if (node.getNodeType() == Node.ELEMENT_NODE) {
			path += node.getNodeName() + "/";
		}

		for(int i = 0; i < nodeList.getLength(); i++) {
			Node currentNode = nodeList.item(i);
			// Only add 'leaf' nodes (nodes without children) to JSON
			if(currentNode.getChildNodes().getLength() == 1 && currentNode.getChildNodes().item(0).getNodeType() == Node.TEXT_NODE) {
				jsonNode.put(path + currentNode.getNodeName(), currentNode.getTextContent());
			} else if (currentNode.getNodeType() == Node.ELEMENT_NODE && currentNode.getChildNodes().getLength() == 0) {
				jsonNode.put(path + currentNode.getNodeName(), "");
			}
			// Recursive call for children if it's not a 'leaf' node
			if(currentNode.getChildNodes().getLength() > 0) {
				nodeToJson(currentNode, path, jsonNode, mapper);
			}
		}
	}

	@Transactional(rollbackFor = {EntitatNotFoundException.class, ProcedimentNotFoundException.class, ProcedimentNotFoundException.class, AccesExternException.class, ServeiNotAllowedException.class, ConsultaScspException.class})
	@Override
	public ConsultaDto novaConsultaRecobrimentInit(
			String serveiCodi,
			RecobrimentSolicitudDto solicitud) throws EntitatNotFoundException, ProcedimentNotFoundException, ProcedimentServeiNotFoundException, ServeiNotAllowedException, ConsultaScspException {
		LoggerHelper.getInstance().info("Executant consulta del servei via recobriment (init) (entitatCif=" + solicitud.getEntitatCif() + ", procedimentCodi=" + solicitud.getProcedimentCodi() + ", serveiCodi=" + serveiCodi + ")", log, LoggerHelper.LoggingTipus.CONS_REC.name(), serveiCodi);
		String accioDescripcio = "Consulta del servei " + serveiCodi + " via recobriment (init)";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("entitatCif", solicitud.getEntitatCif());
//		accioParams.put("procedimentCodi", solicitud.getProcedimentCodi());
//		accioParams.put("serveiCodi", serveiCodi);
		long t0 = System.currentTimeMillis();
		copiarPropertiesToDb();
		Entitat entitat = entitatRepository.findByCif(solicitud.getEntitatCif());
		if (entitat == null) {
			log.error("(init) No s'ha trobat l'entitat (entitatCif=" + solicitud.getEntitatCif() + ")");
			throw new EntitatNotFoundException();
		}
		Procediment procediment = procedimentRepository.findByEntitatAndCodi(entitat, solicitud.getProcedimentCodi());
		if (procediment == null) {
			procediment = procedimentRepository.findByEntitatAndCodiSia(entitat, solicitud.getProcedimentCodi());
		}
		if (procediment == null) {
			log.error("(init) No s'ha trobat el procediment (entitatCif=" + solicitud.getEntitatCif() + ", procedimentCodi=" + solicitud.getProcedimentCodi() + ")");
			throw new ProcedimentNotFoundException();
		}
		ProcedimentServei procedimentServei = procedimentServeiRepository.findByProcedimentIdAndServei(
				procediment.getId(),
				serveiCodi);
		if (procedimentServei == null || !procedimentServei.isActiu()) {
			log.error("(init) No s'ha trobat el servei (serveiCodi=" + serveiCodi + ") del procediment (id=" + procediment.getId() + ")");
			throw new ProcedimentServeiNotFoundException();
		}

		Servei serveiScsp = procedimentServei.getServeiScsp();
		accioParams.put("procediment", procediment != null ? procediment.getCodi() + " - " + procediment.getNom() : "");
		accioParams.put("servei", serveiScsp != null ? serveiScsp.getCodi() + " - " + serveiScsp.getDescripcio() : "");
		if (procediment.getCodiSiaOrigen() != null) {
			accioParams.put("codiSiaOrigen", procediment.getCodiSiaOrigen());
		}
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		usuariHelper.init(auth.getName());
		if (!serveiHelper.isServeiPermesPerUsuari(
				entitat,
				procediment,
				serveiCodi)) {
			log.error("(init) L'usuari no te accés al servei (usuari=" + auth.getName() + ")");
			throw new ServeiNotAllowedException();
		}
		String idPeticion = getScspHelper().generarIdPeticion(serveiCodi);
		LoggerHelper.getInstance().info("(init) Generada idPeticio (" + idPeticion + ") per consulta del servei (codi=" + serveiCodi + ")", log, LoggerHelper.LoggingTipus.CONS_REC.name(), serveiCodi);
		integracioHelper.addAccioOk(
				idPeticion,
				IntegracioHelper.INTCODI_SERVEIS_SCSP,
				accioDescripcio,
				accioParams,
				IntegracioAccioTipusEnumDto.ENVIAMENT,
				System.currentTimeMillis() - t0,
				IntegracioHelper.codiEntitat(entitat));
		Consulta conslt = Consulta.getBuilder(
						idPeticion,
						solicitud.getFuncionariNom(),
						solicitud.getFuncionariNif(),
						(solicitud.getTitularDocumentTipus() != null) ? solicitud.getTitularDocumentTipus().toString() : null,
						solicitud.getTitularDocumentNum(),
						solicitud.getTitularNom(),
						solicitud.getTitularLlinatge1(),
						solicitud.getTitularLlinatge2(),
						solicitud.getTitularNomComplet(),
						solicitud.getDepartamentNom(),
						procedimentServei,
						solicitud.getFinalitat(),
						solicitud.getConsentiment(),
						solicitud.getExpedientId(),
						true,
						false,
						null).
				build();
		conslt.updateJustificantGestionatPerAplicacio(solicitud.isJustificantGestionatPerAplicacio());
//		conslt.updateDadesEspecifiques(recobrimentV2Helper.dadesEspecifiquesToJson(solicitud.getDadesEspecifiques()));
		if (solicitud.getDadesEspecifiques() != null) {
			try {
				conslt.updateDadesEspecifiques(nodeToJson(solicitud.getDadesEspecifiques()));
			} catch (Exception e) {
				log.error("No s'ha pogut generar el json de dades específiques a partir de l'xml.", e);
			}
		}
		Consulta saved = consultaRepository.save(conslt);
		LoggerHelper.getInstance().info("(init) Consulta desada. idPeticio (" + idPeticion + ")", log, LoggerHelper.LoggingTipus.CONS_REC.name(), serveiCodi);
		consultaHelper.propagaCreacioConsulta(saved);
		LoggerHelper.getInstance().info("(init) Consulta propagada. idPeticio (" + idPeticion + ")", log, LoggerHelper.LoggingTipus.CONS_REC.name(), serveiCodi);
		ConsultaDto resposta = dtoMappingHelper.getMapperFacade().map(
				saved,
				ConsultaDto.class);
		return resposta;
	}

	@Transactional
	@Override
	public void novaConsultaRecobrimentEnviament(
			Long consultaId,
			RecobrimentSolicitudDto solicitud) throws ConsultaNotFoundException, ConsultaScspException {
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("consultaId", consultaId.toString());
		long t0 = System.currentTimeMillis();
		Consulta consulta = consultaRepository.findById(consultaId).orElse(null);
		if (consulta == null) {
			log.debug("No s'ha trobat la consulta (id=" + consultaId + ")");
			throw new ConsultaNotFoundException();
		}
		LoggerHelper.getInstance().info("Executant consulta del servei via recobriment (enviament) (consultaId=" + consultaId + ")", log, LoggerHelper.LoggingTipus.CONS_REC.name(), consulta.getServeiCodi());
		String idPeticion = consulta.getScspPeticionId();
		String accioDescripcio = "Consulta del servei " + consulta.getServeiCodi() + " via recobriment (enviament)";
		ProcedimentServei procedimentServei = consulta.getProcedimentServei();
		if (procedimentServei != null) {
			accioParams.put("procediment", procedimentServei.getProcediment() != null ? procedimentServei.getProcediment().getCodi() + " - " + procedimentServei.getProcediment().getNom() : "");
			accioParams.put("servei", procedimentServei.getServeiScsp() != null ? procedimentServei.getServeiScsp().getCodi() + " - " + procedimentServei.getServeiScsp().getDescripcio() : "");
		}
		try {
			DocumentTipus documentTipus = (consulta.getTitularDocumentTipus() != null) ? DocumentTipus.valueOf(consulta.getTitularDocumentTipus()) : null;
			Entitat entitat = procedimentServei.getProcediment().getEntitat();
			Solicitud solicitudEnviar = peticioScspHelper.convertirEnSolicitud(
					entitat,
					procedimentServei.getProcediment(),
					procedimentServei.getServei(),
					consulta.getFuncionariNom(),
					consulta.getFuncionariDocumentNum(),
					documentTipus,
					consulta.getTitularDocumentNum(),
					consulta.getTitularNom(),
					consulta.getTitularLlinatge1(),
					consulta.getTitularLlinatge2(),
					consulta.getTitularNomComplet(),
					solicitud.getFinalitat(),
					solicitud.getConsentiment(),
					solicitud.getDepartamentNom(),
					solicitud.getUnitatTramitadoraCodi(),
					solicitud.getExpedientId(),
					solicitud.getDadesEspecifiques(),
					procedimentServei,
					getScspHelper());
			consulta.updateEstat(EstatTipus.Processant);
			consultaHelper.propagaCanviConsulta(consulta);
			LoggerHelper.getInstance().info("(enviament) Consulta canvi propagada. idPeticio (" + idPeticion + ")", log, LoggerHelper.LoggingTipus.CONS_REC.name(), consulta.getServeiCodi());
			ResultatEnviamentPeticio resultat = peticioScspHelper.enviarPeticioScsp(
					consulta,
					Arrays.asList(solicitudEnviar),
					true,
					consulta.isRecobriment(),
					getScspHelper());
			LoggerHelper.getInstance().info("(enviament) Consulta realitzada. Estat del resultat: " + resultat.getEstatCodi() + ". idPeticio (" + idPeticion + ")", log, LoggerHelper.LoggingTipus.CONS_REC.name(), consulta.getServeiCodi());
			accioParams.put("idPeticion", idPeticion);
			accioParams.put("idSolicitud", consulta.getScspSolicitudId());
			accioParams.put("estat", "[" + resultat.getEstatCodi() + "] " + resultat.getEstatDescripcio());
			if (resultat.isError()) {
				integracioHelper.addAccioError(
						idPeticion,
						IntegracioHelper.INTCODI_SERVEIS_SCSP,
						accioDescripcio,
						accioParams,
						IntegracioAccioTipusEnumDto.ENVIAMENT,
						System.currentTimeMillis() - t0,
						"[" + resultat.getErrorCodi() + "] " + resultat.getErrorDescripcio(),
						(Throwable)null,
						IntegracioHelper.codiEntitat(entitat));
			} else {
				integracioHelper.addAccioOk(
						idPeticion,
						IntegracioHelper.INTCODI_SERVEIS_SCSP,
						accioDescripcio,
						accioParams,
						IntegracioAccioTipusEnumDto.ENVIAMENT,
						System.currentTimeMillis() - t0,
						IntegracioHelper.codiEntitat(entitat));
			}
		} catch (ConsultaScspException ex) {
			log.error("(enviament) Error enviant consulta via recobriment (idPeticion=" + idPeticion + ")", ex);
			processarConsultaScspException(
					ex,
					consulta,
					accioDescripcio,
					accioParams,
					t0);
		}
	}

	@Transactional(rollbackFor = {EntitatNotFoundException.class, ProcedimentNotFoundException.class, ProcedimentNotFoundException.class, AccesExternException.class, ServeiNotAllowedException.class, ScspException.class})
	@Override
	public ConsultaDto novaConsultaRecobrimentEstat(
			Long consultaId) throws ConsultaNotFoundException, ConsultaScspException {
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("consultaId", consultaId.toString());
		long t0 = System.currentTimeMillis();
		Consulta consulta = consultaRepository.findById(consultaId).orElse(null);
		if (consulta == null) {
			log.error("(estat) No s'ha trobat la consulta (id=" + consultaId + ")");
			throw new ConsultaNotFoundException();
		}
		LoggerHelper.getInstance().info("Executant consulta del servei via recobriment (estat) (consultaId=" + consultaId + ")", log, LoggerHelper.LoggingTipus.CONS_REC.name(), consulta.getServeiCodi());
		String idPeticion = consulta.getScspPeticionId();
		String accioDescripcio = "Consulta del servei " + consulta.getServeiCodi() + " via recobriment (estat)";
		if (consulta.getProcedimentServei() != null) {
			ProcedimentServei procedimentServei = consulta.getProcedimentServei();
			accioParams.put("procediment", procedimentServei.getProcediment() != null ? procedimentServei.getProcediment().getCodi() + " - " + procedimentServei.getProcediment().getNom() : "");
			accioParams.put("servei", procedimentServei.getServeiScsp() != null ? procedimentServei.getServeiScsp().getCodi() + " - " + procedimentServei.getServeiScsp().getDescripcio() : "");
		}
		try {
			ResultatEnviamentPeticio resultat = getScspHelper().recuperarResultatEnviamentPeticio(idPeticion);
			if (resultat.getIdsSolicituds() != null && resultat.getIdsSolicituds().length > 0) {
				consulta.updateScspSolicitudId(resultat.getIdsSolicituds()[0]);
				consultaHelper.propagaCanviConsulta(consulta);
				LoggerHelper.getInstance().info("(estat) Consulta canvi propagada. idPeticio (" + idPeticion + ")", log, LoggerHelper.LoggingTipus.CONS_REC.name(), consulta.getServeiCodi());
			}
			// Si l'estat de la consulta és Error vol dir que l'error s'ha processat amb anterioritat
			// i no és necessari actualitzar l'estat. Si l'estat s'actualitza segurament el posarà com
			// a pendent i no seria l'estat correcte.
			if (consulta.getEstat() != EstatTipus.Error) {
				peticioScspHelper.updateEstatConsulta(consulta, resultat, accioParams);
				LoggerHelper.getInstance().info("(estat) Estat actualitzat. idPeticio (" + idPeticion + ")", log, LoggerHelper.LoggingTipus.CONS_REC.name(), consulta.getServeiCodi());
			}
			integracioHelper.addAccioOk(
					idPeticion,
					IntegracioHelper.INTCODI_SERVEIS_SCSP,
					accioDescripcio,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					IntegracioHelper.codiEntitat(consulta.getEntitat()));
			ConsultaDto resposta = dtoMappingHelper.getMapperFacade().map(
					consulta,
					ConsultaDto.class);
			if (resultat.isError()) {
				// Si la petició ha produit un error ompl els camps per permetre
				// al recobriment generar el missatge amb informació de l'error.
				resposta.setRespostaEstadoCodigo(resultat.getErrorCodi());
				resposta.setRespostaEstadoError(resultat.getErrorDescripcio());
			}
			return resposta;
		} catch (Exception ex) {
			String errorDescripcio = "Error al obtenir l'estat de la petició corresponent a la consulta (consultaId=" + consultaId + ")";
			log.error("(estat) " + errorDescripcio + ". idPeticio (" + idPeticion + ")", ex);
			integracioHelper.addAccioError(
					idPeticion,
					IntegracioHelper.INTCODI_SERVEIS_SCSP,
					accioDescripcio,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					errorDescripcio,
					ex,
					IntegracioHelper.codiEntitat(consulta.getEntitat()));
			throw new ConsultaScspEstatException(idPeticion, ex);
		}
	}

	@Transactional(rollbackFor = {EntitatNotFoundException.class, ProcedimentNotFoundException.class, ProcedimentServeiNotFoundException.class, ServeiNotAllowedException.class, ConsultaScspException.class})
	@Override
	public ConsultaDto novaConsultaRecobrimentMultiple(
			String serveiCodi,
			List<RecobrimentSolicitudDto> solicituds) throws EntitatNotFoundException, ProcedimentNotFoundException, ProcedimentServeiNotFoundException, ServeiNotAllowedException, ConsultaScspException {
		LoggerHelper.getInstance().info("Executant consulta múltiple del servei via recobriment (serveiCodi=" + serveiCodi + ", solicituds=" + ((solicituds != null) ? solicituds.size() : "") + ")", log, LoggerHelper.LoggingTipus.CONS_REC_MULT.name(), serveiCodi);
		String accioDescripcio = "Consulta múltiple del servei " + serveiCodi + " via recobriment";
		Map<String, String> accioParams = new HashMap<String, String>();
		accioParams.put("serveiCodi", serveiCodi);
		accioParams.put("serveiCodi", (solicituds != null) ? String.valueOf(solicituds.size()) : "");
		long t0 = System.currentTimeMillis();
		copiarPropertiesToDb();
		RecobrimentSolicitudDto primeraSolicitud = solicituds.get(0);
		String entitatCif = primeraSolicitud.getEntitatCif();
		String procedimentCodi = primeraSolicitud.getProcedimentCodi();
		String funcionariNom = primeraSolicitud.getFuncionariNom();
		String funcionariNif = primeraSolicitud.getFuncionariNif();
		String departamentNom = primeraSolicitud.getDepartamentNom();
		Entitat entitat = entitatRepository.findByCif(entitatCif);
		if (entitat == null) {
			log.error("No s'ha trobat l'entitat (entitatCif=" + entitatCif + ")");
			throw new EntitatNotFoundException();
		}
		Procediment procediment = procedimentRepository.findByEntitatAndCodi(entitat, procedimentCodi);
		if (procediment == null) {
			log.error("No s'ha trobat el procediment (entitatCif=" + entitatCif + ", procedimentCodi=" + procedimentCodi + ")");
			throw new ProcedimentNotFoundException();
		}
		ProcedimentServei procedimentServei = procedimentServeiRepository.findByProcedimentIdAndServei(
				procediment.getId(),
				serveiCodi);
		if (procedimentServei == null || !procedimentServei.isActiu()) {
			log.error("No s'ha trobat el servei (serveiCodi=" + serveiCodi + ") del procediment (id=" + procediment.getId() + ")");
			throw new ProcedimentServeiNotFoundException();
		}

		Servei serveiScsp = procedimentServei.getServeiScsp();
		accioParams.put("procediment", procediment != null ? procediment.getCodi() + " - " + procediment.getNom() : "");
		accioParams.put("servei", serveiScsp != null ? serveiScsp.getCodi() + " - " + serveiScsp.getDescripcio() : "");
		if (procediment.getCodiSiaOrigen() != null) {
			accioParams.put("codiSiaOrigen", procediment.getCodiSiaOrigen());
		}
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		usuariHelper.init(auth.getName());
		if (!serveiHelper.isServeiPermesPerUsuari(
				entitat,
				procediment,
				serveiCodi)) {
			log.error("L'usuari no te accés al servei (usuari=" + auth.getName() + ")");
			throw new ServeiNotAllowedException();
		}
		Consulta conslt = null;
		String idPeticion = null;
		try {
			idPeticion = getScspHelper().generarIdPeticion(serveiCodi);
			conslt = Consulta.getBuilder(
							idPeticion,
							funcionariNom,
							funcionariNif,
							null,
							null,
							null,
							null,
							null,
							null,
							departamentNom,
							procedimentServei,
							null,
							null,
							null,
							true,
							true,
							null).
					build();
			conslt.updateJustificantGestionatPerAplicacio(primeraSolicitud.isJustificantGestionatPerAplicacio());
			conslt.updateEstat(EstatTipus.Pendent);
			List<Solicitud> solicitudsEnviar = new ArrayList<Solicitud>();
			for (RecobrimentSolicitudDto solicitud: solicituds) {
				Solicitud solicitudEnviar = peticioScspHelper.convertirEnSolicitud(
						entitat,
						procediment,
						serveiCodi,
						funcionariNom,
						funcionariNif,
						solicitud.getTitularDocumentTipus(),
						solicitud.getTitularDocumentNum(),
						solicitud.getTitularNom(),
						solicitud.getTitularLlinatge1(),
						solicitud.getTitularLlinatge2(),
						solicitud.getTitularNomComplet(),
						solicitud.getFinalitat(),
						solicitud.getConsentiment(),
						departamentNom,
						solicitud.getUnitatTramitadoraCodi(),
						solicitud.getExpedientId(),
						solicitud.getDadesEspecifiques(),
						procedimentServei,
						getScspHelper());
				solicitudsEnviar.add(solicitudEnviar);
			}
			LoggerHelper.getInstance().info("Solicitud generada. idPeticio (" + idPeticion + ")", log, LoggerHelper.LoggingTipus.CONS_REC_MULT.name(), serveiCodi);
			ResultatEnviamentPeticio resultat = peticioScspHelper.enviarPeticioScsp(
					conslt,
					solicitudsEnviar,
					false,
					conslt.isRecobriment(),
					getScspHelper());
			LoggerHelper.getInstance().info("Consulta realitzada. Estat del resultat: " + resultat.getEstatCodi() + ". idPeticio (" + idPeticion + ")", log, LoggerHelper.LoggingTipus.CONS_REC_MULT.name(), serveiCodi);
			peticioScspHelper.updateEstatConsulta(conslt, resultat, accioParams);
			LoggerHelper.getInstance().info("Consulta actualitzat estat (idPeticio: " + idPeticion + ")", log, LoggerHelper.LoggingTipus.CONS_REC_MULT.name(), serveiCodi);
			if (resultat.isError()) {
				integracioHelper.addAccioError(
						idPeticion,
						IntegracioHelper.INTCODI_SERVEIS_SCSP,
						accioDescripcio,
						accioParams,
						IntegracioAccioTipusEnumDto.ENVIAMENT,
						System.currentTimeMillis() - t0,
						"[" + resultat.getErrorCodi() + "] " + resultat.getErrorDescripcio(),
						(Throwable)null,
						IntegracioHelper.codiEntitat(entitat));
			} else {
				integracioHelper.addAccioOk(
						idPeticion,
						IntegracioHelper.INTCODI_SERVEIS_SCSP,
						accioDescripcio,
						accioParams,
						IntegracioAccioTipusEnumDto.ENVIAMENT,
						System.currentTimeMillis() - t0,
						IntegracioHelper.codiEntitat(entitat));
			}
			Consulta saved = consultaRepository.save(conslt);
			LoggerHelper.getInstance().info("Consulta guardada. idPeticio (" + idPeticion + ")", log, LoggerHelper.LoggingTipus.CONS_REC_MULT.name(), serveiCodi);
			consultaHelper.propagaCreacioConsulta(saved);
			LoggerHelper.getInstance().info("Consulta propagada. idPeticio (" + idPeticion + ")", log, LoggerHelper.LoggingTipus.CONS_REC_MULT.name(), serveiCodi);
			int solicitudIndex = 0;
			for (RecobrimentSolicitudDto solicitud: solicituds) {
				String titularDocumentTipus = null;
				if (solicitud.getTitularDocumentTipus() != null)
					titularDocumentTipus = solicitud.getTitularDocumentTipus().toString();
				Consulta cs = Consulta.getBuilder(
								idPeticion,
								funcionariNom,
								funcionariNif,
								titularDocumentTipus,
								solicitud.getTitularDocumentNum(),
								solicitud.getTitularNom(),
								solicitud.getTitularLlinatge1(),
								solicitud.getTitularLlinatge2(),
								solicitud.getTitularNomComplet(),
								departamentNom,
								procedimentServei,
								solicitud.getFinalitat(),
								solicitud.getConsentiment(),
								solicitud.getExpedientId(),
								true,
								false,
								conslt).
						build();
				cs.updateJustificantGestionatPerAplicacio(solicitud.isJustificantGestionatPerAplicacio());
				cs.updateScspSolicitudId(resultat.getIdsSolicituds()[solicitudIndex++]);
				peticioScspHelper.updateEstatConsulta(cs, resultat, null);
				consultaRepository.save(cs);
				consultaHelper.propagaCreacioConsulta(cs);
				LoggerHelper.getInstance().info("Consulta individual propagada (idPeticio: " + cs.getId() + ")", log, LoggerHelper.LoggingTipus.CONS_REC_MULT.name(), serveiCodi);
			}
			ConsultaDto resposta = dtoMappingHelper.getMapperFacade().map(
					saved,
					ConsultaDto.class);
			// Si la petició ha produit un error ompl els camps per permetre
			// al recobriment generar el missatge amb informació de l'error.
			if (resultat.isError()) {
				resposta.setRespostaEstadoCodigo(resultat.getErrorCodi());
				resposta.setRespostaEstadoError(resultat.getErrorDescripcio());
			} else {
				ConfirmacionPeticion confirmacionPeticion = resultat.getConfirmacionPeticion();
				RespostaAtributsDto respostaAtributs = new RespostaAtributsDto();
				if (confirmacionPeticion != null && confirmacionPeticion.getAtributos() != null) {
					if (confirmacionPeticion.getAtributos().getEstado() != null) {
						respostaAtributs.setEstatCodi(confirmacionPeticion.getAtributos().getEstado().getCodigoEstado());
						respostaAtributs.setEstatCodiSecundari(confirmacionPeticion.getAtributos().getEstado().getCodigoEstadoSecundario());
						respostaAtributs.setEstatTempsEstimatResposta(confirmacionPeticion.getAtributos().getEstado().getTiempoEstimadoRespuesta());
					}
					respostaAtributs.setPeticioId(confirmacionPeticion.getAtributos().getIdPeticion());
					respostaAtributs.setNumElements(String.valueOf(confirmacionPeticion.getAtributos().getNumElementos()));
					respostaAtributs.setTimestamp(confirmacionPeticion.getAtributos().getTimeStamp());
				}
				resposta.setRespostaAtributs(respostaAtributs);
			}
			return resposta;
		} catch (ConsultaScspException ex) {
			log.error("Error realitzant consulta múltiple via recobriment", ex);
			return processarConsultaScspException(ex, conslt, accioDescripcio, accioParams, t0);
		}
	}

	@Override
	public ArxiuDetallDto obtenirArxiuInfo(Long consultaId) {

		try {
			Consulta consulta = consultaRepository.findById(consultaId).orElse(null);
			if (consulta == null) {
				log.error("No s'ha trobat la consulta (id=" + consultaId + ")");
				throw new ConsultaNotFoundException();
			}
			ArxiuDetallDto arxiuDetall = new ArxiuDetallDto();
			boolean noMock = !"true".equalsIgnoreCase(System.getProperty("es.caib.pinbal.arxiu.document.consultar.mock"));
			es.caib.pluginsib.arxiu.api.Document arxiuDocument = noMock ? pluginHelper.arxiuDocumentConsultar(
					consulta.getScspPeticionId(),
					consulta.getArxiuDocumentUuid(),
					null,
					false,
					false) : pluginHelper.arxiuDocumentConsultarMock();
			arxiuDetall = ArxiuHelper.getArxiuDetall(arxiuDocument);
			return arxiuDetall;
		} catch (Exception ex) {
			log.error("Error consultat la informació del arxiu", ex);
			return new ArxiuDetallDto();
		}
	}

	@Override
	public JustificantDto obtenirJustificant(Long id, boolean isAdmin) throws ConsultaNotFoundException, JustificantGeneracioException {
		log.debug("Generant justificant per a la consulta (id=" + id + ")");

		Consulta consulta = consultaRepository.findById(id).orElse(null);
		if (consulta == null) {
			log.error("No s'ha trobat la consulta (id=" + id + ")");
			throw new ConsultaNotFoundException();
		}
		if (!isAdmin) {
			Authentication auth = SecurityContextHolder.getContext().getAuthentication();
			if (!auth.getName().equals(consulta.getCreatedBy().orElseThrow().getCodi())) {
				log.error("La consulta (id=" + id + ") no pertany a aquest usuari");
				throw new ConsultaNotFoundException();
			}
		}
		return obtenirJustificantComu(consulta, true, true);
	}

	@Override
	public JustificantDto obtenirJustificant(
			String idpeticion,
			String idsolicitud,
			boolean versioImprimible,
			boolean ambContingut) throws ConsultaNotFoundException, JustificantGeneracioException {
		log.debug("Generant justificant per a la consulta (" +
				"idpeticion=" + idpeticion + ", " +
				"idsolicitud=" + idsolicitud + ")");
		Consulta consulta = consultaRepository.findByScspPeticionIdAndScspSolicitudId(
				idpeticion,
				idsolicitud);
		if (consulta == null) {
			log.error("No s'ha trobat la consulta (idpeticion=" + idpeticion + ", idsolicitud=" + idsolicitud + ")");
			throw new ConsultaNotFoundException();
		}
		return obtenirJustificantComu(consulta, ambContingut, versioImprimible);
	}

	@Override
	public JustificantDto reintentarGeneracioJustificant(
			Long id,
			boolean descarregar,
			boolean isAdmin) throws ConsultaNotFoundException, JustificantGeneracioException {
		log.debug("Reintentant generació del justificant per a la consulta (id=" + id + ")");
		Consulta consulta = consultaRepository.findById(id).orElse(null);
		if (consulta == null) {
			log.error("No s'ha trobat la consulta (id=" + id + ")");
			throw new ConsultaNotFoundException();
		}
		if (!isAdmin) {
			Authentication auth = SecurityContextHolder.getContext().getAuthentication();
			if (!auth.getName().equals(consulta.getCreatedBy().orElseThrow().getCodi())) {
				log.error("La consulta (id=" + id + ") no pertany a aquest usuari");
				throw new ConsultaNotFoundException();
			}
		}
		return obtenirJustificantComu(consulta, descarregar, true);
	}

	@Transactional(rollbackFor = {ConsultaNotFoundException.class, JustificantGeneracioException.class})
	@Override
	public FitxerDto obtenirJustificantMultipleConcatenat(
			Long id) throws ConsultaNotFoundException, JustificantGeneracioException {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		log.debug("Generant justificant concatenat per a la consulta múltiple (id=" + id + ")");
		copiarPropertiesToDb();
		Consulta consulta = consultaRepository.findById(id).orElse(null);
		if (consulta == null) {
			log.debug("No s'ha trobat la consulta (id=" + id + ")");
			throw new ConsultaNotFoundException();
		}
		if (!isAdministrador(auth) && !auth.getName().equals(consulta.getCreatedBy().orElseThrow().getCodi())) {
			log.debug("La consulta (id=" + id + ") no pertany a aquest usuari");
			throw new ConsultaNotFoundException();
		}
		if (!consulta.isMultiple()) {
			log.debug("La consulta (id=" + id + ") no és múltiple");
			throw new ConsultaNotFoundException();
		}
		try {
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			Document pdfConcatenat = new Document();
			PdfCopy copy = new PdfCopy(pdfConcatenat, baos);
			pdfConcatenat.open();
			for (Consulta solicitud: consulta.getFills()) {
				FitxerDto fitxerJustificantGenerat = justificantHelperFactory.getJustificantHelper().generar(
						solicitud,
						getScspHelper());
				PdfReader pdfReader = new PdfReader(fitxerJustificantGenerat.getContingut());
				for (int pagina = 1; pagina <= pdfReader.getNumberOfPages(); pagina++) {
					copy.addPage(
							copy.getImportedPage(pdfReader, pagina));
				}
			}
			pdfConcatenat.close();
			FitxerDto fitxer = new FitxerDto();
			fitxer.setNom("PBL_" + consulta.getScspPeticionId() + ".pdf");
			fitxer.setContingut(baos.toByteArray());
			return fitxer;
		} catch (Exception ex) {
			log.error("Error al generar justificant concatenat per a la consulta múltiple (id=" + id + ")", ex);
			throw new JustificantGeneracioException(ex.getMessage(), ex);
		}
	}

	@Transactional(rollbackFor = {ConsultaNotFoundException.class, JustificantGeneracioException.class})
	@Override
	public FitxerDto obtenirJustificantMultipleZip(
			Long id) throws ConsultaNotFoundException, JustificantGeneracioException {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		log.debug("Generant justificant ZIP per a la consulta múltiple (id=" + id + ")");
		copiarPropertiesToDb();
		Consulta consulta = consultaRepository.findById(id).orElse(null);
		if (consulta == null) {
			log.debug("No s'ha trobat la consulta (id=" + id + ")");
			throw new ConsultaNotFoundException();
		}
		if (!isAdministrador(auth) && !auth.getName().equals(consulta.getCreatedBy().orElseThrow().getCodi())) {
			log.debug("La consulta (id=" + id + ") no pertany a aquest usuari");
			throw new ConsultaNotFoundException();
		}
		if (!consulta.isMultiple()) {
			log.debug("La consulta (id=" + id + ") no és múltiple");
			throw new ConsultaNotFoundException();
		}
		try {
			ByteArrayOutputStream baos = new ByteArrayOutputStream();
			ZipOutputStream zos = new ZipOutputStream(baos);
			for (Consulta solicitud: consulta.getFills()) {
				FitxerDto fitxerJustificantGenerat = justificantHelperFactory.getJustificantHelper().generar(
						solicitud,
						getScspHelper());
				ZipEntry zipEntry = new ZipEntry(fitxerJustificantGenerat.getNom());
				zos.putNextEntry(zipEntry);
				zos.write(fitxerJustificantGenerat.getContingut());
				zos.closeEntry();
			}
			zos.close();
			FitxerDto fitxer = new FitxerDto();
			fitxer.setNom("PBL_" + consulta.getScspPeticionId() + ".zip");
			fitxer.setContingut(baos.toByteArray());
			return fitxer;
		} catch (Exception ex) {
			log.error("Error al generar justificant ZIP per a la consulta múltiple (id=" + id + ")", ex);
			throw new JustificantGeneracioException(ex.getMessage(), ex);
		}
	}

	@Transactional(readOnly = true)
	@Override
	public Page<ConsultaDto> findSimplesByFiltrePaginatPerDelegat(
			Long entitatId,
			ConsultaFiltreDto filtre,
			Pageable pageable) throws EntitatNotFoundException {

		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		log.debug("Cercant les consultes de delegat simples per a l'entitat (id=" + entitatId + ") i l'usuari (codi=" + auth.getName() + ")");
		Entitat entitat = entitatRepository.findById(entitatId).orElse(null);
		if (entitat == null) {
			log.debug("No s'ha trobat l'entitat (id=" + entitatId + ")");
			throw new EntitatNotFoundException();
		}
		copiarPropertiesToDb();
        return findByEntitatIUsuariFiltrePaginat(
                entitat,
                auth.getName(),
                filtre,
                pageable,
                false,
                true);
	}

	@Transactional(readOnly = true)
	@Override
	public Page<ConsultaDto> findMultiplesByFiltrePaginatPerDelegat(
			Long entitatId,
			ConsultaFiltreDto filtre,
			Pageable pageable) throws EntitatNotFoundException {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		log.debug("Cercant les consultes de delegat múltiples per a l'entitat (id=" + entitatId + ") i l'usuari (codi=" + auth.getName() + ")");
		Entitat entitat = entitatRepository.findById(entitatId).orElse(null);
		if (entitat == null) {
			log.debug("No s'ha trobat l'entitat (id=" + entitatId + ")");
			throw new EntitatNotFoundException();
		}
		copiarPropertiesToDb();
		return findByEntitatIUsuariFiltrePaginat(
				entitat,
				auth.getName(),
				filtre,
				pageable,
				true,
				true);
//				false,
//				false);
	}

	@Transactional(readOnly = true)
	@Override
	public Page<ConsultaDto> findByFiltrePaginatPerAuditor(
			Long entitatId,
			ConsultaFiltreDto filtre,
			Pageable pageable) throws EntitatNotFoundException {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		log.debug("Cercant les consultes d'auditor per a l'entitat (id=" + entitatId + ")");
		Entitat entitat = entitatRepository.findById(entitatId).orElse(null);
		if (entitat == null) {
			log.debug("No s'ha trobat l'entitat (id=" + entitatId + ")");
			throw new EntitatNotFoundException();
		}
		EntitatUsuari entitatUsuari = entitatUsuariRepository.findByEntitatIdAndUsuariCodi(
				entitat.getId(),
				auth.getName());
		if (entitatUsuari == null || !entitatUsuari.isAuditor()) {
			log.debug("Aquest usuari no té permisos per auditar l'entitat (id=" + entitatId + ", usuariCodi=" + auth.getName() + ")");
			throw new EntitatNotFoundException();
		}
		copiarPropertiesToDb();
		return findByEntitatIUsuariFiltrePaginat(
				entitat,
				null,
				filtre,
				pageable,
				filtre != null ? filtre.getMultiple() : Boolean.FALSE,
				true);
	}

	@Transactional(readOnly = true)
    @Override
    public List<ConsultaDto> findByFiltrePerAuditor(Long entitatId, ConsultaFiltreDto filtre) throws EntitatNotFoundException {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		log.debug("Cercant les consultes d'auditor per a l'entitat (id=" + entitatId + ")");
		Entitat entitat = entitatRepository.findById(entitatId).orElse(null);
		if (entitat == null) {
			log.debug("No s'ha trobat l'entitat (id=" + entitatId + ")");
			throw new EntitatNotFoundException();
		}
		EntitatUsuari entitatUsuari = entitatUsuariRepository.findByEntitatIdAndUsuariCodi(
				entitat.getId(),
				auth.getName());
		if (entitatUsuari == null || !entitatUsuari.isAuditor()) {
			log.debug("Aquest usuari no té permisos per auditar l'entitat (id=" + entitatId + ", usuariCodi=" + auth.getName() + ")");
			throw new EntitatNotFoundException();
		}

		Page<ConsultaDto> page = findByEntitatIUsuariFiltrePaginat(
				entitat,
				null,
				filtre,
				PageRequest.of(0, Integer.MAX_VALUE, Sort.by(new Sort.Order(Sort.Direction.DESC, "peticioId"))),
				filtre != null ? filtre.getMultiple() : Boolean.FALSE,
				true);

		return page.getContent();
    }

    @Transactional(readOnly = true)
	@Override
	public Page<ConsultaDto> findByFiltrePaginatPerSuperauditor(
			Long entitatId,
			ConsultaFiltreDto filtre,
			Pageable pageable) throws EntitatNotFoundException {
		log.debug("Cercant les consultes de superauditor per a l'entitat (id=" + entitatId + ")");
		Entitat entitat = entitatRepository.findById(entitatId).orElse(null);
		if (entitat == null) {
			log.debug("No s'ha trobat l'entitat (id=" + entitatId + ")");
			throw new EntitatNotFoundException();
		}
		copiarPropertiesToDb();
		// El llistat de superauditor (com el d'auditor) no té cap filtre a la interfície per triar si es
		// volen veure només les consultes múltiples, només les simples o totes: sempre s'han de mostrar
		// totes. "multiple" es llegeix igualment de filtre.getMultiple() (i no es fixa mai a "false") per
		// coherència amb findByFiltrePaginatPerAuditor: com que cap formulari envia aquest camp, sempre és
		// null i, per tant, mai filtra per aquest criteri.
		return findByEntitatIUsuariFiltrePaginat(
				entitat,
				null,
				filtre,
				pageable,
				filtre != null ? filtre.getMultiple() : Boolean.FALSE,
				true);
	}

	@Transactional(readOnly = true)
	@Override
	public Page<ConsultaDto> findByFiltrePaginatPerAdmin(
			ConsultaFiltreDto filtre,
			Pageable pageable) throws EntitatNotFoundException {
		log.debug("Cercant les consultes de administrador");
		return findByFiltrePaginatAdmin(
				filtre,
				pageable,
				false,
				false);
	}

	@Transactional(readOnly = true)
	@Override
	public List<DadesObertesRespostaConsulta> findByFiltrePerOpenData(
			String entitatCodi,
			Date dataInici,
			Date dataFi,
			String procedimentCodi,
			String serveiCodi) throws EntitatNotFoundException, ProcedimentNotFoundException {
		log.debug("Consultant informació per opendata (" +
				"entitatCodi=" + entitatCodi + ", " +
				"dataInici=" + dataInici + ", " +
				"dataFi" + dataFi + ", " +
				"procedimentCodi=" + procedimentCodi + ", " +
				"serveiCodi=" + serveiCodi + ")");

		boolean esNullEntitatCodi = isBlank(entitatCodi);
		boolean esNullProcedimentCodi = isBlank(procedimentCodi);
		boolean esNullServeiCodi = isBlank(serveiCodi);
		boolean isNullDataInici = dataInici == null;
		boolean isNullDataFi = dataFi == null;

		List<DadesObertesRespostaConsulta> resposta = dadesObertesConsultaRepository.findByOpendata(
				esNullEntitatCodi,
				entitatCodi,
				esNullProcedimentCodi,
				procedimentCodi,
				esNullServeiCodi,
				serveiCodi,
				isNullDataInici,
				dataInici,
				isNullDataFi,
				dataFi);
		return resposta;
	}

	@Override
	public DadesObertesResposta findByFiltrePerOpenDataV2(ConsultaOpenDataDto consultaOpenDataDto) throws EntitatNotFoundException, ProcedimentNotFoundException {
		log.debug("Consultant informació per opendata (" + consultaOpenDataDto + ")");
		DateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

		boolean esNullEntitatCodi = isBlank(consultaOpenDataDto.getEntitatCodi());
		String entitatCodi = consultaOpenDataDto.getEntitatCodi();
		boolean esNullProcedimentCodi = isBlank(consultaOpenDataDto.getProcedimentCodi());
		String procedimentCodi = consultaOpenDataDto.getProcedimentCodi();
		boolean esNullServeiCodi = isBlank(consultaOpenDataDto.getServeiCodi());
		String serveiCodi = consultaOpenDataDto.getServeiCodi();
		boolean isNullDataInici = consultaOpenDataDto.getDataInici() == null;
		Date dataInici = consultaOpenDataDto.getDataInici();
		boolean isNullDataFi = consultaOpenDataDto.getDataFi() == null;
		Date dataFi = consultaOpenDataDto.getDataFi();
		Pageable pageable = PageRequest.of(consultaOpenDataDto.getPagina(), consultaOpenDataDto.getMida());

		Integer numElements = dadesObertesConsultaRepository.countByOpendata(
				esNullEntitatCodi,
				entitatCodi,
				esNullProcedimentCodi,
				procedimentCodi,
				esNullServeiCodi,
				serveiCodi,
				isNullDataInici,
				dataInici,
				isNullDataFi,
				dataFi);

		Page<DadesObertesRespostaConsulta> dades = dadesObertesConsultaRepository.findByOpendata(
				esNullEntitatCodi,
				entitatCodi,
				esNullProcedimentCodi,
				procedimentCodi,
				esNullServeiCodi,
				serveiCodi,
				isNullDataInici,
				dataInici,
				isNullDataFi,
				dataFi,
				pageable);

		Integer totalPagines = (numElements.intValue() + consultaOpenDataDto.getMida() - 1)/consultaOpenDataDto.getMida();
		String nextUrl = null;
		if (totalPagines.intValue() > consultaOpenDataDto.getPagina().intValue() + 1) {
			nextUrl = consultaOpenDataDto.getAppPath() + "?historic=false";
			nextUrl += !isNullDataInici ? "&dataInici=" + sdf.format(dataInici) : "";
			nextUrl += !isNullDataFi ? "&dataFi=" + sdf.format(dataFi) : "";
			nextUrl += !esNullEntitatCodi ? "&entitatCodi=" + entitatCodi : "";
			nextUrl += !esNullProcedimentCodi ? "&procedimentCodi=" + procedimentCodi : "";
			nextUrl += !esNullServeiCodi ? "&serveiCodi=" + serveiCodi : "";
			nextUrl += "&pagina=" + (consultaOpenDataDto.getPagina() + 1);
			nextUrl += "&mida=" + consultaOpenDataDto.getMida();
		}

		return DadesObertesResposta.builder()
				.totalElements(numElements)
				.paginaActual(consultaOpenDataDto.getPagina() + 1)
				.totalPagines(totalPagines)
				.properaPagina(nextUrl)
				.dades(dades.getContent())
				.build();
	}

	private Procediment getProcediment(String procedimentCodi, Entitat entitat) throws ProcedimentNotFoundException {
		Procediment procediment = procedimentRepository.findByEntitatAndCodi(entitat, procedimentCodi);
		if (procediment == null) {
			log.debug("No s'ha trobat el procediment (codi=" + procedimentCodi + ")");
			throw new ProcedimentNotFoundException();
		}
		return procediment;
	}

	private Entitat getEntitat(String entitatCodi) throws EntitatNotFoundException {
		Entitat entitat = entitatRepository.findByCodi(entitatCodi);
		if (entitat == null) {
			log.debug("No s'ha trobat l'entitat (codi=" + entitatCodi + ")");
			throw new EntitatNotFoundException();
		}
		return entitat;
	}


	@Transactional(readOnly = true)
	@Override
	public ConsultaDto findOneDelegat(Long id) throws ConsultaNotFoundException, ScspException {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		log.debug("Cercant les dades de la consulta (id=" + id + ")");
		Consulta consulta = consultaRepository.findById(id).orElse(null);
		if (consulta == null) {
			log.debug("No s'ha trobat la consulta (id=" + id + ")");
			throw new ConsultaNotFoundException();
		}
		if (!auth.getName().equals(consulta.getCreatedBy().orElseThrow().getCodi())) {
			log.debug("La consulta (id=" + id + ") no pertany a aquest usuari");
			throw new ConsultaNotFoundException();
		}
		return toConsultaDto(
				null,
				consulta,
				true);
	}

	@Transactional(readOnly = true)
	@Override
	public ConsultaDto findOneAuditor(Long id) throws ConsultaNotFoundException, ScspException {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		log.debug("Cercant les dades de la consulta (id=" + id + ")");
		Consulta consulta = consultaRepository.findById(id).orElse(null);
		if (consulta == null) {
			log.debug("No s'ha trobat la consulta (id=" + id + ")");
			throw new ConsultaNotFoundException();
		}
		Entitat entitat = consulta.getProcedimentServei().getProcediment().getEntitat();
		EntitatUsuari entitatUsuari = entitatUsuariRepository.findByEntitatIdAndUsuariCodi(
				entitat.getId(),
				auth.getName());
		if (entitatUsuari == null || !entitatUsuari.isAuditor()) {
			log.debug("Aquest usuari no té permisos per auditar la consulta (id=" + id + ", usuariCodi=" + auth.getName() + ")");
			throw new ConsultaNotFoundException();
		}
		return toConsultaDto(
				null,
				consulta);
	}

	@Transactional(readOnly = true)
	@Override
	public ConsultaDto findOneSuperauditor(Long id) throws ConsultaNotFoundException, ScspException {
		log.debug("Cercant les dades de la consulta (id=" + id + ")");
		Consulta consulta = consultaRepository.findById(id).orElse(null);
		if (consulta == null) {
			log.debug("No s'ha trobat la consulta (id=" + id + ")");
			throw new ConsultaNotFoundException();
		}
		return toConsultaDto(
				null,
				consulta);
	}

	@Transactional(readOnly = true)
	@Override
	public ConsultaDto findOneAdmin(Long id) throws ConsultaNotFoundException, ScspException {
		log.debug("Cercant les dades de la consulta (id=" + id + ")");
		Consulta consulta = consultaRepository.findById(id).orElse(null);
		if (consulta == null) {
			log.debug("No s'ha trobat la consulta (id=" + id + ")");
			throw new ConsultaNotFoundException();
		}
		return toConsultaDto(
				null,
				consulta,
				true);
	}

	@Transactional(readOnly = true)
	@Override
	public List<ConsultaDto> findAmbPare(
			Long pareId) throws ConsultaNotFoundException, ScspException {
		log.debug("Cercant les consultes amb pare (pareId=" + pareId + ")");
		Consulta pare = consultaRepository.findById(pareId).orElse(null);
		if (pare == null) {
			log.debug("No s'ha trobat la consulta (id=" + pareId + ")");
			throw new ConsultaNotFoundException();
		}
		List<ConsultaDto> resposta = new ArrayList<ConsultaDto>();
		List<Consulta> filles = consultaRepository.findByPareOrderByScspSolicitudIdAsc(pare);
		for (Consulta filla: filles) {
			try {
				resposta.add(
						toConsultaDto(
								null,
								filla));
			} catch (ScspException ex) {
				// No s'ha pogut enriquir la sol·licitud amb les dades de l'SCSP (p.e. una
				// sol·licitud en estat d'error sense resposta ni token associat). No es vol
				// que un únic error faci desaparèixer tot el llistat de sol·licituds, així que
				// s'afegeix igualment amb les dades bàsiques disponibles.
				log.error("No s'han pogut obtenir totes les dades de la sol·licitud (id=" + filla.getId() + ") de la consulta múltiple (pareId=" + pareId + ")", ex);
				resposta.add(
						dtoMappingHelper.getMapperFacade().map(
								filla,
								ConsultaDto.class));
			}
		}
		return resposta;
	}

	@Transactional(readOnly = true)
	@Override
	public long countConsultesMultiplesProcessant(
			Long entitatId) throws EntitatNotFoundException {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		log.debug("Contant consultes múltiples pendents (entitatId=" + entitatId + ")");
		return consultaRepository.countByEstatAndCreatedByAndMultipleTrue(
				EstatTipus.Processant,
				usuariRepository.findById(auth.getName()).orElse(null));
	}

	@Transactional(readOnly = true)
	@Override
	public List<EstadisticaDto> findEstadistiquesByFiltre(EstadistiquesFiltreDto filtre) throws EntitatNotFoundException {
		log.debug("Consultant estadístiques per a l'entitat (id=" + filtre.getEntitatId() + ")");
		if (filtre.getEntitatId() != null) {
			Entitat entitat = entitatRepository.findById(filtre.getEntitatId()).orElse(null);
			if (entitat == null) {
				log.debug("No s'ha trobat l'entitat (id=" + filtre.getEntitatId() + ")");
				throw new EntitatNotFoundException();
			}
		}
		List<EstadisticaDto> resposta = new ArrayList<>();
		boolean ordreProcediment = EstadistiquesAgrupacioDto.PROCEDIMENT_SERVEI.equals(filtre.getAgrupacio());

		Date dataFi = filtre.getDataFi();
		if (filtre.getDataFi() == null) dataFi = ahir();
		ExplotTempsEntity tempsFinal = getExplotTempsEntity(dataFi);
		if (tempsFinal == null) {
			return resposta;
		}

		Map<EstadisticaKey, ExplotConsultaFets> fetsMap = new LinkedHashMap<>();
		List<ExplotConsultaFets> fetsAcumulatFinal = getFetsByFiltre(tempsFinal, filtre);

		if (fetsAcumulatFinal == null || fetsAcumulatFinal.isEmpty()) {
			return resposta;
		}

		// Els fets es consulten desglossats per usuari, però aquí es volen agregats per
		// entitat/procediment/servei, així que se sumen tots els usuaris d'un mateix registre.
		for (ExplotConsultaFets fet: fetsAcumulatFinal) {
			EstadisticaKey key = new EstadisticaKey(fet.getEntitatId(), fet.getProcedimentId(), fet.getServeiCodi());
			fetsMap.merge(key, fet, ExplotConsultaFets::plus);
		}

		if (filtre.getDataInici() != null) {
			ExplotTempsEntity tempsInicial = getExplotTempsEntity(filtre.getDataInici());
			List<ExplotConsultaFets> fetsAcumulatInicial = getFetsByFiltre(tempsInicial, filtre);

			if (fetsAcumulatInicial != null && !fetsAcumulatInicial.isEmpty()) {
				Map<EstadisticaKey, ExplotConsultaFets> fetsMapInicial = new LinkedHashMap<>();
				for (ExplotConsultaFets fet : fetsAcumulatInicial) {
					EstadisticaKey key = new EstadisticaKey(fet.getEntitatId(), fet.getProcedimentId(), fet.getServeiCodi());
					fetsMapInicial.merge(key, fet, ExplotConsultaFets::plus);
				}
				for (Map.Entry<EstadisticaKey, ExplotConsultaFets> entry : fetsMapInicial.entrySet()) {
					ExplotConsultaFets fetFinal = fetsMap.get(entry.getKey());
					if (fetFinal == null) {
						log.warn("No s'han trobat dades finals per a la clau " + entry.getKey() + " en calcular les estadístiques, s'ignoren les dades inicials");
						continue;
					}
					fetsMap.put(entry.getKey(), fetFinal.minus(entry.getValue()));
				}
			}

		}

		return toEstadistiquesDto(fetsMap, ordreProcediment, filtre.getEstat());

	}

	private ExplotTempsEntity getExplotTempsEntity(Date data) {
		if (data == null) {
			return null;
		}

		Date normalizedDate = this.data(data);
		ExplotTempsEntity temps = explotTempsRepository.findFirstByData(normalizedDate);
		if (temps == null && !normalizedDate.after(ahir())) {
			generarDadesExplotacioEnNovaTransaccio(normalizedDate);
			temps = explotTempsRepository.findFirstByData(normalizedDate);
		}
		return temps;
	}

	private List<ExplotConsultaFets> getFetsByFiltre(ExplotTempsEntity temps, EstadistiquesFiltreDto filtre) {
		if (temps == null) {
			return Collections.emptyList();
		}

		List<ExplotConsultaFets> fets = explotConsultaFetsRepository.findByFiltre(
				temps,
				filtre.getEntitatId() == null,
				filtre.getEntitatId(),
				filtre.getProcedimentId() == null,
				filtre.getProcedimentId(),
				filtre.getServeiCodi() == null || filtre.getServeiCodi().isEmpty(),
				filtre.getServeiCodi(),
				filtre.getUsuariCodi() == null,
				filtre.getUsuariCodi());

		return fets;
	}

	private void generarDadesExplotacioEnNovaTransaccio(final Date data) {
		TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
		transactionTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
		transactionTemplate.execute(new TransactionCallback<Void>() {
			@Override
			public Void doInTransaction(TransactionStatus status) {
				self.generarDadesExplotacio(data);
				return null;
			}
		});
	}

	private List<EstadisticaDto> toEstadistiquesDto(Map<EstadisticaKey, ExplotConsultaFets> fetsMap, final boolean ordreProcediment, es.caib.pinbal.logic.intf.dto.ConsultaDto.EstatTipus filtreEstat) {
		List<EstadisticaDto> resposta = new ArrayList<>();
		Map<Long, Procediment> procedimentsMap = new HashMap<>();
		Map<String, Servei> serveiMap = new HashMap<>();

        for (Map.Entry<EstadisticaKey, ExplotConsultaFets> entry : fetsMap.entrySet()) {
            EstadisticaKey key = entry.getKey();
            ExplotConsultaFets fet = entry.getValue();

			// Procediments
			Procediment procediment = procedimentsMap.get(key.getProcedimentId());
			if (procediment == null) {
				procediment = procedimentRepository.findById(key.getProcedimentId()).orElse(null);
				procedimentsMap.put(key.getProcedimentId(), procediment);
			}
			if (procediment == null) continue;

			// Serveis
			Servei servei = serveiMap.get(key.getServeiCodi());
			if (servei == null) {
				servei = getServeiByCodi(key.getServeiCodi());
				serveiMap.put(key.getServeiCodi(), servei);
			}
			if (servei == null) continue;

			// Filtre per estat
			boolean filtrarOk = filtreEstat != null && !es.caib.pinbal.logic.intf.dto.ConsultaDto.EstatTipus.Tramitada.equals(filtreEstat);
			boolean filtrarError = filtreEstat != null && !es.caib.pinbal.logic.intf.dto.ConsultaDto.EstatTipus.Error.equals(filtreEstat);

            EstadisticaDto dto = EstadisticaDto.builder()
					.procedimentId(key.getProcedimentId())
					.procedimentNom(procediment.getNom())
					.procedimentCodi(procediment.getCodi())
					.procedimentDepartament(procediment.getDepartament())
					.serveiCodi(key.getServeiCodi())
					.serveiNom(servei.getDescripcio())
					.numRecobrimentOk(filtrarOk ? 0 : fet.getRecOk() + fet.getRecMassOk())
					.numRecobrimentError(filtrarError ? 0 : fet.getRecError() + fet.getRecMassError())
					.numWebUIOk(filtrarOk ? 0 : fet.getWebOk() + fet.getWebMassOk())
					.numWebUIError(filtrarError ? 0 : fet.getWebError() + fet.getWebMassError())
					.build();
            resposta.add(dto);
        }

		Collections.sort(resposta, new Comparator<EstadisticaDto>() {
			@Override
			public int compare(EstadisticaDto o1, EstadisticaDto o2) {
				if (ordreProcediment) {
					int res = o1.getProcedimentNom().compareTo(o2.getProcedimentNom());
					if (res != 0) return res;

					return o1.getServeiNom().compareTo(o2.getServeiNom());
				} else {
					int res = o1.getServeiNom().compareTo(o2.getServeiNom());
					if (res != 0) return res;

					return o1.getProcedimentNom().compareTo(o2.getProcedimentNom());
				}
			}
		});

		// Sumatoris
		EstadisticaDto estadisticaActual = null;
		for (EstadisticaDto estadistica: resposta) {
			boolean coincideixProcediment = estadisticaActual != null && estadisticaActual.getProcedimentId().equals(estadistica.getProcedimentId());
			boolean coincideixServei = estadisticaActual != null && estadisticaActual.getServeiCodi().equals(estadistica.getServeiCodi());
			if (estadisticaActual == null || (ordreProcediment && !coincideixProcediment) || (!ordreProcediment && !coincideixServei)) {
				estadisticaActual = estadistica;
				estadisticaActual.setConteSumatori(true);
			}
			estadisticaActual.setSumatoriNumRegistres(
					estadisticaActual.getSumatoriNumRegistres() + 1);
			estadisticaActual.setSumatoriNumRecobrimentOk(
					estadisticaActual.getSumatoriNumRecobrimentOk() + estadistica.getNumRecobrimentOk());
			estadisticaActual.setSumatoriNumRecobrimentError(
					estadisticaActual.getSumatoriNumRecobrimentError() + estadistica.getNumRecobrimentError());
			estadisticaActual.setSumatoriNumWebUIOk(
					estadisticaActual.getSumatoriNumWebUIOk() + estadistica.getNumWebUIOk());
			estadisticaActual.setSumatoriNumWebUIError(
					estadisticaActual.getSumatoriNumWebUIError() + estadistica.getNumWebUIError());
		}
		return resposta;
	}

	private Servei getServeiByCodi(String serveiCodi) {
		List<Servei> serveis = serveiRepository.findByCode(serveiCodi);
		if (serveis.size() == 0) {
			log.debug("No s'ha trobat el servicio (codi=" + serveiCodi + ")");
			return null;
		}
		return serveis.get(0);
	}

	@Transactional(readOnly = true)
	@Override
	public Map<EntitatDto, List<EstadisticaDto>> findEstadistiquesGlobalsByFiltre(
			EstadistiquesFiltreDto filtre) {
		log.debug("Consultant estadístiques globals");
		Map<EntitatDto, List<EstadisticaDto>> resposta = new HashMap<EntitatDto, List<EstadisticaDto>>();
		List<Object[]> resultats = consultaRepository.countByEntitat(
				filtre.getUsuariCodi() == null,
				(filtre.getUsuariCodi() != null) ? usuariRepository.findById(filtre.getUsuariCodi()).orElse(null) : null,
				filtre.getProcedimentId() == null,
				filtre.getProcedimentId(),
				filtre.getServeiCodi() == null || filtre.getServeiCodi().isEmpty(),
				filtre.getServeiCodi(),
				filtre.getEstat() == null,
				(filtre.getEstat() != null) ? EstatTipus.valueOf(filtre.getEstat().toString()) : null,
				filtre.getDataInici() == null,
				filtre.getDataInici(),
				filtre.getDataFi() == null,
				configurarDataFiPerFiltre(filtre.getDataFi()));
		// Omple les estadístiques per cada entitat
		for (Object[] resultat: resultats) {
			Long entitatId = (Long)resultat[0];
			Long numConsultes = (Long)resultat[1];
			if (numConsultes > 0) {
				filtre.setEntitatId(entitatId);
				try {
					resposta.put(
							dtoMappingHelper.getMapperFacade().map(
									entitatRepository.findById(entitatId).orElse(null),
									EntitatDto.class),
							findEstadistiquesByFiltre(filtre));
				} catch (EntitatNotFoundException ex) {
					// És impossible però ho traurem pel log
					log.error("No s'ha trobat l'entitat (entitatId=" + entitatId + ")", ex);
				}
			}
		}
		// Omple l'estadística global
		filtre.setEntitatId(null);
		try {
			resposta.put(
					null,
					findEstadistiquesByFiltre(filtre));
		} catch (EntitatNotFoundException ex) {
			// És impossible però ho traurem pel log
			log.error("No s'ha trobat l'entitat (entitatId=null)", ex);
		}
		return resposta;
	}

	@Transactional(readOnly = true)
	@Override
	public List<CarregaDto> findEstadistiquesCarrega() {
		log.debug("Consultant estadístiques de càrrega");
		return peticioScspEstadistiquesHelper.consultaEstadistiques();
	}

	@Transactional(readOnly = true)
	@Override
	public List<Long> auditoriaGenerarAuditor(
			Long entitatId,
			Date dataInici,
			Date dataFi,
			int numConsultes) throws EntitatNotFoundException {
		log.debug("Generant auditoria per auditor (" +
				"entitatId=" + entitatId + "," +
				"dataInici=" + dataInici + "," +
				"dataFi=" + dataFi + "," +
				"numConsultes=" + numConsultes + ")");
		Entitat entitat = entitatRepository.findById(entitatId).orElse(null);
		if (entitat == null) {
			log.debug("No s'ha trobat l'entitat (id=" + entitatId + ")");
			throw new EntitatNotFoundException();
		}
		List<Consulta> consultes = consultaRepository.findByEntitatAndDataIniciAndDataFi(
				entitat,
				dataInici,
				dataFi);
		List<Long> resposta = new ArrayList<Long>();
		if (consultes.size() > numConsultes) {
			int[] indexos = getRandomIndexesFromList(
					consultes,
					numConsultes);
			for (int index: indexos) {
				resposta.add(consultes.get(index).getId());
			}
		} else {
			for (Consulta consulta: consultes)
				resposta.add(consulta.getId());
		}
		return resposta;
	}

	@Transactional(readOnly = true)
	@Override
	public List<ConsultaDto> auditoriaConsultarAuditor(
			Long entitatId,
			List<Long> consultaIds) throws EntitatNotFoundException, ScspException {
		log.debug("Consultant auditoria per auditor (" +
				"entitatId=" + entitatId + "," +
				"consultaIds=" + consultaIds + ")");
		Entitat entitat = entitatRepository.findById(entitatId).orElse(null);
		if (entitat == null) {
			log.debug("No s'ha trobat l'entitat (id=" + entitatId + ")");
			throw new EntitatNotFoundException();
		}
		List<Consulta> consultes = consultaRepository.findByEntitatAndIds(
				entitat,
				consultaIds);
		List<ConsultaDto> resposta = new ArrayList<ConsultaDto>();
		for (Consulta consulta: consultes)
			resposta.add(toConsultaDto(entitatId, consulta));
		return resposta;
	}

	@Transactional(readOnly = true)
	@Override
	public List<Long> auditoriaGenerarSuperauditor(
			Date dataInici,
			Date dataFi,
			int numEntitats,
			int numConsultes) {
		log.debug("Generant auditoria per superauditor (" +
				"dataInici=" + dataInici + "," +
				"dataFi=" + dataFi + "," +
				"numConsultes=" + numConsultes + "," +
				"numEntitats=" + numEntitats + ")");
		List<Entitat> entitats = entitatRepository.findAll();
		// Filtra les entitats sense cap consulta
		List<Object[]> entitatCounts = consultaRepository.countByEntitat(
				true,
				null,
				true,
				null,
				true,
				null,
				true,
				null,
				false,
				dataInici,
				false,
				dataFi);
		Iterator<Entitat> itEntitats = entitats.iterator();
		while (itEntitats.hasNext()) {
			Entitat entitat = itEntitats.next();
			boolean trobada = false;
			for (Object[] count: entitatCounts) {
				Long entitatId = (Long)count[0];
				if (entitat.getId().equals(entitatId)) {
					trobada = true;
					break;
				}
			}
			if (!trobada)
				itEntitats.remove();
		}
		// Selecciona numEntitats d'entre les disponibles
		List<Long> seleccioEntitats = new ArrayList<Long>();
		if (entitats.size() > numEntitats) {
			int[] indexos = getRandomIndexesFromList(
					entitats,
					numEntitats);
			for (int index: indexos) {
				seleccioEntitats.add(entitats.get(index).getId());
			}
			itEntitats = entitats.iterator();
			while (itEntitats.hasNext()) {
				Entitat entitat = itEntitats.next();
				if (!seleccioEntitats.contains(entitat.getId()))
					itEntitats.remove();
			}
		}
		// Genera l'auditoria per a cada entitat
		List<Long> resposta = new ArrayList<Long>();
		for (Entitat entitat: entitats) {
			try {
				List<Long> auditoria = auditoriaGenerarAuditor(
						entitat.getId(),
						dataInici,
						dataFi,
						numConsultes);
				resposta.addAll(auditoria);
			} catch (EntitatNotFoundException e) {
				log.error("No s'ha trobat l'entitat (id=" + entitat.getId() + ")");
			}
		}
		return resposta;
	}

	@Transactional(readOnly = true)
	@Override
	public Map<EntitatDto, List<ConsultaDto>> auditoriaConsultarSuperauditor(
			List<Long> consultaIds) throws ScspException {
		log.debug("Consultant auditoria per superauditor (" +
				"consultaIds=" + consultaIds + ")");
		List<Object[]> consultes = consultaRepository.findByIds(consultaIds);
		Map<EntitatDto, List<ConsultaDto>> resposta = new HashMap<EntitatDto, List<ConsultaDto>>();
		List<ConsultaDto> consultesEntitat = null;
		EntitatDto entitatActual = null;
		for (Object[] consulta: consultes) {
			Consulta c = (Consulta)consulta[0];
			Long entitatId = (Long)consulta[1];
			if (entitatActual == null || !entitatActual.getId().equals(entitatId)) {
				entitatActual = dtoMappingHelper.getMapperFacade().map(
						entitatRepository.findById(entitatId).orElseThrow(),
						EntitatDto.class);
				consultesEntitat = new ArrayList<ConsultaDto>();
				resposta.put(entitatActual, consultesEntitat);
			}
			consultesEntitat.add(toConsultaDto(entitatId, c));
		}
		return resposta;
	}

	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	@Override
	public void autoRevisarEstatPeticionsMultiplesPendents() {
		log.debug("Iniciant revisió automàtica dels estats de les peticions múltiples pendents de forma automàtica");
		long t0 = System.currentTimeMillis();
		List<Object[]> pendents;	// [ConsultaId, peticioId]
		try {
			pendents = consultaRepository.findIdsAndScspPeticionIdsByEstatAndMultipleOrderByIdAsc(EstatTipus.Processant, true);
		} catch (RuntimeException ex) {
			log.error("No s'ha pogut obtenir el llistat de peticions múltiples pendents", ex);
			return;
		}
		for (Object[] pendent: pendents) {
			Long consultaId = (Long) pendent[0];
			String scspPeticionId = (String) pendent[1];
			try {
				revisarEstatPeticioMultiplePendentAmbReintent(consultaId, scspPeticionId);
			} catch (Exception ex) {
				if (isRecoverableConnectionException(ex)) {
					log.warn("No s'ha pogut obtenir l'estat de la consulta SCSP per un error recuperable de connexió (id=" + consultaId + ", peticionId=" + scspPeticionId + "): " + getRootCauseMessage(ex));
					log.debug("Detall de l'error recuperable obtenint l'estat de la consulta SCSP (id=" + consultaId + ", peticionId=" + scspPeticionId + ")", ex);
				} else {
					log.error("No s'ha pogut obtenir l'estat de la consulta SCSP (id=" + consultaId + ", peticionId=" + scspPeticionId + ")", ex);
				}
			}
		}
		log.debug("Finalitzada revisió automàtica dels estats de les peticions múltiples pendents (" + (System.currentTimeMillis() - t0) + "ms)");
	}

	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	@Override
	public void recuperarRespostaConsultaMultiple(
			Long consultaId) throws ConsultaNotFoundException, ConsultaScspException {
		Consulta consulta = consultaRepository.findById(consultaId).orElse(null);
		if (consulta == null || !consulta.isMultiple()) {
			log.error("No s'ha trobat la consulta múltiple per recuperar la resposta (id=" + consultaId + ")");
			throw new ConsultaNotFoundException();
		}
		LoggerHelper.getInstance().info("Recuperant manualment la resposta d'una consulta múltiple (consultaId=" + consultaId + ")", log, LoggerHelper.LoggingTipus.CONS_MULT.name(), consulta.getServeiCodi());
		// El delegat no és un rol global: cal comprovar que la consulta pertany a l'usuari (llevat que
		// sigui administrador). Sense aquesta comprovació qualsevol usuari autenticat podria recuperar la
		// resposta de qualsevol consulta múltiple pel seu id.
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		boolean isAdmin = auth != null && auth.getAuthorities() != null && auth.getAuthorities().stream()
				.anyMatch(a -> "PBL_ADMIN".equals(a.getAuthority()));
		if (!isAdmin && (auth == null || !auth.getName().equals(consulta.getCreatedBy().orElseThrow().getCodi()))) {
			log.error("La consulta múltiple (id=" + consultaId + ") no pertany a aquest usuari");
			throw new ConsultaNotFoundException();
		}
		if (!EstatTipus.Processant.equals(consulta.getEstat())) {
			log.debug("No es recupera manualment la resposta de la consulta múltiple perquè no està en estat processant (id=" + consultaId + ", peticionId=" + consulta.getScspPeticionId() + ")");
			return;
		}
		String scspPeticionId = consulta.getScspPeticionId();
		try {
			getPollingTask().processarPeticio(scspPeticionId);
			revisarEstatPeticioMultiplePendentAmbReintent(consultaId, scspPeticionId);
		} catch (Exception ex) {
			log.error("No s'ha pogut recuperar manualment la resposta de la consulta múltiple (id=" + consultaId + ", peticionId=" + scspPeticionId + ")", ex);
			throw new ConsultaScspEstatException(scspPeticionId, ex);
		}
	}

	private void revisarEstatPeticioMultiplePendentAmbReintent(
			Long consultaId,
			String scspPeticionId) throws Exception {
		int intent = 1;
		while (true) {
			try {
				revisarEstatPeticioMultiplePendentEnNovaTransaccio(consultaId);
				return;
			} catch (Exception ex) {
				if (!isRecoverableConnectionException(ex) || intent >= REVISIO_ESTAT_PETICIO_MAX_INTENTS) {
					throw ex;
				}
				log.warn("Error recuperable de connexió obtenint l'estat de la consulta SCSP (id=" + consultaId + ", peticionId=" + scspPeticionId + "). Reintent " + (intent + 1) + "/" + REVISIO_ESTAT_PETICIO_MAX_INTENTS + ": " + getRootCauseMessage(ex));
				log.debug("Detall de l'error recuperable obtenint l'estat de la consulta SCSP (id=" + consultaId + ", peticionId=" + scspPeticionId + ")", ex);
				sleepBeforeRetry();
				intent++;
			}
		}
	}

	private void revisarEstatPeticioMultiplePendentEnNovaTransaccio(final Long consultaId) throws es.scsp.common.exceptions.ScspException {
		TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
		transactionTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
		try {
			transactionTemplate.execute(new TransactionCallbackWithoutResult() {
				protected void doInTransactionWithoutResult(TransactionStatus status) {
					try {
						revisarEstatPeticioMultiplePendent(consultaId);
					} catch (RuntimeException ex) {
						status.setRollbackOnly();
						throw ex;
					} catch (es.scsp.common.exceptions.ScspException ex) {
						status.setRollbackOnly();
						throw new RevisioEstatPeticioException(ex);
					}
				}
			});
		} catch (RevisioEstatPeticioException ex) {
			throw (es.scsp.common.exceptions.ScspException) ex.getCause();
		}
	}

	private void revisarEstatPeticioMultiplePendent(Long consultaId) throws es.scsp.common.exceptions.ScspException {
		Consulta pendent = consultaRepository.findById(consultaId).orElse(null);
		if (pendent == null) {
			log.debug("No s'ha revisat l'estat de la consulta múltiple pendent perquè ja no existeix (id=" + consultaId + ")");
			return;
		}
		if (!EstatTipus.Processant.equals(pendent.getEstat()) || !pendent.isMultiple()) {
			log.debug("No s'ha revisat l'estat de la consulta múltiple pendent perquè ja no està pendent (id=" + consultaId + ", peticionId=" + pendent.getScspPeticionId() + ")");
			return;
		}
		ResultatEnviamentPeticio resultat = getScspHelper().recuperarResultatEnviamentPeticio(pendent.getScspPeticionId());
		peticioScspHelper.updateEstatConsulta(pendent, resultat, null);
		consultaRepository.saveAndFlush(pendent);
		for (Consulta fill: pendent.getFills()) {
			peticioScspHelper.updateEstatConsulta(fill, resultat, null);
			consultaRepository.saveAndFlush(fill);
		}
		if (EstatTipus.Tramitada.equals(pendent.getEstat())) {
			log.info(
					"Actualitzat l'estat de la consulta múltiple a TRAMITADA (" +
							"id=" + pendent.getId() + ", " +
							"scspPeticionId=" + pendent.getScspPeticionId() + ", " +
							"scspSolicitudId=" + pendent.getScspSolicitudId() + ", " +
							"arxiuExpedientUuid=" + pendent.getArxiuExpedientUuid() + ")");
		}
	}

	private boolean isRecoverableConnectionException(Throwable ex) {
		Throwable cause = ex;
		while (cause != null) {
			if (cause instanceof JDBCConnectionException ||
					cause instanceof SQLRecoverableException ||
					cause instanceof SQLTransientConnectionException ||
					cause instanceof CannotCreateTransactionException ||
					cause instanceof CannotGetJdbcConnectionException ||
					cause instanceof DataAccessResourceFailureException) {
				return true;
			}
			String message = cause.getMessage();
			if (message != null) {
				String normalizedMessage = message.toLowerCase(Locale.ROOT);
				if (normalizedMessage.contains("conexión cerrada") ||
						normalizedMessage.contains("closed connection") ||
						normalizedMessage.contains("connection is closed")) {
					return true;
				}
			}
			cause = cause.getCause();
		}
		return false;
	}

	private String getRootCauseMessage(Throwable ex) {
		Throwable cause = ex;
		while (cause.getCause() != null) {
			cause = cause.getCause();
		}
		return cause.getClass().getSimpleName() + ": " + cause.getMessage();
	}

	private void sleepBeforeRetry() {
		try {
			Thread.sleep(REVISIO_ESTAT_PETICIO_RETRY_DELAY_MS);
		} catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
		}
	}

	private static class RevisioEstatPeticioException extends RuntimeException {
		private static final long serialVersionUID = -1785215394461489778L;

		RevisioEstatPeticioException(Throwable cause) {
			super(cause);
		}
	}

	@Override
	public void autoGenerarJustificantsPendents() {
		log.debug("Iniciant generació automàtica dels justificants pendents");
		long t0 = System.currentTimeMillis();
		List<Consulta> pendents;
		if (configHelper.getConfigAsBoolean("es.caib.pinbal.justificant.recobriment.generar", true)) {
			pendents = consultaRepository.findByEstatAndJustificantEstatAndMultipleFalseAndArxiuExpedientTancatFalseOrderByIdAsc(
					EstatTipus.Tramitada,
					JustificantEstat.PENDENT);
		} else {
			pendents = consultaRepository.findByEstatAndJustificantEstatAndMultipleFalseAndArxiuExpedientTancatFalseAndRecobrimentFalseOrderByIdAsc(
					EstatTipus.Tramitada,
					JustificantEstat.PENDENT);
		}
		for (Consulta pendent: pendents) {
			try {
				obtenirJustificantComu(pendent, false, false);
			} catch (JustificantGeneracioException ex) {
				log.error(
						"Error al generar automàticament el justificant per la consulta (" +
								"id=" + pendent.getId() + ", " +
								"scspPeticionId=" + pendent.getScspPeticionId() + ", " +
								"scspSolicitudId=" + pendent.getScspSolicitudId() + ")",
						ex);
			}
		}
		log.debug("Finalitzada generació automàtica dels justificants pendents (" + (System.currentTimeMillis() - t0) + "ms)");
	}

	@Override
	public void autoTancarExpedientsPendents() {
		log.debug("Iniciant tancament automàtic dels expedients pendents");
		long t0 = System.currentTimeMillis();
		List<Consulta> pendents = consultaRepository.findByEstatAndJustificantEstatAndMultipleFalseAndArxiuExpedientTancatFalseOrderByIdAsc(
				EstatTipus.Tramitada,
				JustificantEstat.OK);
		for (final Consulta pendent: pendents) {
			boolean esPotTancar = false;
			final Consulta pare = pendent.getPare();
			if (pare == null) {
				// Consultes simples
				esPotTancar = pendent.isCustodiat();
			} else {
				// Consultes múltiples
				int fillsTotals = consultaRepository.countByPare(pendent);
				int fillsCustodiats = consultaRepository.countByPareAndCustodiat(pendent, true);
				esPotTancar = fillsTotals == fillsCustodiats;
			}
			if (esPotTancar && pluginHelper.isPluginArxiuActiu()) {
				TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
				transactionTemplate.execute(new TransactionCallback<JustificantGeneracioException>() {
					@Override
					public JustificantGeneracioException doInTransaction(TransactionStatus status) {
						try {
							Expedient expedient = pluginHelper.arxiuExpedientConsultar(pendent.getScspPeticionId(), pendent.getArxiuExpedientUuid());
							if (!expedient.getMetadades().getEstat().equals(ExpedientEstat.TANCAT)) {
								pluginHelper.arxiuExpedientTancar(pendent.getScspPeticionId(), pendent.getArxiuExpedientUuid());
							}
							if (pare == null) {
								pendent.updateArxiuExpedientTancat(true);
								consultaRepository.saveAndFlush(pendent);
							} else {
								for (Consulta fill: pare.getFills()) {
									fill.updateArxiuExpedientTancat(true);
									consultaRepository.saveAndFlush(fill);
								}
							}
						} catch (SistemaExternException ex) {
							log.error(
									"Error al tancar l'expedient per la consulta (" +
											"id=" + pendent.getId() + ", " +
											"scspPeticionId=" + pendent.getScspPeticionId() + ", " +
											"scspSolicitudId=" + pendent.getScspSolicitudId() + ", " +
											"arxiuExpedientUuid=" + pendent.getArxiuExpedientUuid() + ")",
									ex);
						}
						log.info(
								"Tancat expedient de l'arxiu relacionat amb la consulta (" +
										"id=" + pendent.getId() + ", " +
										"scspPeticionId=" + pendent.getScspPeticionId() + ", " +
										"arxiuExpedientUuid=" + pendent.getArxiuExpedientUuid() + ")");
						return null;
					}
				});
			}
		}
		log.debug("Finalitzat el tancament automàtic dels expedients pendents (" + (System.currentTimeMillis() - t0) + "ms)");
	}

	@Transactional
	@Override
	public void autoEnviarPeticionsPendents() {
		log.debug("Iniciant enviament automàtic de les peticions pendents");
		long t0 = System.currentTimeMillis();
		List<Consulta> pendents = consultaRepository.findByEstatAndMultipleAndConsentimentNotNullOrderByIdAsc(EstatTipus.Pendent, false);
		int i = 0;
		for (final Consulta pendent: pendents) {
			if (peticioScspHelper.isEnviarConsultaServei(pendent, true)) {
				try {
					peticioScspHelper.enviarPeticioScspPendent(pendent.getId(), scspHelper);
				} catch (Exception ex) {
					// Si es produeix un error no esperat
					String accioDescripcio = "Enviament de la consulta pendent al servei SCSP  " + pendent.getServeiCodi() + " (pendent)";
					Long temps = System.currentTimeMillis() - t0;
					consultaHelper.processarErrorConsulta(pendent.getId(), accioDescripcio, temps, ex);
				}
				i++;
			}
		}
		log.debug("Finalitzat l'enviament automàtic de les " + i + " peticions pendents (" + (System.currentTimeMillis() - t0) + "ms)");
	}


	@Async
	@Override
	@Transactional(timeout = 3600)
	public void generarDadesExplotacio() {
		generarDadesExplotacio(ahir());
	}


	@Override
	@Transactional(timeout = 3600)
	public void generarDadesExplotacio(Date data) {
		// Generar dades d'explotació
		String accioDesc = "generarDadesExplotacio - Recupera dades per taules d'explotació.";
		HashMap<String, String> accioParams = new HashMap<>();
		long t0 = System.currentTimeMillis();
		SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

		try {

			loggerHelper.info("Iniciant procés de syncExplotacioDadesConvocatories. Data: " + data, log, IntegracioHelper.INTCODI_EXPLOTACIO);
//			log.debug("Iniciant procés de syncExplotacioDadesConvocatories. Data: " + data);
			if (data == null) data = ahir();

			ExplotTempsEntity ete = explotTempsRepository.findFirstByData(data(data));

			if (ete == null) {
				ete = new ExplotTempsEntity(data);
				ete = explotTempsRepository.save(ete);
			}

			accioParams.put("Data de recollida de dades", sdf.format(ete.getData()));

			List<ExplotConsultaDimensioEntity> dimensions = obtenirDimensions();
			actualitzarDadesConsultes(ete, dimensions);

			loggerHelper.info("Finalitzant procés de syncExplotacioDadesConvocatories, guardant a monitor de integracions.", log, IntegracioHelper.INTCODI_EXPLOTACIO);
//			log.debug("Finalitzant procés de syncExplotacioDadesConvocatories, guardant a monitor de integracions.");

			integracioHelper.addAccioOk(
					IntegracioHelper.INTCODI_EXPLOTACIO,
					accioDesc,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0);

			loggerHelper.info("Finalitzat procés de generarDadesExplotacio.", log, IntegracioHelper.INTCODI_EXPLOTACIO);
//			log.debug("Finalitzat procés de generarDadesExplotacio.");
		} catch (Exception ex) {
			integracioHelper.addAccioError(
					IntegracioHelper.INTCODI_EXPLOTACIO,
					accioDesc,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					"ERROR",
					ex);
            log.error("Error en el procés de generarDadesExplotacio.", ex);
		}

	}

	private Date ahir() {
		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.DAY_OF_YEAR, -1);
		return getDateZero(cal);
	}

	private Date data(Date date) {
		Calendar cal = Calendar.getInstance();
		cal.setTime(date);
		// Set the time components to zero
		return getDateZero(cal);
	}

	private static Date getDateZero(Calendar cal) {
		// Set the time components to zero
		cal.set(Calendar.HOUR_OF_DAY, 0);
		cal.set(Calendar.MINUTE, 0);
		cal.set(Calendar.SECOND, 0);
		cal.set(Calendar.MILLISECOND, 0);

		return cal.getTime();
	}

	private void actualitzarDadesConsultes(ExplotTempsEntity ete, List<ExplotConsultaDimensioEntity> dimensions) {
		// Eliminam les dades d'explotació de la data
		explotConsultaFetsRepository.deleteAllByTemps(ete);
		List<ExplotConsultaFets> estadistiquesConsultes = superConsultaRepository.getConsultesPerEstadistiques(false, ete.getDataPerConsulta());

		int dadaIndex = 0;
		int dimensionIndex = 0;

		// Les dues llistes estan ordenades
		while (dadaIndex < estadistiquesConsultes.size() && dimensionIndex < dimensions.size()) {
			ExplotConsultaFets estadistiquesConsulta = estadistiquesConsultes.get(dadaIndex);
			ExplotConsultaDimensioEntity dimension = dimensions.get(dimensionIndex);

			int comparison = compareEstadistiquesConsultaAndDimensions(estadistiquesConsulta, dimension);
			if (comparison == 0) {
				saveToFetsEntity(estadistiquesConsulta, dimension, ete);
				dadaIndex++;
			} else if (comparison < 0) {
				dadaIndex++;
			} else {
				dimensionIndex++;
			}
		}

	}

	private int compareEstadistiquesConsultaAndDimensions(ExplotConsultaFets estadistiquesConsulta, ExplotConsultaDimensioEntity dimension) {
		int comparison = estadistiquesConsulta.getEntitatId().compareTo(dimension.getEntitatId());
		if (comparison != 0) return comparison;

		comparison = estadistiquesConsulta.getProcedimentId().compareTo(dimension.getProcedimentId());
		if (comparison != 0) return comparison;

		comparison = estadistiquesConsulta.getServeiCodi().compareTo(dimension.getServeiCodi());
		if (comparison != 0) return comparison;

		return estadistiquesConsulta.getUsuariCodi().compareTo(dimension.getUsuariCodi());
	}

	private void saveToFetsEntity(ExplotConsultaFets estadistiquesConsulta, ExplotConsultaDimensioEntity dimension, ExplotTempsEntity ete) {
		ExplotConsultaFetsEntity fetsEntity = new ExplotConsultaFetsEntity();
		fetsEntity.setConsultaDimensio(dimension);
		fetsEntity.setTemps(ete);

		fetsEntity.setNumRecobrimentOk(estadistiquesConsulta.getRecOk());
		fetsEntity.setNumRecobrimentError(estadistiquesConsulta.getRecError());
		fetsEntity.setNumRecobrimentPendent(estadistiquesConsulta.getRecPend());
		fetsEntity.setNumRecobrimentProcessant(estadistiquesConsulta.getRecProc());
		fetsEntity.setNumRecobrimentMassiuOk(estadistiquesConsulta.getRecMassOk());
		fetsEntity.setNumRecobrimentMassiuError(estadistiquesConsulta.getRecMassError());
		fetsEntity.setNumRecobrimentMassiuPendent(estadistiquesConsulta.getRecMassPend());
		fetsEntity.setNumRecobrimentMassiuProcessant(estadistiquesConsulta.getRecMassProc());
		fetsEntity.setNumWebOk(estadistiquesConsulta.getWebOk());
		fetsEntity.setNumWebError(estadistiquesConsulta.getWebError());
		fetsEntity.setNumWebPendent(estadistiquesConsulta.getWebPend());
		fetsEntity.setNumWebProcessant(estadistiquesConsulta.getWebProc());
		fetsEntity.setNumWebMassiuOk(estadistiquesConsulta.getWebMassOk());
		fetsEntity.setNumWebMassiuError(estadistiquesConsulta.getWebMassError());
		fetsEntity.setNumWebMassiuPendent(estadistiquesConsulta.getWebMassPend());
		fetsEntity.setNumWebMassiuProcessant(estadistiquesConsulta.getWebMassProc());

		explotConsultaFetsRepository.save(fetsEntity);
	}

	private List<ExplotConsultaDimensioEntity> obtenirDimensions() {
		// Llista a on afegirem les dimensio creades o actualitzades
		List<ExplotConsultaDimensioEntity> dimensions = new ArrayList<>();

		// Obtenim totes les dimensions per procedimentServei/usuari. Les que no existeixin les crearem
		List<ExplotConsultaDimensio> dimensionsPerConsultes = superConsultaRepository.getDimensionsPerEstadistiques();
		List<ExplotConsultaDimensioEntity> dimensionsEnDb = explotConsultaDimensioRepository.findAllOrdered();

		return actualitzarDimensionsConsultes(dimensionsEnDb, dimensionsPerConsultes);
	}

	private List<ExplotConsultaDimensioEntity> actualitzarDimensionsConsultes(List<ExplotConsultaDimensioEntity> dimensionsEnDb, List<ExplotConsultaDimensio> dimensionsPerConsultes) {
		List<ExplotConsultaDimensioEntity> dimensions = new ArrayList<>();

		for (ExplotConsultaDimensio dimensioConsulta : dimensionsPerConsultes) {
			// Converteix la instància de ExplotConsultaDimensio a ExplotConsultaDimensioEntity
			ExplotConsultaDimensioEntity dimensioEntity = toConsultaDimensioEntity(dimensioConsulta); // Habràs de fer aquest mètode tú

			// Comprova si existeix a la base de dades, si no, la guarda
			int dimensioEntityIndex = dimensionsEnDb.indexOf(dimensioEntity);
			if (dimensioEntityIndex == -1) {
				dimensioEntity = explotConsultaDimensioRepository.save(dimensioEntity);
				dimensionsEnDb.add(dimensioEntity);
				dimensions.add(dimensioEntity);
			} else {
				dimensions.add(dimensionsEnDb.get(dimensioEntityIndex));
			}
		}

		return dimensions;
	}

	private ExplotConsultaDimensioEntity toConsultaDimensioEntity(ExplotConsultaDimensio dimensio) {
		return ExplotConsultaDimensioEntity.builder()
				.entitatId(dimensio.getEntitatId())
                .entitatCodi(dimensio.getEntitatCodi())
				.procedimentId(dimensio.getProcedimentId())
                .procedimentCodi(dimensio.getProcedimentCodi())
				.serveiCodi(dimensio.getServeiCodi())
				.usuariCodi(dimensio.getUsuariCodi())
				.build();
	}

	@Override
	public boolean isOptimitzarTransaccionsNovaConsulta() {
		log.debug("Consultant optimització transaccions en nova consulta");
		return configHelper.getConfigAsBoolean("es.caib.pinbal.optimitzar.transaccions.nova.consulta", false);
	}

	@Transactional(readOnly = true)
	@Override
	public List<InformeGeneralEstatDto> informeGeneralEstat(Date dataInici, Date dataFi) {
		Calendar cal = Calendar.getInstance();
		cal.setTime(dataInici);
		cal.set(Calendar.HOUR_OF_DAY,0);
		cal.set(Calendar.MINUTE,0);
		cal.set(Calendar.SECOND,0);
		cal.set(Calendar.MILLISECOND,0);
		dataInici = cal.getTime();
		cal.setTime(dataFi);
		cal.set(Calendar.HOUR_OF_DAY,23);
		cal.set(Calendar.MINUTE,59);
		cal.set(Calendar.SECOND,59);
		cal.set(Calendar.MILLISECOND,999);
		dataFi = cal.getTime();
		log.debug("Obtenint informe general d'estats");
		List<InformeGeneralEstatDto> resposta = new ArrayList<InformeGeneralEstatDto>();
		List<ProcedimentServei> serveis = procedimentServeiRepository.findAll(
				Sort.by(Sort.Direction.ASC, "procediment.entitat.nom", "procediment.codi", "servei"));
		List<Object[]> consultes = consultaRepository.countGroupByProcedimentServeiEstat(dataInici, dataFi);
		for (ProcedimentServei servei : serveis) {
			resposta.add(toInformeGeneralEstatDto(servei, consultes));
		}
		return resposta;
	}

	@Transactional(readOnly = true)
	@Override
	public List<InformeProcedimentServeiDto> informeUsuarisEntitatOrganProcedimentServei(Long entitatId, String rolActual, InformeRepresentantFiltreDto filtre) {
		log.debug("Obtenint informe usuaris agrupats per entitat, òrgan gestor, procediment i servei");
		List<InformeProcedimentServeiDto> resposta = new ArrayList<InformeProcedimentServeiDto>();

		List<ProcedimentServei> procedimentServeis = new ArrayList<ProcedimentServei>();
		if (ROLE_ADMIN.equals(rolActual)) {
			procedimentServeis = procedimentServeiRepository.findAllActius();
		} else if (ROLE_REPRES.equals(rolActual)) {
			procedimentServeis = procedimentServeiRepository.findAllActiusAmbFiltre(
					entitatId,
					filtre.getOrganGestorId() == null,
					filtre.getOrganGestorId(),
					filtre.getProcedimentId() == null,
					filtre.getProcedimentId(),
					filtre.getServeiCodi() == null,
					filtre.getServeiCodi());
		}
		for (ProcedimentServei procedimentServei : procedimentServeis) {
			List<EntitatUsuari> usuarisAmbPermis = findUsuarisAmbPermisPerProcedimentServei(procedimentServei);
			for (EntitatUsuari usuariAmbPermis: usuarisAmbPermis) {
				resposta.add(toInformeProcedimentServeiDto(procedimentServei, usuariAmbPermis));
			}
		}

		return resposta;
	}

	@Override
	public ArbreRespostaDto generarArbreResposta(Long consultaId) throws Exception {

		ArbreRespostaDto arbreResposta = null;

		try {
			Consulta consulta = consultaRepository.findById(consultaId).orElse(null);
			ElementArbre elementArbre = scspHelper.generarArbreJustificant(consulta.getScspPeticionId(), consulta.getScspSolicitudId(), null);
			arbreResposta = convertirElementArbre(elementArbre, consulta.getServeiCodi());
		} catch (Exception e) {
			log.error("Error al obtenir l'arbre de la resposta", e);
		}

		return arbreResposta;
	}

	private ArbreRespostaDto convertirElementArbre(ElementArbre elementArbre, String serveiCodi) {
		// Creem un arbre de resposta inicialment buit
		ArbreRespostaDto arbreResposta = new ArbreRespostaDto();

		// Obtenim l'xpath dels nodes tipus document
		final Set<String> xpathNodesTipusDocument = ArbreRespostaDocumentHelper
				.normalitzarXpathsDocument(serveiJustificantCampRepository.findXpathDocumentByServei(serveiCodi));

		// Funció recursiva per mapejar cada node del `Arrel` al nou arbre
		processarElementArbre(elementArbre, arbreResposta, xpathNodesTipusDocument);
		ArbreRespostaDocumentHelper.prepararDocuments(arbreResposta);
		return arbreResposta;
	}

	private void processarElementArbre(ElementArbre origen, ArbreRespostaDto desti, Set<String> xpathNodesTipusDocument) {
		// Afegim aquest valor al node actual del destí
		desti.setTitol(origen.getTitol());
		desti.setDescripcio(origen.getDescripcio());
		desti.setXpath(origen.getXpathDatoEspecifico());
		desti.setDocument(ArbreRespostaDocumentHelper.esXpathDocument(origen.getXpathDatoEspecifico(), xpathNodesTipusDocument));

		// Iterem sobre els nodes fills, si existeixen, i els mapejem recursivament
		if (origen.getFills() != null) {
			for (ElementArbre fill : origen.getFills()) {
				ArbreRespostaDto fillArbre = new ArbreRespostaDto();
				processarElementArbre(fill, fillArbre, xpathNodesTipusDocument);
				desti.addFill(fillArbre);
			}
		}
	}

	private List<EntitatUsuari> findUsuarisAmbPermisPerProcedimentServei(ProcedimentServei procedimentServei) {
		log.debug("Cercant usuaris amb permisos per a accedir al procediment-servei (procedimentServeiId= " + procedimentServei.getId() + ")");
		List<AccessControlEntry> aces = PermisosHelper.getAclSids(
				ProcedimentServei.class,
				procedimentServei.getId(),
				aclService);
		if (aces == null || aces.isEmpty()) {
			return new ArrayList<>();
		}

		List<String> usuariCodis = new ArrayList<>();
		for (AccessControlEntry ace: aces)
			usuariCodis.add(((PrincipalSid)ace.getSid()).getPrincipal());

		List<List<String>> usuarisCodisSplits = UtilsHelper.listSplit(usuariCodis);
		List<EntitatUsuari> usuariList = entitatUsuariRepository.findByEntitatIdAndUsuariCodis(
				procedimentServei.getProcediment().getEntitat().getId(),
				UtilsHelper.getListPartition(usuarisCodisSplits, 0),
				UtilsHelper.getListPartition(usuarisCodisSplits, 1),
				UtilsHelper.getListPartition(usuarisCodisSplits, 2),
				UtilsHelper.getListPartition(usuarisCodisSplits, 3),
				UtilsHelper.getListPartition(usuarisCodisSplits, 4));
		return usuariList;
	}

	private InformeProcedimentServeiDto toInformeProcedimentServeiDto(ProcedimentServei procedimentServei,
																	  EntitatUsuari entitatUsuari) {
		InformeProcedimentServeiDto informeProcedimentServei = new InformeProcedimentServeiDto();
		Servicio servicio = getScspHelper().getServicio(procedimentServei.getServei());
		informeProcedimentServei.setEntitatCodi(procedimentServei.getProcediment().getEntitat().getCodi());
		informeProcedimentServei.setEntitatNom(procedimentServei.getProcediment().getEntitat().getNom());
		informeProcedimentServei.setEntitatCif(procedimentServei.getProcediment().getEntitat().getCif());
		informeProcedimentServei.setOrganGestorCodi(procedimentServei.getProcediment().getOrganGestor() != null ? procedimentServei.getProcediment().getOrganGestor().getCodi() : null);
		informeProcedimentServei.setOrganGestorNom(procedimentServei.getProcediment().getOrganGestor() != null ? procedimentServei.getProcediment().getOrganGestor().getNom() : null);
		informeProcedimentServei.setOrganGestorActiu(procedimentServei.getProcediment().getOrganGestor() != null ? procedimentServei.getProcediment().getOrganGestor().isActiu() : true);
		informeProcedimentServei.setProcedimentCodi(procedimentServei.getProcediment().getCodi());
		informeProcedimentServei.setProcedimentNom(procedimentServei.getProcediment().getNom());
		informeProcedimentServei.setServeiCodi(servicio != null ? servicio.getCodCertificado() : null);
		informeProcedimentServei.setServeiNom(servicio != null ? servicio.getDescripcion() : null);
		informeProcedimentServei.setUsuariCodi(entitatUsuari.getUsuari().getCodi());
		informeProcedimentServei.setUsuariNif(entitatUsuari.getUsuari().getNif());
		informeProcedimentServei.setUsuariNom(entitatUsuari.getUsuari().getNom());
		return informeProcedimentServei;
	}

	@Override
	public void autoGenerarEmailReportEstat() {
		Date fechaActual = new Date();
		List<InformeGeneralEstatDto> informeDades = informeGeneralEstat(fechaActual, fechaActual);
		byte[] fileReportEstatExcel = excelHelper.generarReportEstatExcel(informeDades);

		List<String> emailsAdministradorsList = new ArrayList<String>();
		try {
			List<DadesUsuari> dadesUsuarisAdmin = pluginHelper.dadesUsuariFindAmbGrup("PBL_ADMIN");
			List<Usuari> usuaris = usuariRepository.findAllById(dadesUsuarisAdmin.stream()
				.map(DadesUsuari::getCodi)
				.collect(Collectors.toSet()));

			Map<String, Usuari> mapaUsuaris = usuaris.stream()
				.collect(Collectors.toMap(Usuari::getCodi, Function.identity()));

			for (DadesUsuari dadesUsuari : dadesUsuarisAdmin) {
				if (mapaUsuaris.containsKey(dadesUsuari.getCodi())) {
					Usuari usuari = mapaUsuaris.get(dadesUsuari.getCodi());
					emailsAdministradorsList.add(usuari.getEmailAlternatiu() != null ? usuari.getEmailAlternatiu() : usuari.getEmail());
				} else {
					emailsAdministradorsList.add(dadesUsuari.getEmail());
				}
			}
		} catch (SistemaExternException ex) {
			log.error("No s'han trobat usuaris amb el grup PBL_ADMIN al sistema extern");
		}

		String[] emailsAdministradors = emailsAdministradorsList.toArray(new String[emailsAdministradorsList.size()]);
		emailReportEstatHelper.sendMail(emailsAdministradors, fileReportEstatExcel);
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
	public void onApplicationEvent(ContextRefreshedEvent event) {
		try {
			this.self = applicationContext.getBean(ConsultaService.class);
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

	private InformeGeneralEstatDto toInformeGeneralEstatDto(ProcedimentServei servei, List<Object[]> consultes) {
		InformeGeneralEstatDto dto = new InformeGeneralEstatDto();
		Servicio servicio = getScspHelper().getServicio(servei.getServei());
		dto.setEntitatCodi(servei.getProcediment().getEntitat().getCodi());
		dto.setEntitatNom(servei.getProcediment().getEntitat().getNom());
		dto.setEntitatCif(servei.getProcediment().getEntitat().getCif());
		dto.setDepartament(servei.getProcediment().getDepartament());
		dto.setProcedimentCodi(servei.getProcediment().getCodi());
		dto.setProcedimentNom(servei.getProcediment().getNom());
		dto.setServeiCodi(servicio.getCodCertificado());
		dto.setServeiNom(servicio.getDescripcion());
		if (servicio.getEmisor() != null) {
			EmisorDto emisor = new EmisorDto();
			EmisorCertificado emisorCertificado = servicio.getEmisor();
			emisor.setCif(emisorCertificado.getCif());
			emisor.setNom(getScspHelper().getEmisorNombre(emisorCertificado.getCif()));
			dto.setServeiEmisor(emisor);
		}
		// Obtenim els usuaris que tenen permís sobre el procediment-servei
		List<AccessControlEntry> aces = PermisosHelper.getAclSids(
				ProcedimentServei.class,
				servei.getId(),
				aclService);
		Set<String> usuaris = new HashSet<String>();
		if (aces != null) {
			for (AccessControlEntry ace: aces) {
				if (ace.getSid() instanceof PrincipalSid)
					usuaris.add(((PrincipalSid)ace.getSid()).getPrincipal());
			}
		}
		dto.setServeiUsuaris(usuaris.size());
		// Calculam les peticions correctes i les errònees
		// consulta[0] --> Codi entitat
		// consulta[1] --> Codi procediemnt
		// consulta[2] --> Codi servei
		// consulta[3] --> Estat (Pendent, Processant, Tramitada o Error)
		// consulta[4] --> Número de peticions
		Long peticionsCorrectes = 0L;
		Long peticionsErronees = 0L;
		boolean etrobat = false;
		boolean strobat = false;
		Long entitatId = servei.getProcediment().getEntitat().getId();
		Long procedimentId = servei.getProcediment().getId();
		for (int i = 0; i < consultes.size(); i++) {
			Long entId = (Long)consultes.get(i)[0];
			Long procId = (Long)consultes.get(i)[1];
			if (entId.equals(entitatId) && procId.equals(procedimentId)) {
				etrobat = true;
				String serveiCodi = (String)consultes.get(i)[2];
				if (servei.getServei().equals(serveiCodi)) {
					strobat = true;
					EstatTipus estat = (EstatTipus)consultes.get(i)[3];
					Long count = (Long)consultes.get(i)[4];
					if (estat.equals(EstatTipus.Error))
						peticionsErronees += count;
					else
						peticionsCorrectes += count;
				} else if (strobat) {
					// Les consultes estan ordenades per servei. Per tant, al trobar un nou servei, ja no cal continuar
					strobat = false;
					break;
				}
			} else if(etrobat) {
				// Les consultes estan ordenades per entitat i procediment. Per tant, al trobar una nova entitat-procediment, ja no cal continuar
				etrobat = false;
				break;
			}
		}
		dto.setPeticionsCorrectes(peticionsCorrectes.intValue());
		dto.setPeticionsErronees(peticionsErronees.intValue());
		return dto;
	}

	private ConsultaDto toConsultaDto(
			Long entitatId,
			Consulta consulta) throws ScspException {
		return toConsultaDto(entitatId, consulta, false);
	}

	private ConsultaDto toConsultaDto(
			Long entitatId,
			Consulta consulta,
			boolean generaXmlPeticio) throws ScspException {
		ConsultaDto resposta = dtoMappingHelper.getMapperFacade().map(
				consulta,
				ConsultaDto.class);
		resposta.setEntitatId(entitatId);
		//resposta.setFuncionariNom(consulta.getCreatedBy().getNom());
		//resposta.setFuncionariNif(consulta.getCreatedBy().getNif());
		resposta.setFuncionariNom(consulta.getFuncionariNom());
		resposta.setFuncionariNif(consulta.getFuncionariDocumentNum());
		try {
			Resposta rpt = getScspHelper().recuperarResposta(
					consulta.getScspPeticionId(),
					consulta.getScspSolicitudId(),
					consulta.isMultiple());
			if (rpt != null) {
				resposta.setFinalitat(rpt.getFinalitat());
				if (rpt.getConsentiment() != null)
					resposta.setConsentiment(Consentiment.valueOf(rpt.getConsentiment().name()));
				resposta.setExpedientId(rpt.getExpedientId());
				resposta.setDepartamentNom(rpt.getUnitatTramitadora());
				resposta.setUnitatTramitadoraCodi(rpt.getUnitatTramitadoraCodi());
				resposta.setRespostaData(rpt.getRespostaData());
				resposta.setRespostaXml(rpt.getRespostaXml());
				if (rpt.getPeticioXml() != null) {
					resposta.setHiHaPeticio(true);
					resposta.setPeticioXml(rpt.getPeticioXml());
				} else if (generaXmlPeticio && !consulta.isMultiple()) {
                    try {
						resposta.setPeticioXml(peticioScspHelper.generarPeticioXml(consulta, getScspHelper()));
						resposta.setHiHaPeticio(true);
						resposta.setPeticioGenerada(true);
                    } catch (Exception ex) {
                        log.error("No s'ha pogut generar l'XML de la petició (peticionId=" + consulta.getScspPeticionId() + ", solicitudId=" + consulta.getScspSolicitudId() + ")", ex);
                    }
				}
				if (!consulta.isMultiple()) {
					Map<String, Object> dadesEspecifiquesPeticio = null;
					dadesEspecifiquesPeticio = getScspHelper().getDadesEspecifiquesPeticio(
							consulta.getScspPeticionId(),
							consulta.getScspSolicitudId());
					if (dadesEspecifiquesPeticio.isEmpty() && consulta.getDadesEspecifiques() != null && !consulta.getDadesEspecifiques().trim().isEmpty()) {
						try {
							dadesEspecifiquesPeticio = new ObjectMapper().readValue(consulta.getDadesEspecifiques(), new TypeReference<HashMap<String, Object>>() {});
						} catch (IOException ex) {
							log.error("Excepció al convertir el node de dades específiques a Json", ex);
						}
					}
					resposta.setDadesEspecifiques(dadesEspecifiquesPeticio);
				}
			}
			if (resposta.isEstatError()) {
				resposta.setRespostaXml(tokenRepository.getFaultError(consulta.getScspPeticionId()));
			}
			if (resposta.getRespostaXml() != null && !resposta.getRespostaXml().isEmpty()) {
				resposta.setHiHaResposta(true);
			}
		} catch (Exception ex) {
			log.error("No s'han pogut consultar les dades de la petició (peticionId=" + consulta.getScspPeticionId() + ", solicitudId=" + consulta.getScspSolicitudId() + ")", ex);
			throw new ScspException("No s'han pogut consultar les dades de la petició (peticionId=" + consulta.getScspPeticionId() + ", solicitudId=" + consulta.getScspSolicitudId() + ")", ex);
		}
		return resposta;
	}

	private Page<ConsultaDto> findByEntitatIUsuariFiltrePaginat(
			Entitat entitat,
			String usuariCodi,
			ConsultaFiltreDto filtre,
			Pageable pageable,
			Boolean multiple,
			boolean nomesSensePare) {
		copiarPropertiesToDb();
		log.debug("Consulta de peticions findByEntitatIUsuariFiltrePaginat (" +
				"entitatId=" + entitat.getId() + ", " +
				"usuariCodi=" + usuariCodi + ", " +
				((filtre != null) ? (
						"filtre.scspPeticionId=" + filtre.getScspPeticionId() + ", " +
								"filtre.procedimentId=" + filtre.getProcedimentId() + ", " +
								"filtre.serveiCodi=" + filtre.getServeiCodi() + ", " +
								"filtre.estat=" + filtre.getEstat() + ", " +
								"filtre.dataInici=" + filtre.getDataInici() + ", " +
								"filtre.dataFi=" + filtre.getDataFi() + ", " +
								"filtre.titularNom=" + filtre.getTitularNom() + ", " +
								"filtre.titularDocument=" + filtre.getTitularDocument() + ", " +
								"filtre.funcionari=" + filtre.getFuncionari() + ", " +
								"filtre.usuari=" + filtre.getUsuari() + ", ") : "") +
				((pageable != null) ? (
						"paginacio.paginaNum=" + pageable.getPageNumber() + ", " +
								"paginacio.paginaTamany=" + pageable.getPageSize() + ", ") : "") +
				"multiple=" + multiple + ", " +
				"nomesSensePare=" + nomesSensePare + ")");
		long t0 = System.currentTimeMillis();
		Page<LlistatConsulta> paginaConsultes;
		if (filtre == null) {
			paginaConsultes = llistatConsultaRepository.findByProcedimentServeiProcedimentEntitatIdAndCreatedBy(
					entitat.getId(),
					usuariCodi == null,
					(usuariCodi != null) ? usuariRepository.findById(usuariCodi).orElse(null) : null,
					multiple,
					nomesSensePare,
					pageable);
		} else {
			// Només per Oracle (ALTER SESSION SET OPTIMIZER_MODE es sintaxi
			// nativa d'Oracle; abans es cridava per a qualsevol dialecte que
			// no fos Postgres, cosa que també l'activava incorrectament per
			// a H2 i hi feia fallar la consulta)
			String dialect = configHelper.getConfig("es.caib.pinbal.hibernate.dialect", "Oracle");
			if (dialect == null || dialect.toLowerCase().contains("oracle")) {
                consultaRepository.setSessionOptimizerModeToRule();
			}
			paginaConsultes = llistatConsultaRepository.findByCreatedByAndFiltrePaginat(
					entitat.getId(),
					usuariCodi == null,
				//					(usuariCodi != null) ? usuariRepository.findById(usuariCodi).orElse(null) : null,
					usuariCodi,
					filtre.getScspPeticionId() == null || filtre.getScspPeticionId().isEmpty(),
					filtre.getScspPeticionId(),
					filtre.getProcedimentId() == null,
					filtre.getProcedimentId(),
					filtre.getServeiCodi() == null || filtre.getServeiCodi().isEmpty(),
					filtre.getServeiCodi(),
					filtre.getEstat() == null,
					(filtre.getEstat() != null) ? EstatTipus.valueOf(filtre.getEstat().toString()) : null,
					filtre.getDataInici() == null,
					filtre.getDataInici(),
					filtre.getDataFi() == null,
					configurarDataFiPerFiltre(filtre.getDataFi()),
					filtre.getTitularNom() == null || filtre.getTitularNom().isEmpty(),
					filtre.getTitularNom(),
					filtre.getTitularDocument() == null || filtre.getTitularDocument().isEmpty(),
					filtre.getTitularDocument(),
					filtre.getFuncionari() == null || filtre.getFuncionari().isEmpty(),
					filtre.getFuncionari(),
					filtre.getUsuari() == null || filtre.getUsuari().isEmpty(),
					filtre.getUsuari(),
					multiple == null,
					multiple,
					nomesSensePare,
					pageable);
		}
		log.debug("[S_CONS] Consulta a la base de dades (" + (System.currentTimeMillis() - t0) + " ms)");
		t0 = System.currentTimeMillis();
		Page<ConsultaDto> paginaConsultesDto = dtoMappingHelper.pageEntities2pageDto(paginaConsultes, ConsultaDto.class, pageable);
		log.debug("[S_CONS] Conversió a DTO (" + (System.currentTimeMillis() - t0) + " ms)");
        /*t0 = System.currentTimeMillis();
		for (ConsultaDto consulta: paginaConsultesDto.getContent()) {
			consulta.setServeiDescripcio(
					getScspHelper().getServicioDescripcion(
							consulta.getServeiCodi()));
		}
		log.debug("[S_CONS] Consulta de descripcions de serveis (" + (System.currentTimeMillis() - t0) + " ms)");*/
//		t0 = System.currentTimeMillis();
//		if (consultaHihaPeticio) {
//			for (ConsultaDto consulta: paginaConsultesDto.getContent()) {
//				try {
//					consulta.setHiHaPeticio(getScspHelper().isPeticionEnviada(consulta.getScspPeticionId()));
//				} catch (es.scsp.common.exceptions.ScspException ex) {
//					log.error("No s'han pogut consultar l'enviament de la petició (id=" + consulta.getScspPeticionId() + ")", ex);
//					consulta.setHiHaPeticio(false);
//				}
//				try {
//					consulta.setTerData(getScspHelper().getTerPeticion(consulta.getScspPeticionId()));
//				} catch (es.scsp.common.exceptions.ScspException ex) {
//					log.error("No s'han pogut consultar el TER de la petició (id=" + consulta.getScspPeticionId() + ")", ex);
//				}
//			}
//		}
//		log.debug("[S_CONS] Consulta de peticions addicionals (" + (System.currentTimeMillis() - t0) + " ms)");
		return  paginaConsultesDto;
	}

	private Page<ConsultaDto> findByFiltrePaginatAdmin(
			ConsultaFiltreDto filtre,
			Pageable pageable,
			boolean consultaHihaPeticio,
			boolean consultaTerData) throws EntitatNotFoundException {
		copiarPropertiesToDb();
		log.debug("Consulta de peticions findByFiltrePaginat (" +
				((filtre != null) ? (
						"filtre.entitatId=" + filtre.getEntitatId() + ", " +
						"filtre.scspPeticionId=" + filtre.getScspPeticionId() + ", " +
						"filtre.procedimentId=" + filtre.getProcedimentId() + ", " +
						"filtre.serveiCodi=" + filtre.getServeiCodi() + ", " +
						"filtre.estat=" + filtre.getEstat() + ", " +
						"filtre.dataInici=" + filtre.getDataInici() + ", " +
						"filtre.dataFi=" + filtre.getDataFi() + ", " +
						"filtre.titularNom=" + filtre.getTitularNom() + ", " +
						"filtre.titularDocument=" + filtre.getTitularDocument() + ", " +
						"filtre.usuari=" + filtre.getUsuari() + ", " +
						"filtre.funcionari=" + filtre.getFuncionari() + ", " +
						"filtre.recobriment=" + filtre.getRecobriment() + ", " +
						"filtre.multiple=" + filtre.getMultiple() + ", ") : "" ) +
				((pageable != null) ? (
						"paginacio.paginaNum=" + pageable.getPageNumber() + ", " +
						"paginacio.paginaTamany=" + pageable.getPageSize() + ", ") : "") + ")");
		long t0 = System.currentTimeMillis();
		Page<LlistatConsulta> paginaConsultes = llistatConsultaRepository.findByFiltrePaginatAdmin(
				filtre.getEntitatId() == null,
				filtre.getEntitatId(),
				filtre.getScspPeticionId() == null || filtre.getScspPeticionId().isEmpty(),
				filtre.getScspPeticionId(),
				filtre.getProcedimentId() == null,
				filtre.getProcedimentId(),
				filtre.getServeiCodi() == null || filtre.getServeiCodi().isEmpty(),
				filtre.getServeiCodi(),
				filtre.getEstat() == null,
				(filtre.getEstat() != null) ? EstatTipus.valueOf(filtre.getEstat().toString()) : null,
				filtre.getDataInici() == null,
				filtre.getDataInici(),
				filtre.getDataFi() == null,
				configurarDataFiPerFiltre(filtre.getDataFi()),
				filtre.getTitularNom() == null || filtre.getTitularNom().isEmpty(),
				filtre.getTitularNom(),
				filtre.getTitularDocument() == null || filtre.getTitularDocument().isEmpty(),
				filtre.getTitularDocument(),
				filtre.getFuncionari() == null || filtre.getFuncionari().isEmpty(),
				filtre.getFuncionari(),
				filtre.getUsuari() == null || filtre.getUsuari().isEmpty(),
				filtre.getUsuari(),
				filtre.getRecobriment() == null,
				filtre.getRecobriment(),
				filtre.getMultiple() == null,
				filtre.getMultiple(),
				pageable);
		log.debug("[S_CONS] Consulta a la base de dades (" + (System.currentTimeMillis() - t0) + " ms)");
		t0 = System.currentTimeMillis();
		Page<ConsultaDto> paginaConsultesDto = dtoMappingHelper.pageEntities2pageDto(
				paginaConsultes,
				ConsultaDto.class,
				pageable);
		log.debug("[S_CONS] Conversió a DTO (" + (System.currentTimeMillis() - t0) + " ms)");
		t0 = System.currentTimeMillis();
        /*for (ConsultaDto consulta: paginaConsultesDto.getContent()) {
			consulta.setServeiDescripcio(
					getScspHelper().getServicioDescripcion(
							consulta.getServeiCodi()));
		}*/
		if (consultaHihaPeticio) {
			for (ConsultaDto consulta: paginaConsultesDto.getContent()) {
				try {
					consulta.setHiHaPeticio(
							getScspHelper().isPeticionEnviada(
									consulta.getScspPeticionId()));
				} catch (es.scsp.common.exceptions.ScspException ex) {
					log.error("No s'han pogut consultar l'enviament de la petició (id=" + consulta.getScspPeticionId() + ")", ex);
					consulta.setHiHaPeticio(false);
				}
			}
		}
		if (consultaTerData) {
			for (ConsultaDto consulta: paginaConsultesDto.getContent()) {
				try {
					consulta.setTerData(getScspHelper().getTerPeticion(
							consulta.getScspPeticionId()));
				} catch (es.scsp.common.exceptions.ScspException ex) {
					log.error("No s'han pogut consultar el TER de la petició (id=" + consulta.getScspPeticionId() + ")", ex);
				}
			}
		}
		log.debug("[S_CONS] Consulta de peticions addicionals (" + (System.currentTimeMillis() - t0) + " ms)");
		return paginaConsultesDto;
	}

	private JustificantDto obtenirJustificantComu(
			final Consulta consulta,
			final boolean descarregar,
			final boolean versioImprimible) throws JustificantGeneracioException {
		// Abans de continuar es comprova si l'estat de la consulta és "Tramitada"
		if (EstatTipus.Tramitada.equals(consulta.getEstat())) {
			// Amb aquest bloc sincronitzat aconseguim que només hi hagi un thread a la vegada
			// generant el justificant per a una determinada consulta. Si un altre thread intenta
			// generar el mateix justificant es quedarà bloquejat esperant.
			// Això es fa per a evitar problemes derivats de l'accés concurrent a l'arxiu digital.
			try {
				synchronized (getJustificantLockForConsulta(consulta)) {
					TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
					transactionTemplate.execute(new TransactionCallback<Object>() {
						@Override
						public Object doInTransaction(TransactionStatus status) {
							Consulta consultaRefreshed = consultaRepository.getOne(consulta.getId());
							// Si l'estat del justificant és PENDENT o ERROR intentam tornar a generar el justificant
							if (JustificantEstat.PENDENT.equals(consultaRefreshed.getJustificantEstat()) || JustificantEstat.ERROR.equals(consultaRefreshed.getJustificantEstat())) {
								justificantHelperFactory.getJustificantHelper().generarCustodiarJustificantPendent(
										consultaRefreshed,
										getScspHelper());
								// consultaRefreshed ja és gestionada (managed) i ha estat modificada
								// (updateJustificantEstat). Es fa flush() i NO saveAndFlush(): el merge
								// d'una Consulta amb 'fills' (cascade=ALL) provoca un CollectionType.replace
								// del graf pare-fills que acaba compartint la col·lecció 'fills' entre dues
								// entitats ("Found shared references to a collection: Consulta.fills").
								consultaRepository.flush();
							}
							return null;
						}
					});
				}
			} finally {
				releaseJustificantLockForConsulta(consulta);
			}
			if (descarregar) {
				TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
				return transactionTemplate.execute(new TransactionCallback<JustificantDto>() {
					@Override
					public JustificantDto doInTransaction(TransactionStatus status) {
						Consulta consultaRefreshed = consultaRepository.getOne(consulta.getId());
						JustificantDto justificant = new JustificantDto();
						justificant.setEstat(
								es.caib.pinbal.logic.intf.dto.ConsultaDto.JustificantEstat.valueOf(
										consultaRefreshed.getJustificantEstat().name()));
						if (JustificantEstat.ERROR.equals(consultaRefreshed.getJustificantEstat())) {
							justificant.setError(true);
							justificant.setErrorDescripcio("La generació del justificant ha produït errors");
						}
						if (JustificantEstat.NO_DISPONIBLE.equals(consultaRefreshed.getJustificantEstat())) {
							justificant.setError(true);
							justificant.setErrorDescripcio("L'estat del justificant de la consulta és NO_DISPONIBLE");
						}
						if (!justificant.isError()) {
							try {
								FitxerDto justificantFitxer = justificantHelperFactory.getJustificantHelper().descarregarFitxerGenerat(
										consultaRefreshed,
										getScspHelper(),
										versioImprimible);
								justificant.setNom(justificantFitxer.getNom());
								justificant.setContentType(justificantFitxer.getContentType());
								justificant.setContingut(justificantFitxer.getContingut());
							} catch (Exception ex) {
								log.error("La descàrrega del justificant ha produït errors (" +
												"id=" + consultaRefreshed.getScspPeticionId() + ", " +
												"scspPeticionId=" + consultaRefreshed.getScspPeticionId() + ", " +
												"scspSolicitudId=" + consultaRefreshed.getScspSolicitudId() + ")",
										ex);
								justificant.setError(true);
								justificant.setErrorDescripcio("La descàrrega del justificant ha produit errors");
							}
						}
						return justificant;
					}
				});
			} else {
				TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);
				Object[] params = transactionTemplate.execute(new TransactionCallback<Object[]>() {
					@Override
					public Object[] doInTransaction(TransactionStatus status) {
						Consulta consultaRef = consultaRepository.getOne(consulta.getId());
						Object[] params = new Object[3];
						params[0] = consultaRef.getJustificantEstat();
						params[1] = consultaRef.getArxiuDocumentUuid();
						params[2] = consultaRef.getScspPeticionId();
						return params;
					}
				});
				JustificantEstat estat = (JustificantEstat) params[0];
				String documentUuid = (String) params[1];
				String peticioId = (String) params[2];

				if (JustificantEstat.OK.equals(estat)) {
					return JustificantDto.builder().error(true).errorDescripcio("El justificant no s'ha generat, o no s'ha desat a l'arxiu").build();
				}
				if (documentUuid == null) {
					return JustificantDto.builder().error(true).errorDescripcio("El justificant no es troba a l'arxiu").build();
				}
				if (versioImprimible) {
					try {
						es.caib.pluginsib.arxiu.api.Document documentArxiu = pluginHelper.arxiuDocumentConsultar(
								peticioId,
								documentUuid,
								null,
								false,
								false);
						if (documentArxiu != null && documentArxiu.getMetadades() != null && documentArxiu.getMetadades().getCsv() != null) {
							return JustificantDto.builder().arxiuCsv(documentArxiu.getMetadades().getCsv()).build();
						} else {
							return JustificantDto.builder().error(true).errorDescripcio("No s'ha pogut recuperar el CSV del justificant").build();
						}
					} catch (Exception ex) {
						log.error("No ha estat possible obtenir el document de l'arxiu.", ex);
						throw new JustificantGeneracioException("No ha estat possible recuperar la informació del docuement a l'arxiu.");
					}
				} else {
					return JustificantDto.builder().arxiuUuid(documentUuid).build();
				}
			}
		} else {
			throw new JustificantGeneracioException("La consulta no està en estat TRAMITADA");
		}
	}

    /*private Solicitud convertirEnSolicitud(
			ConsultaDto consulta,
			ProcedimentServei procedimentServei) {
		Solicitud solicitud = new Solicitud();
		solicitud.setServeiCodi(consulta.getServeiCodi());
		Procediment procediment = procedimentRepository.findById(procedimentServei.getProcediment().getId());
		solicitud.setProcedimentCodi(
				(procedimentServei.getProcedimentCodi() != null && !("".equalsIgnoreCase(procedimentServei.getProcedimentCodi())) ?
						procedimentServei.getProcedimentCodi("[" + scspException.getScspCode() + "] " + ) :
						procediment.getCodi()));
		solicitud.setProcedimentNom(procediment.getNom());
		solicitud.setProcedimentValorCampAutomatizado(procediment.getValorCampAutomatizado());
		if (procediment.getValorCampClaseTramite() != null) {
			solicitud.setProcedimentValorCampClaseTramite(procediment.getValorCampClaseTramite().getShortValue());
		}
		solicitud.setSolicitantIdentificacio(consulta.getEntitatCif());
		solicitud.setSolicitantNom(consulta.getEntitatNom());
		solicitud.setFuncionariNom(consulta.getFuncionariNom());
		solicitud.setFuncionariNif(consulta.getFuncionariNif());
		if (consulta.getTitularDocumentTipus() != null) {
			solicitud.setTitularDocumentTipus(
					es.caib.pinbal.scsp.DocumentTipus.valueOf(consulta.getTitularDocumentTipus().toString()));
		}
		solicitud.setTitularDocument(consulta.getTitularDocumentNum());
		solicitud.setTitularNom(consulta.getTitularNom());
		solicitud.setTitularLlinatge1(consulta.getTitularLlinatge1());
		solicitud.setTitularLlinatge2(consulta.getTitularLlinatge2());
		solicitud.setTitularNomComplet(consulta.getTitularNomComplet());
		solicitud.setFinalitat(consulta.getFinalitat());
		solicitud.setConsentiment(
				es.caib.pinbal.scsp.Consentiment.valueOf(
						consulta.getConsentiment().toString()));
		setUnitatTramitadoraSolicitud(solicitud, procediment, consulta.getDepartamentNom());
		solicitud.setExpedientId(consulta.getExpedientId());
		solicitud.setDadesEspecifiquesMap(consulta.getDadesEspecifiques());
		return solicitud;
	}*/




    /*private void updateEstatConsulta(
			Consulta consulta,
			ResultatEnviamentPeticio resultat,
			Map<String, String> accioParams) {
		String error = null;
		if (resultat.isError()) {
			error = "[" + resultat.getErrorCodi() + "] " + resultat.getErrorDescripcio();
			updateEstatConsultaError(consulta, error);
		} else if ("0001".equals(resultat.getEstatCodi())) {
			consulta.updateEstat(EstatTipus.Pendent);
		} else if ("0002".equals(resultat.getEstatCodi())) {
			consulta.updateEstat(EstatTipus.Processant);
		} else if ("0003".equals(resultat.getEstatCodi())) {
			consulta.updateEstat(EstatTipus.Tramitada);
		} else if ("0004".equals(resultat.getEstatCodi())) {
			consulta.updateEstat(EstatTipus.Processant);
		}
		if (accioParams != null) {
			accioParams.put("idPeticion", consulta.getScspPeticionId());
			accioParams.put("idSolicitud", consulta.getScspSolicitudId());
			accioParams.put("estat", "[" + resultat.getEstatCodi() + "] " + resultat.getEstatDescripcio());
			if (error != null) {
				accioParams.put("error", error);
			}
		}
	}

	private void updateEstatConsultaError(
			Consulta consulta,
			String error) {
		consulta.updateEstat(EstatTipus.Error);
		consulta.updateEstatError(error);
	}*/

	private Date configurarDataFiPerFiltre(Date dataFi) {
		if (dataFi == null)
			return null;
		Calendar cal = Calendar.getInstance();
		cal.setTime(dataFi);
		cal.set(Calendar.HOUR_OF_DAY, 23);
		cal.set(Calendar.MINUTE, 59);
		cal.set(Calendar.SECOND, 59);
		cal.set(Calendar.MILLISECOND, 999);
		return cal.getTime();
	}

	private int[] getRandomIndexesFromList(
			List<?> list,
			int numIndexes) {
		int[] indexes = new int[numIndexes];
		for (int i = 0; i < numIndexes; i++) {
			int randomNum;
			boolean existeix;
			do {
				randomNum = new Random().nextInt(list.size());
				existeix = false;
				for (int j = 0; j < i; j++) {
					if (indexes[j] == randomNum)
						existeix = true;
				}
			} while (existeix);
			indexes[i] = randomNum;
		}
		Arrays.sort(indexes);
		return indexes;
	}

    /*private long getCountFromCarregues(
			CarregaDto carrega,
			List<CarregaDto> carregues,
			boolean web) {
		int index = carregues.indexOf(carrega);
		if (index != -1) {
			CarregaDto carregaTrobada = carregues.get(index);
			return web ? carregaTrobada.getCountWeb() : carregaTrobada.getCountRecobriment();
		} else {
			return 0;
		}
	}*/

	private boolean propertiesCopiades = false;

	private void copiarPropertiesToDb() {
		if (!propertiesCopiades) {
			getScspHelper().copiarPropertiesToDb(
					PropertiesHelper.getProperties());
			propertiesCopiades = true;
		}
	}

	private boolean isAdministrador(Authentication auth) {
		if (auth == null || auth.getAuthorities() == null) {
			return false;
		}
		for (GrantedAuthority authority: auth.getAuthorities()) {
			if (authority != null && ROLE_ADMIN.equals(authority.getAuthority())) {
				return true;
			}
		}
		return false;
	}

	private ScspHelper getScspHelper() {
		if (scspHelper == null) {
			scspHelper = new ScspHelper(
					applicationContext,
					messageSource);
		}
		return scspHelper;
	}

	private PollingTask getPollingTask() {
		return applicationContext.getBean("pollingTimerTask", PollingTask.class);
	}

	private Object getJustificantLockForConsulta(Consulta consulta) {
		Long id = consulta.getId();
		if (!justificantLocks.containsKey(id)) {
			justificantLocks.put(id, new Object());
		}
		return justificantLocks.get(id);
	}

	private void releaseJustificantLockForConsulta(Consulta consulta) {
		Long id = consulta.getId();
		if (justificantLocks.containsKey(id)) {
			justificantLocks.remove(id);
		}
	}

    private ConsultaDto processarConsultaScspException(
			ConsultaScspException ex,
			Consulta conslt,
			String accioDescripcio,
			Map<String, String> accioParams,
			long t0) throws ConsultaScspException {
		if (conslt != null && ex instanceof ConsultaScspComunicacioException || ex instanceof ConsultaScspRespostaException) {
			Usuari usuariActual = usuariHelper.getUsuariAutenticat();
			if (usuariActual != null) {
				log.info("[CNS_ERR] L'usuari '" + usuariActual.getCodi() + "' amb idioma '" + usuariActual.getIdioma() + "' ha ralitzat una consulta que ha donat error.");
			}
			Locale locale = usuariActual != null && usuariActual.getIdioma() != null ? new Locale(usuariActual.getIdioma().toLowerCase()) : new Locale("ca");
			log.info("[CNS_ERR] S'utilitza el locale '" + locale.toString() + "' per a generar el missatge d'error.");
			String error = generateErrorMessage(ex, locale);
			peticioScspHelper.updateEstatConsultaError(
					conslt,
					error);
			Consulta saved = consultaRepository.save(conslt);
			consultaHelper.propagaCanviConsulta(saved);
			integracioHelper.addAccioError(
					conslt.getScspPeticionId(),
					IntegracioHelper.INTCODI_SERVEIS_SCSP,
					accioDescripcio,
					accioParams,
					IntegracioAccioTipusEnumDto.ENVIAMENT,
					System.currentTimeMillis() - t0,
					error,
					ex,
					IntegracioHelper.codiEntitat(conslt.getEntitat()));
			ConsultaDto resposta = dtoMappingHelper.getMapperFacade().map(
					saved,
					ConsultaDto.class);
			resposta.setRespostaEstadoCodigo("ERROR");
			resposta.setRespostaEstadoError(error);
			return resposta;
		} else {
			throw ex;
		}
	}

	private String generateErrorMessage(Throwable throwable, Locale locale) {
		String error;
		if (throwable.getCause() != null && throwable.getCause() instanceof es.scsp.common.exceptions.ScspException) {
			es.scsp.common.exceptions.ScspException scspException = (es.scsp.common.exceptions.ScspException) throwable.getCause();
			String codi = scspException.getScspCode();
			String msg = scspException.getMessage();
			String detall = ERROR_SEPARADOR + scspException.getMessage();
			switch (scspException.getScspCode()) {
				case "0001":
					error = messageSource.getMessage("consulta.scsp.processar.error.0001", new Object[] {codi}, locale);
					break;
				case "0002":
					error = messageSource.getMessage("consulta.scsp.processar.error.0002", new Object[] {codi}, locale);
					break;
				case "0003":
					error = messageSource.getMessage("consulta.scsp.processar.error.0003", new Object[] {codi}, locale);
					break;
				case "0101":
				case "0102":
					error = messageSource.getMessage("consulta.scsp.processar.error.0102", new Object[] {codi}, locale) + detall;
					break;
				case "0103":
				case "0201":
				case "0202":
				case "0203":
				case "0204":
				case "0205":
				case "0206":
				case "0207":
				case "0208":
				case "0209":
				case "0210":
				case "0211":
				case "0212":
				case "0213":
				case "0214":
				case "0215":
				case "0216":
				case "0217":
				case "0218":
				case "0219":
				case "0220":
				case "0221":
				case "0222":
				case "0223":
				case "0224":
					error = messageSource.getMessage("consulta.scsp.processar.error.0224", new Object[] {codi, msg}, locale);
					break;
				case "0225":
					error = messageSource.getMessage("consulta.scsp.processar.error.0225", new Object[] {codi}, locale) + detall;
					break;
				case "0226":
					error = messageSource.getMessage("consulta.scsp.processar.error.0226", new Object[] {codi}, locale) + detall;
					break;
				case "0227":
					error = messageSource.getMessage("consulta.scsp.processar.error.0227", new Object[] {codi, getError227(msg, locale)}, locale) + detall;
					break;
				case "0228":
					error = messageSource.getMessage("consulta.scsp.processar.error.0228", new Object[] {codi}, locale) + detall;
					break;
				case "0229":
					error = messageSource.getMessage("consulta.scsp.processar.error.0229", new Object[] {codi}, locale) + detall;
					break;
				case "0230":
					error = messageSource.getMessage("consulta.scsp.processar.error.0230", new Object[] {codi}, locale) + detall;
					break;
				case "0231":
					error = messageSource.getMessage("consulta.scsp.processar.error.0231", new Object[] {codi}, locale) + detall;
					break;
				case "0232":
					error = messageSource.getMessage("consulta.scsp.processar.error.0232", new Object[] {codi}, locale) + detall;
					break;
				case "0233":
					error = messageSource.getMessage("consulta.scsp.processar.error.0233", new Object[] {codi}, locale) + detall;
					break;
				case "0234":
					error = messageSource.getMessage("consulta.scsp.processar.error.0234", new Object[] {codi}, locale) + detall;
					break;
				case "0235":
					error = messageSource.getMessage("consulta.scsp.processar.error.0235", new Object[] {codi}, locale) + detall;
					break;
				case "0236":
					error = messageSource.getMessage("consulta.scsp.processar.error.0236", new Object[] {codi}, locale) + detall;
					break;
				case "0237":
					error = messageSource.getMessage("consulta.scsp.processar.error.0237", new Object[] {codi}, locale) + detall;
					break;
				case "0238":
					error = messageSource.getMessage("consulta.scsp.processar.error.0238", new Object[] {codi}, locale) + detall;
					break;
				case "0239":
					error = messageSource.getMessage("consulta.scsp.processar.error.0239", new Object[] {codi}, locale) + detall;
					break;
				case "0240":
					error = messageSource.getMessage("consulta.scsp.processar.error.0240", new Object[] {codi}, locale) + detall;
					break;
				case "0241":
					error = messageSource.getMessage("consulta.scsp.processar.error.0241", new Object[] {codi}, locale) + detall;
					break;
				case "0242":
					error = messageSource.getMessage("consulta.scsp.processar.error.0242", new Object[] {codi, getError242(msg, locale)}, locale) + detall;
					break;
				case "0243":
					error = messageSource.getMessage("consulta.scsp.processar.error.0243", new Object[] {codi}, locale) + detall;
					break;
				case "0244":
					error = messageSource.getMessage("consulta.scsp.processar.error.0244", new Object[] {codi}, locale) + detall;
					break;
				case "0245":
					error = messageSource.getMessage("consulta.scsp.processar.error.0245", new Object[] {codi}, locale) + detall;
					break;
				case "0246":
					error = messageSource.getMessage("consulta.scsp.processar.error.0246", new Object[] {codi}, locale) + detall;
					break;
				case "0247":
					error = messageSource.getMessage("consulta.scsp.processar.error.0247", new Object[] {codi}, locale) + detall;
					break;
				case "0248":
					error = messageSource.getMessage("consulta.scsp.processar.error.0248", new Object[] {codi}, locale) + detall;
					break;
				case "0249":
					error = messageSource.getMessage("consulta.scsp.processar.error.0249", new Object[] {codi}, locale) + detall;
					break;
				case "0250":
					error = messageSource.getMessage("consulta.scsp.processar.error.0250", new Object[] {codi}, locale) + detall;
					break;
				case "0251":
					error = messageSource.getMessage("consulta.scsp.processar.error.0251", new Object[] {codi}, locale) + detall;
					break;
				case "0252":
					error = messageSource.getMessage("consulta.scsp.processar.error.0252", new Object[] {codi, getError252(msg, locale)}, locale) + detall;
					break;
				case "0253":
					error = messageSource.getMessage("consulta.scsp.processar.error.0253", new Object[] {codi}, locale) + detall;
					break;
				case "0254":
					error = messageSource.getMessage("consulta.scsp.processar.error.0254", new Object[] {codi, getError254(msg, locale)}, locale) + detall;
					break;
				case "0255":
					error = messageSource.getMessage("consulta.scsp.processar.error.0255", new Object[] {codi}, locale) + detall;
					break;
				case "0256":
					error = messageSource.getMessage("consulta.scsp.processar.error.0256", new Object[] {codi}, locale) + detall;
					break;
				case "0257":
					error = messageSource.getMessage("consulta.scsp.processar.error.0257", new Object[] {codi}, locale) + detall;
					break;
				case "0258":
					error = messageSource.getMessage("consulta.scsp.processar.error.0258", new Object[] {codi}, locale) + detall;
					break;
				case "0259":
					error = messageSource.getMessage("consulta.scsp.processar.error.0259", new Object[] {codi}, locale) + detall;
					break;
				case "0301":
					error = messageSource.getMessage("consulta.scsp.processar.error.0301", new Object[] {codi}, locale) + detall;
					break;
				case "0302":
					error = messageSource.getMessage("consulta.scsp.processar.error.0302", new Object[] {codi}, locale) + detall;
					break;
				case ScspHelper.CODI_ERROR_NAMESPACE_DADES_ESPECIFIQUES:
					error = messageSource.getMessage("consulta.scsp.processar.error.namespace.dades.especifiques", new Object[] {codi}, locale) + detall;
					break;
				case "0303":
					error = messageSource.getMessage("consulta.scsp.processar.error.0303", new Object[] {codi}, locale) + detall;
					break;
				case "0304":
					error = messageSource.getMessage("consulta.scsp.processar.error.0304", new Object[] {codi}, locale) + detall;
					break;
				case "0305":
					error = messageSource.getMessage("consulta.scsp.processar.error.0305", new Object[] {codi}, locale) + detall;
					break;
				case "0306":
					error = messageSource.getMessage("consulta.scsp.processar.error.0306", new Object[] {codi}, locale) + detall;
					break;
				case "0307":
					error = messageSource.getMessage("consulta.scsp.processar.error.0307", new Object[] {codi}, locale) + detall;
					break;
				case "0308":
					error = messageSource.getMessage("consulta.scsp.processar.error.0308", new Object[] {codi}, locale) + detall;
					break;
				case "0309":
					error = messageSource.getMessage("consulta.scsp.processar.error.0309", new Object[] {codi}, locale) + detall;
					break;
				case "0310":
					error = messageSource.getMessage("consulta.scsp.processar.error.0310", new Object[] {codi}, locale) + detall;
					break;
				case "0311":
					error = messageSource.getMessage("consulta.scsp.processar.error.0311", new Object[] {codi}, locale) + detall;
					break;
				case "0312":
					error = messageSource.getMessage("consulta.scsp.processar.error.0312", new Object[] {codi}, locale) + detall;
					break;
				case "0313":
					error = messageSource.getMessage("consulta.scsp.processar.error.0313", new Object[] {codi}, locale) + detall;
					break;
				case "0314":
					error = messageSource.getMessage("consulta.scsp.processar.error.0314", new Object[] {codi}, locale) + detall;
					break;
				case "0315":
					error = messageSource.getMessage("consulta.scsp.processar.error.0315", new Object[] {codi}, locale) + detall;
					break;
				case "0316":
					error = messageSource.getMessage("consulta.scsp.processar.error.0316", new Object[] {codi}, locale) + detall;
					break;
				case "0317":
					error = messageSource.getMessage("consulta.scsp.processar.error.0317", new Object[] {codi}, locale) + detall;
					break;
				case "0318":
					error = messageSource.getMessage("consulta.scsp.processar.error.0318", new Object[] {codi}, locale) + detall;
					break;
				case "0319":
					error = messageSource.getMessage("consulta.scsp.processar.error.0319", new Object[] {codi}, locale) + detall;
					break;
				case "0320":
					error = messageSource.getMessage("consulta.scsp.processar.error.0320", new Object[] {codi}, locale) + detall;
					break;
				case "0321":
					error = messageSource.getMessage("consulta.scsp.processar.error.0321", new Object[] {codi}, locale) + detall;
					break;
				case "0322":
					error = messageSource.getMessage("consulta.scsp.processar.error.0322", new Object[] {codi}, locale) + detall;
					break;
				case "0323":
					error = messageSource.getMessage("consulta.scsp.processar.error.0323", new Object[] {codi}, locale) + detall;
					break;
				case "0324":
					error = messageSource.getMessage("consulta.scsp.processar.error.0324", new Object[] {codi}, locale) + detall;
					break;
				case "0325":
					error = messageSource.getMessage("consulta.scsp.processar.error.0325", new Object[] {codi}, locale) + detall;
					break;
				case "0326":
					error = messageSource.getMessage("consulta.scsp.processar.error.0326", new Object[] {codi}, locale) + detall;
					break;
				case "0327":
					error = messageSource.getMessage("consulta.scsp.processar.error.0327", new Object[] {codi}, locale) + detall;
					break;
				case "0328":
					error = messageSource.getMessage("consulta.scsp.processar.error.0328", new Object[] {codi}, locale) + detall;
					break;
				case "0329":
					error = messageSource.getMessage("consulta.scsp.processar.error.0329", new Object[] {codi}, locale) + detall;
					break;
				case "0330":
					error = messageSource.getMessage("consulta.scsp.processar.error.0330", new Object[] {codi}, locale) + detall;
					break;
				case "0331":
					error = messageSource.getMessage("consulta.scsp.processar.error.0331", new Object[] {codi}, locale) + detall;
					break;
				case "0332":
					error = messageSource.getMessage("consulta.scsp.processar.error.0332", new Object[] {codi}, locale) + detall;
					break;
				case "0350":
					error = messageSource.getMessage("consulta.scsp.processar.error.0350", new Object[] {codi}, locale) + detall;
					break;
				case "0401":
					error = messageSource.getMessage("consulta.scsp.processar.error.0401", new Object[] {codi, getError401(msg, locale)}, locale) + detall;
					break;
				case "0402":
					error = messageSource.getMessage("consulta.scsp.processar.error.0402", new Object[] {codi, getError402(msg, locale)}, locale) + detall;
					break;
				case "0403":
					error = messageSource.getMessage("consulta.scsp.processar.error.0403", new Object[] {codi}, locale) + detall;
					break;
				case "0404":
					error = messageSource.getMessage("consulta.scsp.processar.error.0404", new Object[] {codi}, locale) + detall;
					break;
				case "0405":
					error = messageSource.getMessage("consulta.scsp.processar.error.0405", new Object[] {codi}, locale) + detall;
					break;
				case "0406":
					error = messageSource.getMessage("consulta.scsp.processar.error.0406", new Object[] {codi}, locale) + detall;
					break;
//				case "0407":
//				case "0408":
//				case "0409":
//				case "0410":
//				case "0418":
//					error = "[" + codi + "] " + msg;
//					break;
				case "0411":
					error = messageSource.getMessage("consulta.scsp.processar.error.0411", new Object[] {codi}, locale) + detall;
					break;
				case "0412":
					error = messageSource.getMessage("consulta.scsp.processar.error.0412", new Object[] {codi}, locale) + detall;
					break;
				case "0413":
					error = messageSource.getMessage("consulta.scsp.processar.error.0413", new Object[] {codi}, locale) + detall;
					break;
				case "0414":
					error = messageSource.getMessage("consulta.scsp.processar.error.0414", new Object[] {codi}, locale) + detall;
					break;
				case "0415":
					error = messageSource.getMessage("consulta.scsp.processar.error.0415", new Object[] {codi}, locale) + detall;
					break;
				case "0416":
					// TODO: posar el nombre màxim de sol·licitus per a cada servei
					error = messageSource.getMessage("consulta.scsp.processar.error.0416", new Object[] {codi}, locale) + detall;
					break;
				case "0417":
					error = messageSource.getMessage("consulta.scsp.processar.error.0417", new Object[] {codi}, locale) + detall;
					break;
				case "0419":
					error = messageSource.getMessage("consulta.scsp.processar.error.0419", new Object[] {codi}, locale) + detall;
					break;
				case "0501":
					error = messageSource.getMessage("consulta.scsp.processar.error.0501", new Object[] {codi}, locale) + detall;
					break;
				case "0502":
					error = messageSource.getMessage("consulta.scsp.processar.error.0502", new Object[] {codi}, locale) + detall;
					break;
				case "0503":
					error = messageSource.getMessage("consulta.scsp.processar.error.0503", new Object[] {codi}, locale) + detall;
					break;
				case "0504":
					error = messageSource.getMessage("consulta.scsp.processar.error.0504", new Object[] {codi}, locale) + detall;
					break;
//				case "0505":
//				case "0506":
//				case "0507":
//				case "0508":
//				case "0509":
//				case "0510":
//				case "0511":
//					error = "[" + codi + "] " + msg;
//					break;
				case "0512":
					error = messageSource.getMessage("consulta.scsp.processar.error.0512", new Object[] {codi}, locale) + detall;
					break;
				case "0513":
					error = messageSource.getMessage("consulta.scsp.processar.error.0513", new Object[] {codi}, locale) + detall;
					break;
				case "0514":
					error = messageSource.getMessage("consulta.scsp.processar.error.0514", new Object[] {codi}, locale) + detall;
					break;
				case "0901":
					error = messageSource.getMessage("consulta.scsp.processar.error.0901", new Object[] {codi}, locale) + detall;
					break;
				case "0902":
					error = messageSource.getMessage("consulta.scsp.processar.error.0902", new Object[] {codi}, locale) + detall;
					break;
				case "0903":
					error = messageSource.getMessage("consulta.scsp.processar.error.0903", new Object[] {codi}, locale) + detall;
					break;
				case "0904":
					error = messageSource.getMessage("consulta.scsp.processar.error.0904", new Object[] {codi}, locale) + detall;
					break;
				default:
					error = "[" + codi + "] " + msg;
					break;
			}

		} else if (throwable.getCause() != null && throwable.getCause() instanceof SOAPFaultException) {
			SOAPFaultException soapFaultException = (SOAPFaultException) throwable.getCause();
			error = "[" + soapFaultException.getFault().getFaultCode() + "]" + soapFaultException.getFault().getFaultString();
		} else {
			error = throwable.getMessage();
		}
		return error;
	}

	private String getError402(String message, Locale locale) {
		if (message == null) return messageSource.getMessage("consulta.scsp.processar.suberror.buid", null, locale);
		else if (message.startsWith("Falta informar campo obligatorio")) return message.length() > 32 ? message.substring(32) : messageSource.getMessage("consulta.scsp.processar.suberror.sense.informacio", null, locale);
		else return message;
	}

	private String getError401(String message, Locale locale) {
		if (message == null) return messageSource.getMessage("consulta.scsp.processar.suberror.buid", null, locale);
		else if (message.contains("cvc-")) return message.substring(message.indexOf(":"));
		else return message;
	}

	private String getError227(String message, Locale locale) {
		if (message == null) return messageSource.getMessage("consulta.scsp.processar.suberror.buid", null, locale);
		else if (message.contains("Connection refused")) return messageSource.getMessage("consulta.scsp.processar.suberror.0227.connection.refused", null, locale);
		else if (message.contains("text/html") && message.contains("j_security")) return messageSource.getMessage("consulta.scsp.processar.suberror.0227.autenticacio", null, locale);
		else if (message.contains("HTTP") &&  message.contains("404")) return messageSource.getMessage("consulta.scsp.processar.suberror.0227.404", null, locale);
		else if (message.contains("HTTP") &&  message.contains("502")) return messageSource.getMessage("consulta.scsp.processar.suberror.0227.502", null, locale);
		else if (message.contains("HTTP") &&  message.contains("503")) return messageSource.getMessage("consulta.scsp.processar.suberror.0227.503", null, locale);
		else if (message.contains("HTTP") &&  message.contains("500")) return messageSource.getMessage("consulta.scsp.processar.suberror.0227.500", null, locale);
		else if (message.contains("Host unreachable")) return messageSource.getMessage("consulta.scsp.processar.suberror.0227.host.unreachable", null, locale);
		else if (message.contains("[0254]")) return messageSource.getMessage("consulta.scsp.processar.suberror.0227.0254", null, locale);
		else if (message.contains("\"code\":233")) return messageSource.getMessage("consulta.scsp.processar.suberror.0227.0233", null, locale);
		else if (message.startsWith("El servidor ha devuelto un mensaje SOAP Fault. Error al generar la respuesta. BackofficeException:")) return message.length() > 98 ? message.substring(98) : messageSource.getMessage("consulta.scsp.processar.suberror.sense.informacio", null, locale);
		else if (message.startsWith("El servidor ha devuelto un mensaje SOAP Fault.")) return message.length() > 46 ? message.substring(46) : messageSource.getMessage("consulta.scsp.processar.suberror.sense.informacio", null, locale);
		else return message;
	}

	private String getError242(String message, Locale locale) {
		if (message == null) return messageSource.getMessage("consulta.scsp.processar.suberror.buid", null, locale);
		else if (message.contains("La estructura del fichero recibido no corresponde con el esquema")) return messageSource.getMessage("consulta.scsp.processar.suberror.0242.estructura", null, locale);
		else if (message.contains("Organismo no autorizado")) return messageSource.getMessage("consulta.scsp.processar.suberror.0242.organ.permis", null, locale);
		else if (message.contains("Tiempo de espera superado")) return messageSource.getMessage("consulta.scsp.processar.suberror.0242.timeout", null, locale);
		else if (message.startsWith("El servidor ha devuelto un mensaje SOAP Fault. Error Genérico devuelto por el BackOffice")) return message.length() > 88 ? message.substring(88) : messageSource.getMessage("consulta.scsp.processar.suberror.sense.informacio", null, locale);
		else if (message.startsWith("El servidor ha devuelto un mensaje SOAP Fault.")) return message.length() > 46 ? message.substring(46) : messageSource.getMessage("consulta.scsp.processar.suberror.sense.informacio", null, locale);
		else return message;

	}

	private String getError252(String message, Locale locale) {
		if (message == null) return messageSource.getMessage("consulta.scsp.processar.suberror.buid", null, locale);
		else if (message.startsWith("El servidor ha devuelto un mensaje SOAP Fault.")) return message.length() > 46 ? message.substring(46) : messageSource.getMessage("consulta.scsp.processar.suberror.sense.informacio", null, locale);
		else return message;
	}

    // ZIP descarrega de missatges XML de CORE_TOKEN_DATA per Administrador
 	@Override
 	@Transactional(readOnly = true)
 	public FitxerDto descarregarXmlTokensZip(Long id) throws ConsultaNotFoundException {
 		Consulta consulta = consultaRepository.findById(id).orElse(null);
 		if (consulta == null) {
 			throw new ConsultaNotFoundException();
 		}
 		String idPeticion = consulta.getScspPeticionId();
 		try {
 		    List<ScspToken> tokens = tokenRepository.findByIdPeticionOrderByTipoMensajeAsc(idPeticion);
            if (tokens.isEmpty()) {
                return null;
            }
 			ByteArrayOutputStream baos = new ByteArrayOutputStream();
 			ZipOutputStream zos = new ZipOutputStream(baos);
 			Map<Integer, Integer> counters = new HashMap<Integer, Integer>();
 			for (ScspToken t : tokens) {
 				String folder = mapTipoMensajeFolder(t.getTipoMensaje());
 				Integer count = counters.get(t.getTipoMensaje());
 				if (count == null) count = 0;
 				counters.put(t.getTipoMensaje(), new Integer(count.intValue() + 1));
 				String filename;
 				if (count.intValue() == 0) filename = folder + "/" + folder + ".xml"; else filename = folder + "/" + folder + "_" + count.intValue() + ".xml";
 				zos.putNextEntry(new ZipEntry(filename));
 				byte[] data = (t.getDatos() != null ? t.getDatos().getBytes("UTF-8") : new byte[0]);
 				zos.write(data);
 				zos.closeEntry();
 			}
 			zos.close();
 			FitxerDto fitxer = new FitxerDto();
 			fitxer.setNom("XML_" + idPeticion + ".zip");
 			fitxer.setContingut(baos.toByteArray());
 			return fitxer;
 		} catch (Exception e) {
            log.error("Error descarregant fitxer XML de tokens", e);
            // TODO: Llençar excepció
 			try {
 				ByteArrayOutputStream baos = new ByteArrayOutputStream();
 				ZipOutputStream zos = new ZipOutputStream(baos);
 				zos.close();
 				FitxerDto fitxer = new FitxerDto();
 				fitxer.setNom("XML_" + idPeticion + ".zip");
 				fitxer.setContingut(baos.toByteArray());
 				return fitxer;
 			} catch (Exception ignore) {}
 			return null;
 		}
 	}

 	private String mapTipoMensajeFolder(Integer tipo) {
 		if (tipo == null) return "altres";
 		if (tipo.intValue() == ScspTokenId.PETICION.intValue()) return "peticion";
 		else if (tipo.intValue() == ScspTokenId.CONFIRMACION_PETICION.intValue()) return "confirmacion-peticion";
 		else if (tipo.intValue() == ScspTokenId.SOLICITUD_RESPUESTA.intValue()) return "solicitud-respuesta";
 		else if (tipo.intValue() == ScspTokenId.RESPUESTA.intValue()) return "respuesta";
 		else if (tipo.intValue() == ScspTokenId.FAULT.intValue()) return "fault";
 		else return "altres";
 	}

	private String getError254(String message, Locale locale) {
		if (message == null) return messageSource.getMessage("consulta.scsp.processar.suberror.buid", null, locale);
		else if (message.startsWith("El servidor ha devuelto un mensaje SOAP Fault. No se ha aportado la información mínima necesaria para tramitar la petición")) return message.length() > 123 ? message.substring(123) : messageSource.getMessage("consulta.scsp.processar.suberror.sense.informacio", null, locale);
		else return message;
	}

	@Override
	public Map<String, Integer> countConsultaRecobrimentFromUser(String user) {
		Map<String, Integer> result = new HashMap<String, Integer>();

		LocalDateTime now = LocalDateTime.now();
		LocalDateTime inicioMinuto = now.minusSeconds(60);
		LocalDateTime finMinuto = now;

		Integer conteoMinuto = consultaRepository.countConsultaRecobrimentFromUser(user, toDate(inicioMinuto), toDate(finMinuto));
		result.put("minut", conteoMinuto);

		LocalDateTime inicioDia = now.toLocalDate().atStartOfDay();
		LocalDateTime finDia = inicioDia.plusDays(1).minusNanos(1);

		Integer conteoDia = consultaRepository.countConsultaRecobrimentFromUser(user, toDate(inicioDia), toDate(finDia));
		result.put("dia", conteoDia);
		return result;
	}

	public static Date toDate(LocalDateTime ldt) {
		return Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant());
	}
}
