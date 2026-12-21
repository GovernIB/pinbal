package es.caib.pinbal.logic.service;

import es.caib.pinbal.logic.helper.ConfigHelper;
import es.caib.pinbal.logic.helper.DtoMappingHelper;
import es.caib.pinbal.logic.helper.IntegracioHelper;
import es.caib.pinbal.logic.helper.PaginacioHelper;
import es.caib.pinbal.logic.intf.dto.IntegracioAccioDto;
import es.caib.pinbal.logic.intf.dto.IntegracioAccioEstatEnumDto;
import es.caib.pinbal.logic.intf.dto.IntegracioAccioParamDto;
import es.caib.pinbal.logic.intf.dto.IntegracioAccioTipusEnumDto;
import es.caib.pinbal.logic.intf.dto.IntegracioDto;
import es.caib.pinbal.logic.intf.dto.IntegracioFiltreDto;
import es.caib.pinbal.logic.intf.dto.PaginaDto;
import es.caib.pinbal.logic.intf.dto.PaginacioAmbOrdreDto;
import es.caib.pinbal.logic.intf.service.IntegracioAccioService;
import es.caib.pinbal.persist.entity.IntegracioAccioEntity;
import es.caib.pinbal.persist.entity.IntegracioAccioParamEntity;
import es.caib.pinbal.persist.repository.IntegracioAccioParamRepository;
import es.caib.pinbal.persist.repository.IntegracioAccioRepository;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.time.DateUtils;
import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RequiredArgsConstructor
@Service
public class IntegracioAccioServiceImpl implements IntegracioAccioService {

	private final IntegracioAccioRepository integracioAccioRepository;
	private final IntegracioAccioParamRepository integracioAccioParamRepository;

	private final DtoMappingHelper dtoMappingHelper;
	private final PaginacioHelper paginacioHelper;
	private final ConfigHelper configHelper;
	private final PlatformTransactionManager transactionManager;

	@Setter(onMethod_ = {@Autowired, @Lazy})
	private IntegracioHelper integracioHelper;


	@Transactional(propagation = Propagation.REQUIRES_NEW)
	@Override
	public IntegracioAccioDto create(IntegracioAccioDto integracioAccio) {
		logger.trace("Creant una nova integracioAccio (" +
				"integracioAccio=" + integracioAccio + ")");
		IntegracioAccioEntity entity = integracioAccioRepository.save(
				IntegracioAccioEntity.getBuilder(
						integracioAccio.getCodi(),
						integracioAccio.getIdPeticio(),
						integracioAccio.getData(),
						integracioAccio.getDescripcio(),
						integracioAccio.getTipus(),
						integracioAccio.getTempsResposta(),
						integracioAccio.getEstat(),
						integracioAccio.getErrorDescripcio(),
						integracioAccio.getExcepcioMessage(),
						integracioAccio.getExcepcioStacktrace())
						.codiUsuari(integracioAccio.getCodiUsuari())
						.codiEntitat(integracioAccio.getCodiEntitat())
						.build());
		for (IntegracioAccioParamDto paramDto : integracioAccio.getParametres()) {
			IntegracioAccioParamEntity paramEntity = IntegracioAccioParamEntity.getBuilder(
							entity,
							paramDto.getNom(),
							paramDto.getDescripcio()).build();
			paramEntity = integracioAccioParamRepository.save(paramEntity);
			entity.getParametres().add(paramEntity);
		}
		return dtoMappingHelper.convertir(
				entity,
				IntegracioAccioDto.class);
	}

	@Transactional(readOnly = true)
	@Override
	public PaginaDto<IntegracioAccioDto> findPaginat(PaginacioAmbOrdreDto paginacioParams, IntegracioFiltreDto integracioFiltreDto/*String codiMonitor*/) {
		logger.debug("Consulta de totes les monitorIntegracios paginades (" +
				"paginacioParams=" + paginacioParams + ")");
		Date dataInici = integracioFiltreDto.getDataInici();
		Date dataFi = integracioFiltreDto.getDataFi()!=null ? DateUtils.addDays(integracioFiltreDto.getDataFi(), 1) :null;
		boolean isDataIniciNull = dataInici == null;
		boolean isDataFiNull = dataFi == null;
		String codiMonitor = integracioFiltreDto.getCodi();
		String descripcio = integracioFiltreDto.getDescripcio();
		String idPeticio = integracioFiltreDto.getIdPeticio();
		String codiUsuari = integracioFiltreDto.getCodiUsuari();
		String codiEntitat = integracioFiltreDto.getCodiEntitat();
		IntegracioAccioEstatEnumDto estat = integracioFiltreDto.getEstat();
		IntegracioAccioTipusEnumDto tipus = integracioFiltreDto.getTipus();
		PaginaDto<IntegracioAccioDto> resposta;
		resposta = paginacioHelper.toPaginaDto(
				integracioAccioRepository.findByFiltrePaginat(
						codiMonitor,
						isDataIniciNull,
						dataInici,
						isDataFiNull,
						dataFi,
						descripcio == null || descripcio.isEmpty(),
						descripcio != null && !descripcio.isEmpty() ? descripcio : "",
						estat == null,
						estat != null ? estat : IntegracioAccioEstatEnumDto.OK,
						tipus == null,
						tipus,
						idPeticio == null || idPeticio.isEmpty(),
						idPeticio != null && !idPeticio.isEmpty() ? idPeticio : "",
						codiUsuari == null || codiUsuari.isEmpty(),
						codiUsuari,
						codiEntitat == null || codiEntitat.isEmpty(),
						codiEntitat,
						paginacioHelper.toSpringDataPageable(paginacioParams)),
				IntegracioAccioDto.class);
		return resposta;
	}

	@Transactional
	@Override
	public int delete(String codi) {
		logger.debug("Esborrant dades del monitor d'integració per la integració amb codi : " + codi);
		int n = 0;
		if (codi != null) {
			// Total
			n = integracioAccioRepository.countByCodi(codi);
			// Paràmetres
			integracioAccioParamRepository.deleteByIntegracioAccioCodi(codi);
			// Entrades
			integracioAccioRepository.deleteByCodiMonitor(codi);
		}
		return n;
	}

	@Transactional
	@Override
	public int deleteAll() {
		logger.debug("Esborrant totes les dades del monitor d'integració");
		// Total
		int n = integracioAccioRepository.countAll();
		// Paràmetres
		integracioAccioParamRepository.deleteAll();
		// Entrades
		integracioAccioRepository.deleteAll();
		return n;
	}


	@Override
	public int esborrarDadesAntigues(Date data) {
		logger.trace("Esborrant dades del monitor d'integració anteriors a : " + data);
		int total = 0;
		if (data != null) {
			total = integracioAccioRepository.countMonitorByDataBefore(data);
			integracioAccioParamRepository.deleteDataBefore(data);
			integracioAccioParamRepository.flush();
			integracioAccioRepository.deleteDataBefore(data);
		}
		return total;
	}

	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	@Override
	public void esborrarDadesAntigesMonitorIntegracio() {
		String diesAntiguitat = configHelper.getConfig("es.caib.pinbal.tasca.auto.exp.esborrar.monitor.dies.antiguitat", "30");
		int batchSize = configHelper.getConfigAsInt("es.caib.pinbal.tasca.auto.exp.esborrar.monitor.batch.size", 900);
		logger.debug("Execució de tasca programada d'esborrar dades del monitor d'integracions amb " + diesAntiguitat + " dies d'antiguitat (batch=" + batchSize + ").");
		try {
			int dies = Integer.parseInt(diesAntiguitat);
			Calendar c = new GregorianCalendar();
			c.setTime(new Date());
			c.add(Calendar.DATE, -dies);
			Date data = c.getTime();

			TransactionTemplate txTemplate = new TransactionTemplate(transactionManager);
			txTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);

			int totalDeleted = 0;
			int batch = 0;
			while (true) {
				List<Long> ids;
				String dialect = configHelper.getConfig("es.caib.pinbal.hibernate.dialect", "Oracle");
				if (dialect != null && dialect.toLowerCase().contains("postgres")) {
					ids = integracioAccioRepository.findIdsBatchBeforePostgres(data, batchSize);
				} else {
					ids = integracioAccioRepository.findIdsBatchBefore(data, batchSize);
				}
				if (ids == null || ids.isEmpty()) {
					break;
				}
				final java.util.List<Long> batchIds = ids;
				Integer deleted = txTemplate.execute(new TransactionCallback<Integer>() {
					@Override
					public Integer doInTransaction(TransactionStatus status) {
						// Esborrar primer els paràmetres per evitar FK violations
						integracioAccioParamRepository.deleteParamsByMonIntIds(batchIds);
						return integracioAccioRepository.deleteByIds(batchIds);
					}
				});
				totalDeleted += (deleted != null ? deleted : 0);
				batch++;
				if (batch % 10 == 0) {
					logger.debug("Esborrat batch {} ({} registres acumulats)", batch, totalDeleted);
				}
			}
			if (totalDeleted > 0) {
				logger.debug("{} dades de monitor d'integració antigues esborrades en {} batches.", totalDeleted, batch);
			} else {
				logger.debug("No s'han trobat dades de monitor d'integració a esborrar.");
			}
		} catch (Exception e) {
			logger.error("Error en la tasca d'esborrar dades antigues del monitor d'integracions", e);
		}
	}

	@Transactional(readOnly = true)
	@Override
	public Map<String, Integer> countErrors(int numeroHores) {
		DateTime date = new DateTime();
		long dataInici = date.getMillis() - (numeroHores * 60*60*1000);
		DateTime dataIniciDate = new DateTime(dataInici);

		Map<String, Integer> errors = new HashMap<String, Integer>();
		List<Object[]> resultats = integracioAccioRepository.countErrorsGroupByCodi(dataIniciDate.toDate());
		for (Object[] resultat : resultats) {
			errors.put(
					(String) resultat[0],
					((Long) resultat[1]).intValue());
		}
		return errors;
	}

	@Override
	public List<IntegracioDto> integracioFindAll() {
		logger.trace("Consultant les integracions");
		return integracioHelper.findAll();
	}

	@Override
	@Transactional(readOnly = true)
	public List<IntegracioDto> getAll() {
		List<IntegracioDto> integracions = integracioHelper.findAll();
		List<Object[]> objects = integracioAccioRepository.countErrorsGroupByCodi();
		for (IntegracioDto integracio : integracions) {
			for (Object[] object : objects) {
				if (integracio.getCodi().equals(object[0])) {
					integracio.setNumErrors(((Long) object[1]).intValue());
					break;
				}
			}
//			integracio.setNumErrors((int) integracioAccioRepository.countErrorsByCodi(integracio.getCodi()));
		}
		return integracions;
	}

	@Override
	@Transactional(readOnly = true)
	public IntegracioAccioDto findById(Long id) {
		IntegracioAccioEntity integracio = integracioAccioRepository.getOne(id);
		return dtoMappingHelper.convertir(
				integracio,
				IntegracioAccioDto.class);
	}

	private static final Logger logger = LoggerFactory.getLogger(IntegracioAccioServiceImpl.class);

}
