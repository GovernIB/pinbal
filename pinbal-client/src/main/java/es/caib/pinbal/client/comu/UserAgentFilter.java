package es.caib.pinbal.client.comu;

import javax.ws.rs.client.ClientRequestContext;
import javax.ws.rs.client.ClientRequestFilter;
import javax.ws.rs.core.HttpHeaders;
import java.io.InputStream;
import java.util.Properties;

/**
 * Identifica el client a les peticions cap a PINBAL amb la capçalera User-Agent
 * (per exemple "pinbal-client/2.0.2 (Java 11.0.8)"), perquè PINBAL pugui registrar
 * quines aplicacions i quines versions del client s'hi connecten (#368).
 *
 * Si l'aplicació ja ha posat el seu propi User-Agent, no es modifica.
 *
 * @author Límit Tecnologies
 */
public class UserAgentFilter implements ClientRequestFilter {

	static final String PRODUCTE = "pinbal-client";
	private static final String PROPIETATS = "/es/caib/pinbal/client/pinbal-client.properties";

	private static final String USER_AGENT = PRODUCTE + "/" + getVersio()
			+ " (Java " + System.getProperty("java.version") + ")";

	@Override
	public void filter(ClientRequestContext requestContext) {
		if (requestContext.getHeaderString(HttpHeaders.USER_AGENT) == null) {
			requestContext.getHeaders().putSingle(HttpHeaders.USER_AGENT, USER_AGENT);
		}
	}

	public static String getUserAgent() {
		return USER_AGENT;
	}

	static String getVersio() {
		try (InputStream is = UserAgentFilter.class.getResourceAsStream(PROPIETATS)) {
			if (is != null) {
				Properties props = new Properties();
				props.load(is);
				String versio = props.getProperty("versio");
				if (versio != null && !versio.isEmpty() && !versio.startsWith("${")) {
					return versio;
				}
			}
		} catch (Exception ignored) {
			// Si no es pot llegir la versió, s'identifica sense versió
		}
		return "desconeguda";
	}

}
