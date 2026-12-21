/**
 *
 */
package es.caib.pinbal.logic.service;

import es.caib.pinbal.logic.helper.ConfigHelper;
import es.caib.pinbal.logic.helper.IntegracioHelper;
import es.caib.pinbal.logic.intf.dto.IdiomaEnumDto;
import es.caib.pinbal.logic.intf.dto.IntegracioAccioTipusEnumDto;
import es.caib.pinbal.logic.intf.service.DadesExternesService;
import es.caib.pinbal.plugin.SistemaExternException;
import es.caib.pinbal.plugin.dadescomuns.DadesComunsPlugin;
import es.caib.pinbal.plugin.dadescomuns.Municipi;
import es.caib.pinbal.plugin.dadescomuns.Pais;
import es.caib.pinbal.plugin.dadescomuns.Provincia;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;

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
	private DadesComunsPlugin dadesComunsPlugin;
	// Valor de la propietat de logs amb què s'ha creat el plugin: el plugin només la llegeix en crear-se
	private String dadesComunsPluginLogs;

	static final String PROPERTY_LOG_PLUGIN_DADES_COMUNS = "es.caib.pinbal.log.plugin.DADES_COMUNS";

	// Si hi ha un error es retorna null, que no es desa a la memòria cau: la consulta següent ho torna a provar
	@Cacheable(value = "paisos", key = "#idioma", unless = "#result == null")
	@Override
	public List<Pais> findPaisos(IdiomaEnumDto idioma) {
		try {
			return consultarPaisos(idioma);
		} catch (Exception ex) {
			return null;
		}
	}

	@Override
	public void provarConnexio() throws SistemaExternException {
		// Diagnòstic: sense memòria cau, i l'error arriba a qui crida
		List<Pais> paisos;
		try {
			paisos = consultarPaisos(IdiomaEnumDto.ES);
		} catch (SistemaExternException ex) {
			throw ex;
		} catch (Exception ex) {
			throw new SistemaExternException("Error al obtenir els països del servei de dades comunes", ex);
		}
		if (paisos == null || paisos.isEmpty()) {
			throw new SistemaExternException("El servei de dades comunes no ha retornat cap país");
		}
	}

	private List<Pais> consultarPaisos(IdiomaEnumDto idioma) throws Exception {
		if (idioma == null) {
			idioma = IdiomaEnumDto.CA;
		}

        // Dades per el monitor
        String accioDescripcio = "Consulta de paisos";
        Map<String, String> accioParams = new HashMap<>();
        accioParams.put("idioma", idioma.name());
        long startTime = System.currentTimeMillis();

		try {
			List<Pais> paisos = getPlugin().findPaisos(idioma.name());

            integracioHelper.addAccioOk(
                    IntegracioHelper.INTCODI_DADES_COMUNS,
                    accioDescripcio,
                    accioParams,
                    IntegracioAccioTipusEnumDto.ENVIAMENT,
                    System.currentTimeMillis() - startTime);
			return paisos;
		} catch (Exception ex) {
            integracioHelper.addAccioError(
                    IntegracioHelper.INTCODI_DADES_COMUNS,
                    accioDescripcio,
                    accioParams,
                    IntegracioAccioTipusEnumDto.ENVIAMENT,
                    System.currentTimeMillis() - startTime,
                    "Error al obtenir els països del servei de dades comunes",
                    ex);
			throw ex;
		}
	}

	@Cacheable(value = "provincies", key = "#idioma", unless = "#result == null")
	@Override
	public List<Provincia> findProvincies(IdiomaEnumDto idioma) {
		if (idioma == null) {
			idioma = IdiomaEnumDto.CA;
		}

        // Dades per el monitor
        String accioDescripcio = "Consulta de províncies";
        Map<String, String> accioParams = new HashMap<>();
        accioParams.put("idioma", idioma.name());
        long startTime = System.currentTimeMillis();

		try {
			List<Provincia> provincies = getPlugin().findProvincies(idioma.name());

            integracioHelper.addAccioOk(
                    IntegracioHelper.INTCODI_DADES_COMUNS,
                    accioDescripcio,
                    accioParams,
                    IntegracioAccioTipusEnumDto.ENVIAMENT,
                    System.currentTimeMillis() - startTime);

			return provincies;
		} catch (Exception ex) {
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

	@Override
	@Cacheable(value = "municipis", key = "#provinciaCodi", unless = "#result == null")
	public List<Municipi> findMunicipisPerProvincia(String provinciaCodi) {
        // Dades per el monitor
        String accioDescripcio = "Consulta de municipis per província";
        Map<String, String> accioParams = new HashMap<>();
        accioParams.put("provinciaCodi", provinciaCodi);
        long startTime = System.currentTimeMillis();

		try {
			List<Municipi> municipis = getPlugin().findMunicipisPerProvincia(provinciaCodi);

            integracioHelper.addAccioOk(
                    IntegracioHelper.INTCODI_DADES_COMUNS,
                    accioDescripcio,
                    accioParams,
                    IntegracioAccioTipusEnumDto.ENVIAMENT,
                    System.currentTimeMillis() - startTime);

			return municipis;
		} catch (Exception ex) {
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

	private DadesComunsPlugin getPlugin() throws Exception {
		String logs = configHelper.getConfig(PROPERTY_LOG_PLUGIN_DADES_COMUNS);
		if (dadesComunsPlugin != null && !Objects.equals(logs, dadesComunsPluginLogs)) {
			// S'ha canviat l'activació dels logs: es torna a crear el plugin perquè tingui efecte sense reiniciar
			dadesComunsPlugin = null;
		}
		if (dadesComunsPlugin == null) {
			dadesComunsPluginLogs = logs;
			String propertyKeyBase =  "es.caib.pinbal.";
			Properties propietats = configHelper.getEnvironmentProperties();
			String pluginClass = "es.caib.pinbal.plugin.dadescomunes.DadesComunsPluginImpl";
			if (pluginClass != null && pluginClass.length() > 0) {
				try {
					Class<?> clazz = Class.forName(pluginClass);
					dadesComunsPlugin = (DadesComunsPlugin)clazz.getDeclaredConstructor(String.class, Properties.class).newInstance(propertyKeyBase, propietats);
				} catch (Exception ex) {
					throw new SistemaExternException(
						"Error al crear la instància del plugin de firma en servidor",
						ex);
				}
			} else {
				throw new SistemaExternException(
					"No està configurada la classe per al plugin de firma en servidor");
			}
		}
		return dadesComunsPlugin;
	}

}
