package es.caib.pinbal.plugin.dadescomunes;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import es.caib.comanda.ms.salut.helper.IntegracioApp;
import es.caib.pinbal.plugin.PluginMetricHelper;
import es.caib.pinbal.plugin.SistemaExternException;
import es.caib.pinbal.plugin.dadescomuns.DadesComunsPlugin;
import es.caib.pinbal.plugin.dadescomuns.Municipi;
import es.caib.pinbal.plugin.dadescomuns.Pais;
import es.caib.pinbal.plugin.dadescomuns.Provincia;
import es.caib.pinbal.plugin.utils.LoggerPlugin;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.util.Strings;
import org.fundaciobit.pluginsib.core.v3.utils.AbstractPluginProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

public class DadesComunsPluginImpl extends AbstractPluginProperties implements DadesComunsPlugin {

	static final String TIMEOUT_CONNECT_PROP = "dadescomunes.timeout.connect";
	static final String TIMEOUT_READ_PROP = "dadescomunes.timeout.read";
	static final int TIMEOUT_CONNECT_DEFECTE = 10000;
	static final int TIMEOUT_READ_DEFECTE = 30000;

	private LoggerPlugin loggerPlugin = new LoggerPlugin(LOGGER);

    public DadesComunsPluginImpl(Properties properties) {
        super("es.caib.pinbal.", properties);
        PluginMetricHelper.addEndpoint(IntegracioApp.DCM, getDadesComunesBaseUrl());
		loggerPlugin.setMostrarLogs(Boolean.parseBoolean(properties.getProperty("es.caib.pinbal.log.plugin.DADES_COMUNS")));
    }

    public DadesComunsPluginImpl(String propertyKeyBase, Properties properties) {
        super(propertyKeyBase, properties);
        PluginMetricHelper.addEndpoint(IntegracioApp.DCM, getDadesComunesBaseUrl());
		loggerPlugin.setMostrarLogs(Boolean.parseBoolean(properties.getProperty("es.caib.pinbal.log.plugin.DADES_COMUNS")));
    }

    @Override
    public List<Pais> findPaisos(String idioma) throws SistemaExternException {
		loggerPlugin.info("Consulta de paisos");
		long start = System.currentTimeMillis();

        if (Strings.isBlank(idioma) || !"ES".equalsIgnoreCase(idioma)) {
            idioma = "CA";
        }
        idioma = idioma.toUpperCase();

        List<Pais> paisos = new ArrayList<>();

        try {
            URL url = new URL(getDadesComunesBaseUrl() + "/services/paisos/format/JSON/idioma/" + idioma.toLowerCase());
            HttpURLConnection httpConnection = obrirConnexio(url);
            httpConnection.setRequestMethod("GET");
            httpConnection.setDoInput(true);
            httpConnection.setDoOutput(true);
            byte[] response = IOUtils.toByteArray(httpConnection.getInputStream());

            ObjectMapper mapper = new ObjectMapper();
            mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
            if (response != null && response.length > 0) {
                List<PaisML> paisosML = mapper.readValue(response, new TypeReference<List<PaisML>>() {});
                for(PaisML paisML: paisosML) {
                    String nom = getPaisNom(paisML, idioma);
                    paisos.add(Pais.builder()
                            .codi_numeric(paisML.getCodi_numeric())
                            .alpha2(paisML.getAlpha2())
                            .alpha3(paisML.getAlpha3())
                            .nom(nom)
                            .build());
                }
                final Collator collator = Collator.getInstance();
                collator.setStrength(Collator.PRIMARY);
                Collections.sort(paisos, new Comparator<Pais>() {
                    @Override
                    public int compare(Pais p1, Pais p2) {
                        return collator.compare(p1.getNom(), p2.getNom());
                    }
                });
            }

			PluginMetricHelper.addSuccessOperation(IntegracioApp.DCM, System.currentTimeMillis() - start);
            return paisos;
        } catch (Exception ex) {
			PluginMetricHelper.addErrorOperation(IntegracioApp.DCM);
            LOGGER.error("Error al obtenir els països del servei de dades comunes", ex);
            throw new SistemaExternException(ex);
        }
    }

    private String getPaisNom(PaisML paisML, String idiomaActual) {

        if ("ES".equals(idiomaActual)) {
            return paisML.getNom_es() != null ? paisML.getNom_es() : paisML.getNom();
        }
        return paisML.getNom_ca() != null ? paisML.getNom_ca() : paisML.getNom();
    }

    @Override
    public List<Provincia> findProvincies(String idioma) throws SistemaExternException {
		loggerPlugin.info("Consulta de provincies");
		long start = System.currentTimeMillis();

        if (Strings.isBlank(idioma) || !"ES".equalsIgnoreCase(idioma)) {
            idioma = "CA";
        }
        idioma = idioma.toUpperCase();

        List<Provincia> provincies = new ArrayList<>();

        try {
            URL url = new URL(getDadesComunesBaseUrl() + "/services/provincies/format/JSON/idioma/" + idioma.toLowerCase());
            HttpURLConnection httpConnection = obrirConnexio(url);
            httpConnection.setRequestMethod("GET");
            httpConnection.setDoInput(true);
            httpConnection.setDoOutput(true);
            byte[] response = IOUtils.toByteArray(httpConnection.getInputStream());

            ObjectMapper mapper = new ObjectMapper();
            mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
            if (response != null && response.length > 0) {
                List<ProvinciaML> provinciesML = mapper.readValue(response, new TypeReference<List<ProvinciaML>>() {});
                for(ProvinciaML provinciaML: provinciesML) {
                    String nom = getProvinciaNom(provinciaML, idioma);
                    provincies.add(Provincia.builder()
                            .codi(provinciaML.getCodi())
                            .nom(nom)
                            .build());
                }
                final Collator collator = Collator.getInstance();
                collator.setStrength(Collator.PRIMARY);
                Collections.sort(provincies, new Comparator<Provincia>() {
                    @Override
                    public int compare(Provincia p1, Provincia p2) {
                        return collator.compare(p1.getNom(), p2.getNom());
                    }
                });
            }

			PluginMetricHelper.addSuccessOperation(IntegracioApp.DCM, System.currentTimeMillis() - start);
            return provincies;
        } catch (Exception ex) {
            LOGGER.error("Error al obtenir les províncies del servei de dades comunes", ex);
			PluginMetricHelper.addErrorOperation(IntegracioApp.DCM);
            throw new SistemaExternException(ex);
        }
    }

    private String getProvinciaNom(ProvinciaML provinciaML, String idiomaActual) {
        if ("ES".equals(idiomaActual)) {
            return provinciaML.getNom_es() != null ? provinciaML.getNom_es() : provinciaML.getNom();
        }
        return provinciaML.getNom_ca() != null ? provinciaML.getNom_ca() : provinciaML.getNom();
    }

    @Override
    public List<Municipi> findMunicipisPerProvincia(String provinciaCodi) throws SistemaExternException {
        List<Municipi> municipis = new ArrayList<>();

        // Dades per el monitor
		loggerPlugin.info("Consulta de municipis per província ("+provinciaCodi+")");
        Map<String, String> accioParams = new HashMap<>();
        accioParams.put("provinciaCodi", provinciaCodi);
        long start = System.currentTimeMillis();

        try {
            URL url = new URL(getDadesComunesBaseUrl() + "/services/municipis/" + provinciaCodi + "/format/JSON");
            accioParams.put("url", url.toString());
            HttpURLConnection httpConnection = obrirConnexio(url);
            httpConnection.setRequestMethod("GET");
            httpConnection.setDoInput(true);
            httpConnection.setDoOutput(true);
            String resposta = new String(
                    IOUtils.toByteArray(
                            httpConnection.getInputStream()),
                    StandardCharsets.UTF_8);
            boolean afegirCodiProvincia = false;
            String tokenInici = "{\"codi\":\""; // {"codi":"
            String tokenFi = "\","; // ",
            if (resposta.indexOf(tokenInici) != -1) {
                int indexInici = resposta.indexOf(tokenInici);
                int indexFi = resposta.indexOf(tokenFi, indexInici);
                String codi = resposta.substring(indexInici + tokenInici.length(), indexFi);
                if (codi.length() < 5) {
                    afegirCodiProvincia = true;
                }
            }
            if (afegirCodiProvincia) {
                resposta = resposta.replace(tokenInici, tokenInici + provinciaCodi);
            }

            ObjectMapper mapper = new ObjectMapper();
            mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
            if (resposta != null && !resposta.isEmpty()) {
                municipis = mapper.readValue(resposta, new TypeReference<List<Municipi>>() {});
                final Collator collator = Collator.getInstance();
                collator.setStrength(Collator.PRIMARY);
                Collections.sort(municipis, new Comparator<Municipi>() {
                    @Override
                    public int compare(Municipi m1, Municipi m2) {
                        return collator.compare(m1.getNom(), m2.getNom());
                    }
                });
            }
			PluginMetricHelper.addSuccessOperation(IntegracioApp.DCM, System.currentTimeMillis() - start);
            return municipis;
        } catch (Exception ex) {
            LOGGER.error("Error al obtenir les els municipis per província del servei de dades comunes", ex);
			PluginMetricHelper.addErrorOperation(IntegracioApp.DCM);
            throw new SistemaExternException(ex);
        }
    }

    private String getDadesComunesBaseUrl() {
        return this.getProperty("dadescomunes.base.url", "https://proves.caib.es/dadescomunsfront");
    }

    /**
     * Obre la connexió amb temps límit: sense, si el servei no respon, la consulta espera el temps
     * del sistema operatiu (més de 2 minuts).
     */
    private HttpURLConnection obrirConnexio(URL url) throws IOException {
        HttpURLConnection httpConnection = (HttpURLConnection) url.openConnection();
        httpConnection.setConnectTimeout(getTimeoutConnect());
        httpConnection.setReadTimeout(getTimeoutRead());
        return httpConnection;
    }

    int getTimeoutConnect() {
        return getTimeout(TIMEOUT_CONNECT_PROP, TIMEOUT_CONNECT_DEFECTE);
    }

    int getTimeoutRead() {
        return getTimeout(TIMEOUT_READ_PROP, TIMEOUT_READ_DEFECTE);
    }

    private int getTimeout(String propietat, int valorDefecte) {
        String valor = this.getProperty(propietat);
        if (Strings.isBlank(valor)) {
            return valorDefecte;
        }
        try {
            int timeout = Integer.parseInt(valor.trim());
            return timeout > 0 ? timeout : valorDefecte;
        } catch (NumberFormatException ex) {
            LOGGER.warn("Valor no vàlid per a la propietat es.caib.pinbal." + propietat + ": " + valor
                    + ". S'utilitza el valor per defecte (" + valorDefecte + " ms)");
            return valorDefecte;
        }
    }

    private static final Logger LOGGER = LoggerFactory.getLogger(DadesComunsPluginImpl.class);
}
