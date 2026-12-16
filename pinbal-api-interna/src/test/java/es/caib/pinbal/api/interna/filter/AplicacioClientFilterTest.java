package es.caib.pinbal.api.interna.filter;

import es.caib.pinbal.logic.intf.dto.AplicacioClientApiEnumDto;
import es.caib.pinbal.logic.intf.service.AplicacioClientService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import java.security.Principal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class AplicacioClientFilterTest {

	private static final String UA = "pinbal-client/2.0.2 (Java 11)";

	@Mock
	private AplicacioClientService aplicacioClientService;

	private AplicacioClientFilter filter;

	@BeforeEach
	public void setUp() {
		filter = new AplicacioClientFilter(aplicacioClientService);
	}

	@Test
	public void getApi_classificaLesRutesDeRecobriment() {
		assertEquals(AplicacioClientApiEnumDto.SOAP, AplicacioClientFilter.getApi(request("POST", "/recobriment")));
		assertEquals(AplicacioClientApiEnumDto.SOAP, AplicacioClientFilter.getApi(request("POST", "/ws/recobriment")));
		assertEquals(AplicacioClientApiEnumDto.REST_V1, AplicacioClientFilter.getApi(request("POST", "/recobriment/peticionSincrona")));
		assertEquals(AplicacioClientApiEnumDto.REST_V2, AplicacioClientFilter.getApi(request("POST", "/recobriment/v2/serveis/SCDCPAJU/peticioSincrona")));
		assertEquals(AplicacioClientApiEnumDto.REST_V2, AplicacioClientFilter.getApi(request("GET", "/recobriment/v2")));
	}

	@Test
	public void getApi_ignoraTestWsdlIAltresRutes() {
		assertNull(AplicacioClientFilter.getApi(request("GET", "/recobriment/test")));
		MockHttpServletRequest wsdl = request("GET", "/recobriment");
		wsdl.setQueryString("wsdl");
		assertNull(AplicacioClientFilter.getApi(wsdl));
		MockHttpServletRequest xsd = request("GET", "/ws/recobriment");
		xsd.setQueryString("xsd=1");
		assertNull(AplicacioClientFilter.getApi(xsd));
		assertNull(AplicacioClientFilter.getApi(request("GET", "/salut/v1")));
		assertNull(AplicacioClientFilter.getApi(request("GET", "/recobrimentx")));
	}

	@Test
	public void getIpOrigen_prioritzaXForwardedFor() {
		MockHttpServletRequest request = request("POST", "/recobriment/v2");
		request.setRemoteAddr("10.0.0.1");
		assertEquals("10.0.0.1", AplicacioClientFilter.getIpOrigen(request));
		request.addHeader("X-Forwarded-For", "192.168.1.5, 10.0.0.1");
		assertEquals("192.168.1.5", AplicacioClientFilter.getIpOrigen(request));
	}

	@Test
	public void peticioCorrecta_esRegistraSenseError() throws Exception {
		MockHttpServletRequest request = requestAutenticat("POST", "/recobriment/v2/serveis/X/peticioSincrona");
		request.setRemoteAddr("10.0.0.7");
		MockHttpServletResponse response = new MockHttpServletResponse();

		filter.doFilter(request, response, new MockFilterChain());

		verify(aplicacioClientService).registrarPeticio(AplicacioClientApiEnumDto.REST_V2, UA, "10.0.0.7", false);
	}

	@Test
	public void respostaAmbError_esRegistraComError() throws Exception {
		MockHttpServletRequest request = requestAutenticat("POST", "/recobriment");
		MockHttpServletResponse response = new MockHttpServletResponse();
		FilterChain chain = (req, res) -> ((MockHttpServletResponse) res).setStatus(500);

		filter.doFilter(request, response, chain);

		verify(aplicacioClientService).registrarPeticio(AplicacioClientApiEnumDto.SOAP, UA, "127.0.0.1", true);
	}

	@Test
	public void excepcio_esRegistraComErrorIEsPropaga() {
		MockHttpServletRequest request = requestAutenticat("POST", "/recobriment/peticionSincrona");
		FilterChain chain = (req, res) -> { throw new ServletException("error"); };

		assertThrows(ServletException.class, () -> filter.doFilter(request, new MockHttpServletResponse(), chain));

		verify(aplicacioClientService).registrarPeticio(AplicacioClientApiEnumDto.REST_V1, UA, "127.0.0.1", true);
	}

	@Test
	public void errorEnRegistrar_noAfectaLaPeticio() throws Exception {
		doThrow(new RuntimeException("BD caiguda")).when(aplicacioClientService)
				.registrarPeticio(any(), anyString(), anyString(), anyBoolean());
		MockHttpServletRequest request = requestAutenticat("POST", "/recobriment/v2/serveis/X/peticioSincrona");
		MockHttpServletResponse response = new MockHttpServletResponse();

		filter.doFilter(request, response, new MockFilterChain());

		assertEquals(200, response.getStatus());
	}

	@Test
	public void senseUsuariOSenseRol_noEsRegistra() throws Exception {
		filter.doFilter(request("POST", "/recobriment/v2/x"), new MockHttpServletResponse(), new MockFilterChain());

		MockHttpServletRequest senseRol = request("POST", "/recobriment/v2/x");
		senseRol.setUserPrincipal(principal());
		filter.doFilter(senseRol, new MockHttpServletResponse(), new MockFilterChain());

		verify(aplicacioClientService, never()).registrarPeticio(any(), any(), any(), anyBoolean());
	}

	@Test
	public void rutaNoRecobriment_noEsRegistra() throws Exception {
		filter.doFilter(requestAutenticat("GET", "/salut/v1/info"), new MockHttpServletResponse(), new MockFilterChain());

		verify(aplicacioClientService, never()).registrarPeticio(any(), any(), any(), anyBoolean());
	}

	private static MockHttpServletRequest request(String method, String path) {
		MockHttpServletRequest request = new MockHttpServletRequest(method, "/pinbalapi/interna" + path);
		request.setContextPath("/pinbalapi/interna");
		return request;
	}

	private static MockHttpServletRequest requestAutenticat(String method, String path) {
		MockHttpServletRequest request = request(method, path);
		request.setUserPrincipal(principal());
		request.addUserRole(AplicacioClientFilter.ROL_WS);
		request.addHeader("User-Agent", UA);
		return request;
	}

	private static Principal principal() {
		return () -> "app_client";
	}

}
