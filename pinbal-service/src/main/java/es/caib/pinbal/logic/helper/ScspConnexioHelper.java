package es.caib.pinbal.logic.helper;

import es.caib.pinbal.persist.repository.ServeiRepository;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * Comprova la connexió amb els servidors dels serveis SCSP actius, per al diagnòstic de la integració.
 *
 * <p>No fa cap consulta SCSP: per a cada servidor (esquema, host i port) fa una petició HTTP amb temps
 * límit. Qualsevol resposta HTTP (encara que sigui un error, com un 405 o un 500) indica que hi ha
 * connexió. No es comprova la signatura ni l'autorització de les peticions.</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ScspConnexioHelper {

	static final int TIMEOUT_CONNEXIO_MS = 5000;
	static final int TIMEOUT_LECTURA_MS = 10000;
	private static final int MAX_FILS = 8;

	private final ServeiRepository serveiRepository;

	public List<ResultatConnexio> provarConnexio() {
		// Una prova per servidor: diversos serveis comparteixen el mateix servidor
		Map<String, String> urlPerServidor = new TreeMap<>();
		for (String url : serveiRepository.findUrlsSincronesActives()) {
			if (url != null && !url.trim().isEmpty()) {
				urlPerServidor.putIfAbsent(servidor(url.trim()), url.trim());
			}
		}
		if (urlPerServidor.isEmpty()) {
			return new ArrayList<>();
		}
		ExecutorService executor = Executors.newFixedThreadPool(Math.min(MAX_FILS, urlPerServidor.size()));
		try {
			List<CompletableFuture<ResultatConnexio>> proves = urlPerServidor.entrySet().stream()
					.map(e -> CompletableFuture.supplyAsync(() -> provar(e.getKey(), e.getValue()), executor))
					.collect(Collectors.toList());
			return proves.stream().map(CompletableFuture::join).collect(Collectors.toList());
		} finally {
			executor.shutdownNow();
		}
	}

	ResultatConnexio provar(String servidor, String url) {
		HttpURLConnection connexio = null;
		try {
			connexio = (HttpURLConnection) new URL(url).openConnection();
			connexio.setConnectTimeout(TIMEOUT_CONNEXIO_MS);
			connexio.setReadTimeout(TIMEOUT_LECTURA_MS);
			connexio.setRequestMethod("GET");
			connexio.setInstanceFollowRedirects(false);
			int codiHttp = connexio.getResponseCode();
			return new ResultatConnexio(servidor, url, true, "HTTP " + codiHttp);
		} catch (Exception ex) {
			log.debug("Error de connexió amb el servidor SCSP " + servidor, ex);
			return new ResultatConnexio(servidor, url, false, ex.getClass().getSimpleName() + ": " + ex.getMessage());
		} finally {
			if (connexio != null) {
				connexio.disconnect();
			}
		}
	}

	static String servidor(String url) {
		try {
			URL u = new URL(url);
			int port = u.getPort() != -1 ? u.getPort() : u.getDefaultPort();
			return u.getProtocol() + "://" + u.getHost() + ":" + port;
		} catch (Exception ex) {
			// Adreça no vàlida: es prova tal qual i sortirà com a error
			return url;
		}
	}

	@Getter
	@RequiredArgsConstructor
	public static class ResultatConnexio {
		private final String servidor;
		private final String url;
		private final boolean correcte;
		private final String detall;

		@Override
		public String toString() {
			return servidor + " (" + detall + ")";
		}
	}
}
