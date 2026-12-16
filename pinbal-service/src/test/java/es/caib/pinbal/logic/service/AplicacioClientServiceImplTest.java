package es.caib.pinbal.logic.service;

import es.caib.pinbal.logic.helper.DtoMappingHelper;
import es.caib.pinbal.logic.intf.dto.AplicacioClientApiEnumDto;
import es.caib.pinbal.logic.intf.dto.AplicacioClientDto;
import es.caib.pinbal.persist.entity.AplicacioClient;
import es.caib.pinbal.persist.repository.AplicacioClientRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.PlatformTransactionManager;

import java.util.Collections;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AplicacioClientServiceImplTest {

	private static final String USUARI = "app_client";
	private static final String UA = "pinbal-client/2.0.2";

	@Mock
	private AplicacioClientRepository aplicacioClientRepository;
	@Mock
	private DtoMappingHelper dtoMappingHelper;
	@Mock
	private PlatformTransactionManager transactionManager;

	@InjectMocks
	private AplicacioClientServiceImpl service;

	@BeforeEach
	public void setUp() {
		SecurityContextHolder.getContext().setAuthentication(
				new UsernamePasswordAuthenticationToken(USUARI, "N/A", Collections.emptyList()));
	}

	@AfterEach
	public void tearDown() {
		SecurityContextHolder.clearContext();
	}

	@Test
	public void connexioExistent_nomesActualitza() {
		when(aplicacioClientRepository.registrarPeticioOk(eq(USUARI), eq(AplicacioClientApiEnumDto.REST_V2), eq(UA), eq("10.0.0.1"), any(Date.class)))
				.thenReturn(1);

		service.registrarPeticio(AplicacioClientApiEnumDto.REST_V2, UA, "10.0.0.1", false);

		verify(aplicacioClientRepository, never()).saveAndFlush(any());
		verify(aplicacioClientRepository, never()).registrarPeticioError(anyString(), any(), anyString(), anyString(), any());
	}

	@Test
	public void connexioNova_esCrea() {
		when(aplicacioClientRepository.registrarPeticioError(anyString(), any(), anyString(), anyString(), any(Date.class)))
				.thenReturn(0);

		service.registrarPeticio(AplicacioClientApiEnumDto.SOAP, UA, "10.0.0.1", true);

		ArgumentCaptor<AplicacioClient> captor = ArgumentCaptor.forClass(AplicacioClient.class);
		verify(aplicacioClientRepository).saveAndFlush(captor.capture());
		AplicacioClient nova = captor.getValue();
		assertEquals(USUARI, nova.getUsuariCodi());
		assertEquals(AplicacioClientApiEnumDto.SOAP, nova.getApi());
		assertEquals(UA, nova.getClient());
		assertEquals("10.0.0.1", nova.getDarreraIp());
		assertEquals(1L, nova.getNumPeticions());
		assertEquals(1L, nova.getNumErrors());
		assertEquals(nova.getDataDarrera(), nova.getDataDarrerError());
	}

	@Test
	public void creacioConcurrent_tornaAActualitzar() {
		when(aplicacioClientRepository.registrarPeticioOk(anyString(), any(), anyString(), anyString(), any(Date.class)))
				.thenReturn(0, 1);
		when(aplicacioClientRepository.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("uk"));

		service.registrarPeticio(AplicacioClientApiEnumDto.REST_V1, UA, "10.0.0.1", false);

		verify(aplicacioClientRepository, times(2)).registrarPeticioOk(anyString(), any(), anyString(), anyString(), any(Date.class));
	}

	@Test
	public void errorDeBaseDeDades_noEsPropaga() {
		when(aplicacioClientRepository.registrarPeticioOk(anyString(), any(), anyString(), anyString(), any(Date.class)))
				.thenThrow(new RuntimeException("BD caiguda"));

		service.registrarPeticio(AplicacioClientApiEnumDto.REST_V2, UA, "10.0.0.1", false);
	}

	@Test
	public void senseUserAgent_esDesaComDesconegut() {
		when(aplicacioClientRepository.registrarPeticioOk(eq(USUARI), any(), eq(AplicacioClientServiceImpl.CLIENT_DESCONEGUT), any(), any(Date.class)))
				.thenReturn(1);

		service.registrarPeticio(AplicacioClientApiEnumDto.REST_V2, "  ", null, false);

		verify(aplicacioClientRepository).registrarPeticioOk(eq(USUARI), any(), eq("-"), any(), any(Date.class));
	}

	@Test
	public void userAgentLlarg_esTrunca() {
		StringBuilder llarg = new StringBuilder();
		for (int i = 0; i < 300; i++) {
			llarg.append('x');
		}
		assertEquals(AplicacioClient.CLIENT_MAX, AplicacioClientServiceImpl.normalitzarClient(llarg.toString()).length());
	}

	@Test
	public void senseAutenticacio_noRegistraRes() {
		SecurityContextHolder.clearContext();

		service.registrarPeticio(AplicacioClientApiEnumDto.REST_V2, UA, "10.0.0.1", false);

		verifyNoInteractions(aplicacioClientRepository);
	}

	@Test
	public void findAmbFiltrePaginat_passaElFiltreAmbComodins() {
		Pageable pageable = PageRequest.of(0, 10);
		Page<AplicacioClient> pagina = new PageImpl<>(Collections.emptyList(), pageable, 0);
		Page<AplicacioClientDto> resultat = new PageImpl<>(Collections.emptyList(), pageable, 0);
		when(aplicacioClientRepository.findByFiltre(false, "%app%", true, null, pageable)).thenReturn(pagina);
		when(dtoMappingHelper.pageEntities2pageDto(pagina, AplicacioClientDto.class, pageable)).thenReturn(resultat);

		assertSame(resultat, service.findAmbFiltrePaginat(" app ", null, pageable));
	}

	@Test
	public void findAmbFiltrePaginat_senseText() {
		Pageable pageable = PageRequest.of(0, 10);
		Page<AplicacioClient> pagina = new PageImpl<>(Collections.emptyList(), pageable, 0);
		when(aplicacioClientRepository.findByFiltre(true, "", false, AplicacioClientApiEnumDto.SOAP, pageable)).thenReturn(pagina);

		assertNull(service.findAmbFiltrePaginat(null, AplicacioClientApiEnumDto.SOAP, pageable));
	}

}
