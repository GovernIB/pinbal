package es.caib.pinbal.client.comu;

import com.sun.net.httpserver.HttpServer;
import org.jboss.resteasy.client.jaxrs.ResteasyClient;
import org.jboss.resteasy.client.jaxrs.ResteasyClientBuilder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.ws.rs.core.HttpHeaders;
import java.net.InetSocketAddress;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class UserAgentFilterUnitTest {

	private HttpServer server;
	private final AtomicReference<String> userAgentRebut = new AtomicReference<>();

	@BeforeEach
	public void arrancarServidor() throws Exception {
		server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		server.createContext("/", exchange -> {
			userAgentRebut.set(exchange.getRequestHeaders().getFirst("User-Agent"));
			exchange.sendResponseHeaders(204, -1);
			exchange.close();
		});
		server.start();
	}

	@AfterEach
	public void aturarServidor() {
		server.stop(0);
	}

	@Test
	public void laVersioEsLlegeixDelFitxerFiltratPerMaven() {
		String versio = UserAgentFilter.getVersio();
		assertFalse(versio.startsWith("${"), versio);
		assertFalse("desconeguda".equals(versio), "No s'ha trobat el fitxer de versió");
		assertTrue(UserAgentFilter.getUserAgent().startsWith("pinbal-client/" + versio + " (Java "),
				UserAgentFilter.getUserAgent());
	}

	@Test
	public void afegeixElUserAgentDelClient() {
		ResteasyClient client = new ResteasyClientBuilder().register(new UserAgentFilter()).build();
		try {
			client.target(url()).request().get().close();
		} finally {
			client.close();
		}
		assertEquals(UserAgentFilter.getUserAgent(), userAgentRebut.get());
	}

	@Test
	public void respectaElUserAgentDeLAplicacio() {
		ResteasyClient client = new ResteasyClientBuilder().register(new UserAgentFilter()).build();
		try {
			client.target(url()).request().header(HttpHeaders.USER_AGENT, "app-propia/1.0").get().close();
		} finally {
			client.close();
		}
		assertEquals("app-propia/1.0", userAgentRebut.get());
	}

	private String url() {
		return "http://127.0.0.1:" + server.getAddress().getPort() + "/prova";
	}

}
