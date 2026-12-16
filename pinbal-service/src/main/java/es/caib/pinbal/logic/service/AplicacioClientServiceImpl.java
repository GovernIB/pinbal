package es.caib.pinbal.logic.service;

import es.caib.pinbal.logic.helper.DtoMappingHelper;
import es.caib.pinbal.logic.intf.dto.AplicacioClientApiEnumDto;
import es.caib.pinbal.logic.intf.dto.AplicacioClientDto;
import es.caib.pinbal.logic.intf.service.AplicacioClientService;
import es.caib.pinbal.persist.entity.AplicacioClient;
import es.caib.pinbal.persist.repository.AplicacioClientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Date;

/**
 * Implementació del registre d'aplicacions client del recobriment (#368).
 *
 * El registre no ha de fer fallar mai la petició de l'aplicació: qualsevol error es
 * registra al log i s'ignora.
 *
 * @author Límit Tecnologies
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class AplicacioClientServiceImpl implements AplicacioClientService {

	/** Valor que es desa quan la petició no porta capçalera User-Agent. */
	public static final String CLIENT_DESCONEGUT = "-";

	private final AplicacioClientRepository aplicacioClientRepository;
	private final DtoMappingHelper dtoMappingHelper;
	private final PlatformTransactionManager transactionManager;

	@Override
	public void registrarPeticio(
			AplicacioClientApiEnumDto api,
			String client,
			String ip,
			boolean error) {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || auth.getName() == null || api == null) {
			return;
		}
		String usuariCodi = truncar(auth.getName(), AplicacioClient.USUARI_CODI_MAX);
		String clientNet = normalitzarClient(client);
		String ipNeta = truncar(ip, AplicacioClient.IP_MAX);
		Date ara = new Date();
		try {
			if (actualitzar(usuariCodi, api, clientNet, ipNeta, error, ara)) {
				return;
			}
			try {
				nouTransaccio().executeWithoutResult(status -> aplicacioClientRepository.saveAndFlush(
						AplicacioClient.nova(usuariCodi, api, clientNet, ipNeta, error, ara)));
			} catch (DataIntegrityViolationException ex) {
				// Una altra petició concurrent l'ha creada just abans: s'actualitza.
				actualitzar(usuariCodi, api, clientNet, ipNeta, error, ara);
			}
		} catch (Exception ex) {
			log.warn("No s'ha pogut registrar la petició de l'aplicació client (usuari={}, api={}, client={}): {}",
					usuariCodi, api, clientNet, ex.getMessage());
		}
	}

	@Transactional(readOnly = true)
	@Override
	public Page<AplicacioClientDto> findAmbFiltrePaginat(
			String text,
			AplicacioClientApiEnumDto api,
			Pageable pageable) {
		boolean esNullText = text == null || text.trim().isEmpty();
		Page<AplicacioClient> pagina = aplicacioClientRepository.findByFiltre(
				esNullText,
				esNullText ? "" : "%" + text.trim() + "%",
				api == null,
				api,
				pageable);
		return dtoMappingHelper.pageEntities2pageDto(pagina, AplicacioClientDto.class, pageable);
	}

	private boolean actualitzar(
			String usuariCodi,
			AplicacioClientApiEnumDto api,
			String client,
			String ip,
			boolean error,
			Date data) {
		Integer files = nouTransaccio().execute(status -> error
				? aplicacioClientRepository.registrarPeticioError(usuariCodi, api, client, ip, data)
				: aplicacioClientRepository.registrarPeticioOk(usuariCodi, api, client, ip, data));
		return files != null && files > 0;
	}

	private TransactionTemplate nouTransaccio() {
		TransactionTemplate template = new TransactionTemplate(transactionManager);
		template.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
		return template;
	}

	static String normalitzarClient(String client) {
		if (client == null || client.trim().isEmpty()) {
			return CLIENT_DESCONEGUT;
		}
		return truncar(client.trim(), AplicacioClient.CLIENT_MAX);
	}

	private static String truncar(String valor, int max) {
		if (valor == null) {
			return null;
		}
		return valor.length() > max ? valor.substring(0, max) : valor;
	}

}
