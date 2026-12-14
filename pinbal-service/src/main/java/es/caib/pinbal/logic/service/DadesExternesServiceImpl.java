/**
 *
 */
package es.caib.pinbal.logic.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import es.caib.pinbal.logic.helper.ConfigHelper;
import es.caib.pinbal.logic.helper.IntegracioHelper;
import es.caib.pinbal.logic.helper.LoggerHelper;
import es.caib.pinbal.logic.intf.dto.IdiomaEnumDto;
import es.caib.pinbal.logic.intf.dto.IntegracioAccioTipusEnumDto;
import es.caib.pinbal.logic.intf.service.DadesExternesService;
import es.caib.pinbal.plugin.dadescomunes.PaisML;
import es.caib.pinbal.plugin.dadescomunes.ProvinciaML;
import es.caib.pinbal.plugin.dadescomuns.Municipi;
import es.caib.pinbal.plugin.dadescomuns.Pais;
import es.caib.pinbal.plugin.dadescomuns.Provincia;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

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

/**
 * Implementació dels mètodes per obtenir dades de fonts
 * externes.
 *
 * @author Limit Tecnologies <limit@limit.es>
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class DadesExternesServiceImpl implements DadesExternesService {

	private final ConfigHelper configHelper;
    private final IntegracioHelper integracioHelper;
	private final LoggerHelper loggerHelper;

	@Cacheable(value = "paisos", key = "#idioma")
	@Override
	public List<Pais> findPaisos(IdiomaEnumDto idioma) {
		loggerHelper.info("Cercant tots els paisos", log, IntegracioHelper.INTCODI_DADES_COMUNS);
//		log.debug("Cercant tots els paisos");
		if (idioma == null) {
			idioma = IdiomaEnumDto.CA;
		}

		List<Pais> paisos = new ArrayList<>();

        // Dades per el monitor
        String accioDescripcio = "Consulta de paisos";
        Map<String, String> accioParams = new HashMap<>();
        accioParams.put("idioma", idioma.name());
        long startTime = System.currentTimeMillis();

		try {
			URL url = new URL(getDadesComunesBaseUrl() + "/services/paisos/format/JSON/idioma/" + idioma.name().toLowerCase());
            accioParams.put("url", url.toString());
			HttpURLConnection httpConnection = (HttpURLConnection)url.openConnection();
			httpConnection.setRequestMethod("GET");
			httpConnection.setDoInput(true);
			httpConnection.setDoOutput(true);
			byte[] response = IOUtils.toByteArray(httpConnection.getInputStream());

			ObjectMapper mapper = new ObjectMapper();
			mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
			if (response != null && response.length > 0) {
//				IdiomaEnumDto idiomaActual = usuariHelper.getIdiomaUsuariActual();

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

            integracioHelper.addAccioOk(
                    IntegracioHelper.INTCODI_DADES_COMUNS,
                    accioDescripcio,
                    accioParams,
                    IntegracioAccioTipusEnumDto.ENVIAMENT,
                    System.currentTimeMillis() - startTime);
			return paisos;
		} catch (Exception ex) {
			log.error("Error al obtenir els països del servei de dades comunes", ex);
            integracioHelper.addAccioError(
                    IntegracioHelper.INTCODI_DADES_COMUNS,
                    accioDescripcio,
                    accioParams,
                    IntegracioAccioTipusEnumDto.ENVIAMENT,
                    System.currentTimeMillis() - startTime,
                    "Error al obtenir els països del servei de dades comunes",
                    ex);
			return null;
		}
	}

	private String getPaisNom(PaisML paisML, IdiomaEnumDto idiomaActual) {

		if (IdiomaEnumDto.ES.equals(idiomaActual)) {
			return paisML.getNom_es() != null ? paisML.getNom_es() : paisML.getNom();
		}

		return paisML.getNom_ca() != null ? paisML.getNom_ca() : paisML.getNom();
	}

	@Cacheable(value = "provincies", key = "#idioma")
	@Override
	public List<Provincia> findProvincies(IdiomaEnumDto idioma) {
		loggerHelper.info("Cercant totes les províncies", log, IntegracioHelper.INTCODI_DADES_COMUNS);
//		log.debug("Cercant totes les províncies");

		if (idioma == null) {
			idioma = IdiomaEnumDto.CA;
		}

		List<Provincia> provincies = new ArrayList<>();

        // Dades per el monitor
        String accioDescripcio = "Consulta de províncies";
        Map<String, String> accioParams = new HashMap<>();
        accioParams.put("idioma", idioma.name());
        long startTime = System.currentTimeMillis();

		try {
			URL url = new URL(getDadesComunesBaseUrl() + "/services/provincies/format/JSON/idioma/" + idioma.name().toLowerCase());
            accioParams.put("url", url.toString());
			HttpURLConnection httpConnection = (HttpURLConnection)url.openConnection();
			httpConnection.setRequestMethod("GET");
			httpConnection.setDoInput(true);
			httpConnection.setDoOutput(true);
			byte[] response = IOUtils.toByteArray(httpConnection.getInputStream());

			ObjectMapper mapper = new ObjectMapper();
			mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
			if (response != null && response.length > 0) {
//				IdiomaEnumDto idiomaActual = usuariHelper.getIdiomaUsuariActual();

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

            integracioHelper.addAccioOk(
                    IntegracioHelper.INTCODI_DADES_COMUNS,
                    accioDescripcio,
                    accioParams,
                    IntegracioAccioTipusEnumDto.ENVIAMENT,
                    System.currentTimeMillis() - startTime);

			return provincies;
		} catch (Exception ex) {
			log.error("Error al obtenir les províncies del servei de dades comunes", ex);
            integracioHelper.addAccioError(
                    IntegracioHelper.INTCODI_DADES_COMUNS,
                    accioDescripcio,
                    accioParams,
                    IntegracioAccioTipusEnumDto.ENVIAMENT,
                    System.currentTimeMillis() - startTime,
                    "Error al obtenir les províncies del servei de dades comunes",
                    ex);
			return null;
		}
	}

	private String getProvinciaNom(ProvinciaML provinciaML, IdiomaEnumDto idiomaActual) {

		if (IdiomaEnumDto.ES.equals(idiomaActual)) {
			return provinciaML.getNom_es() != null ? provinciaML.getNom_es() : provinciaML.getNom();
		}

		return provinciaML.getNom_ca() != null ? provinciaML.getNom_ca() : provinciaML.getNom();
	}

	@Override
	@Cacheable(value = "municipis", key = "#provinciaCodi")
	public List<Municipi> findMunicipisPerProvincia(String provinciaCodi) {
		loggerHelper.info("Cercant els municipis de la província (provinciaCodi=" + provinciaCodi + ")", log, IntegracioHelper.INTCODI_DADES_COMUNS);
//		log.debug("Cercant els municipis de la província (provinciaCodi=" + provinciaCodi + ")");
		List<Municipi> municipis = new ArrayList<>();

        // Dades per el monitor
        String accioDescripcio = "Consulta de municipis per província";
        Map<String, String> accioParams = new HashMap<>();
        accioParams.put("provinciaCodi", provinciaCodi);
        long startTime = System.currentTimeMillis();

		try {
			URL url = new URL(getDadesComunesBaseUrl() + "/services/municipis/" + provinciaCodi + "/format/JSON");
            accioParams.put("url", url.toString());
			HttpURLConnection httpConnection = (HttpURLConnection)url.openConnection();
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

            integracioHelper.addAccioOk(
                    IntegracioHelper.INTCODI_DADES_COMUNS,
                    accioDescripcio,
                    accioParams,
                    IntegracioAccioTipusEnumDto.ENVIAMENT,
                    System.currentTimeMillis() - startTime);

			return municipis;
		} catch (Exception ex) {
			log.error("Error al obtenir les els municipis per província del servei de dades comunes", ex);
            integracioHelper.addAccioError(
                    IntegracioHelper.INTCODI_DADES_COMUNS,
                    accioDescripcio,
                    accioParams,
                    IntegracioAccioTipusEnumDto.ENVIAMENT,
                    System.currentTimeMillis() - startTime,
                    "Error al obtenir les els municipis per província del servei de dades comunes",
                    ex);
			return null;
		}
	}

	private String getDadesComunesBaseUrl() {
		return configHelper.getConfig("es.caib.pinbal.dadescomunes.base.url", "https://proves.caib.es/dadescomunsfront");
	}

}
