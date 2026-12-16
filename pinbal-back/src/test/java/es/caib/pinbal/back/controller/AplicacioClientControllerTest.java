package es.caib.pinbal.back.controller;

import es.caib.pinbal.back.command.AplicacioClientFiltreCommand;
import es.caib.pinbal.logic.intf.dto.AplicacioClientApiEnumDto;
import es.caib.pinbal.logic.intf.dto.AplicacioClientDto;
import es.caib.pinbal.logic.intf.service.AplicacioClientService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class AplicacioClientControllerTest {

	private AplicacioClientService aplicacioClientService;
	private AplicacioClientController controller;
	private HttpServletRequest request;
	private HttpSession session;

	@BeforeEach
	public void configurar() {
		aplicacioClientService = mock(AplicacioClientService.class);
		controller = new AplicacioClientController(aplicacioClientService);
		request = ControllerTestSupport.mockRequest();
		session = request.getSession();
	}

	@Test
	@SuppressWarnings("unchecked")
	public void getAmbAdministradorMostraElLlistatAmbElFiltreDeSessio() {
		when(request.isUserInRole("PBL_ADMIN")).thenReturn(true);
		AplicacioClientFiltreCommand filtre = new AplicacioClientFiltreCommand();
		filtre.setText("app");
		when(session.getAttribute(AplicacioClientController.SESSION_ATTRIBUTE_FILTRE)).thenReturn(filtre);
		Model model = new ExtendedModelMap();

		assertEquals("aplicacioClientList", controller.get(request, model));
		assertSame(filtre, model.getAttribute("aplicacioClientFiltreCommand"));
		List<Map<String, String>> apis = (List<Map<String, String>>) model.getAttribute("apis");
		assertEquals(AplicacioClientApiEnumDto.values().length, apis.size());
		assertEquals("SOAP", apis.get(0).get("valor"));
		assertEquals("aplicacio.client.api.SOAP", apis.get(0).get("textKey"));
	}

	@Test
	public void getSenseAdministradorNoAutoritza() {
		assertEquals("representantNoAutoritzat", controller.get(request, new ExtendedModelMap()));
	}

	@Test
	public void postFiltrarDesaElFiltreASessio() {
		when(request.isUserInRole("PBL_ADMIN")).thenReturn(true);
		AplicacioClientFiltreCommand filtre = new AplicacioClientFiltreCommand();

		assertEquals("redirect:/aplicacioClient", controller.post(request, filtre, "filtrar"));
		verify(session).setAttribute(AplicacioClientController.SESSION_ATTRIBUTE_FILTRE, filtre);
	}

	@Test
	public void postNetejarEsborraElFiltre() {
		when(request.isUserInRole("PBL_ADMIN")).thenReturn(true);

		assertEquals("redirect:/aplicacioClient", controller.post(request, new AplicacioClientFiltreCommand(), "netejar"));
		verify(session).removeAttribute(AplicacioClientController.SESSION_ATTRIBUTE_FILTRE);
	}

	@Test
	public void postSenseAdministradorNoAutoritza() {
		assertEquals("representantNoAutoritzat", controller.post(request, new AplicacioClientFiltreCommand(), "filtrar"));
		verify(session, never()).setAttribute(eq(AplicacioClientController.SESSION_ATTRIBUTE_FILTRE), any());
	}

	@Test
	public void datatableAplicaElFiltreDeSessio() throws Exception {
		ControllerTestSupport.mockDatatableParams(request, "usuariCodi", "api", "client");
		AplicacioClientFiltreCommand filtre = new AplicacioClientFiltreCommand();
		filtre.setApi(AplicacioClientApiEnumDto.REST_V2);
		when(session.getAttribute(AplicacioClientController.SESSION_ATTRIBUTE_FILTRE)).thenReturn(filtre);
		AplicacioClientDto dto = new AplicacioClientDto();
		dto.setUsuariCodi("app_client");
		when(aplicacioClientService.findAmbFiltrePaginat(isNull(), eq(AplicacioClientApiEnumDto.REST_V2), any()))
				.thenReturn(new PageImpl<>(List.of(dto)));

		var resposta = controller.datatable(request);

		assertEquals(1, resposta.getRecordsFiltered());
	}

	@Test
	public void senseFiltreASessioEsRetornaUnFiltreBuit() {
		AplicacioClientFiltreCommand filtre = AplicacioClientController.getFiltreCommand(request);
		assertNull(filtre.getText());
		assertNull(filtre.getApi());
	}

}
