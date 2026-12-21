package es.caib.pinbal.logic.helper;

import com.sun.net.httpserver.HttpServer;
import es.caib.pinbal.logic.helper.ScspConnexioHelper.ResultatConnexio;
import es.caib.pinbal.persist.repository.ServeiRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ScspConnexioHelperTest {

    @Mock
    private ServeiRepository serveiRepository;

    @InjectMocks
    private ScspConnexioHelper scspConnexioHelper;

    private HttpServer servidor;
    private final AtomicInteger peticions = new AtomicInteger();

    @BeforeEach
    public void setUp() throws Exception {
        // Servidor local que respon amb error, com un endpoint SOAP a una petició GET
        servidor = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        servidor.createContext("/", exchange -> {
            peticions.incrementAndGet();
            exchange.sendResponseHeaders(405, -1);
            exchange.close();
        });
        servidor.start();
    }

    @AfterEach
    public void tearDown() {
        servidor.stop(0);
    }

    private String urlServidor(String path) {
        return "http://127.0.0.1:" + servidor.getAddress().getPort() + path;
    }

    private static int portLliure() throws Exception {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        }
    }

    @Test
    public void provarConnexio_respostaHttpAmbError_esConnexioCorrecta() {
        when(serveiRepository.findUrlsSincronesActives()).thenReturn(Collections.singletonList(urlServidor("/servicios/SVD")));

        List<ResultatConnexio> resultats = scspConnexioHelper.provarConnexio();

        assertEquals(1, resultats.size());
        assertTrue(resultats.get(0).isCorrecte());
        assertEquals("HTTP 405", resultats.get(0).getDetall());
    }

    @Test
    public void provarConnexio_serveisDelMateixServidor_unaSolaProva() {
        when(serveiRepository.findUrlsSincronesActives()).thenReturn(Arrays.asList(
                urlServidor("/servicios/SVD/A"), urlServidor("/servicios/SVD/B"), " " + urlServidor("/C") + " "));

        List<ResultatConnexio> resultats = scspConnexioHelper.provarConnexio();

        assertEquals(1, resultats.size());
        assertEquals(1, peticions.get());
    }

    @Test
    public void provarConnexio_servidorSenseResposta_esError() throws Exception {
        String urlTancada = "http://127.0.0.1:" + portLliure() + "/servicios";
        when(serveiRepository.findUrlsSincronesActives()).thenReturn(Arrays.asList(urlServidor("/ok"), urlTancada));

        List<ResultatConnexio> resultats = scspConnexioHelper.provarConnexio();

        assertEquals(2, resultats.size());
        long correctes = resultats.stream().filter(ResultatConnexio::isCorrecte).count();
        assertEquals(1, correctes);
        ResultatConnexio error = resultats.stream().filter(r -> !r.isCorrecte()).findFirst().get();
        assertEquals(urlTancada, error.getUrl());
        assertTrue(error.getDetall().contains("ConnectException"));
    }

    @Test
    public void provarConnexio_urlNoValida_esError() {
        when(serveiRepository.findUrlsSincronesActives()).thenReturn(Arrays.asList("aaa", null, ""));

        List<ResultatConnexio> resultats = scspConnexioHelper.provarConnexio();

        assertEquals(1, resultats.size());
        assertFalse(resultats.get(0).isCorrecte());
        assertEquals("aaa", resultats.get(0).getServidor());
    }

    @Test
    public void provarConnexio_senseServeis_llistaBuida() {
        when(serveiRepository.findUrlsSincronesActives()).thenReturn(Collections.emptyList());

        assertTrue(scspConnexioHelper.provarConnexio().isEmpty());
    }

    @Test
    public void servidor_normalitzaElPortPerDefecte() {
        assertEquals("https://intermediacionpp.redsara.es:443",
                ScspConnexioHelper.servidor("https://intermediacionpp.redsara.es/servicios/SVD/DGP.ConsultaIdentidad"));
        assertEquals("http://host:18080", ScspConnexioHelper.servidor("http://host:18080/servicios/SCDCPAJU/sincrona"));
    }
}
