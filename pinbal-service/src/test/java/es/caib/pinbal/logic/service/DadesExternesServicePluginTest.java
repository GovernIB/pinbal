package es.caib.pinbal.logic.service;

import es.caib.pinbal.logic.helper.ConfigHelper;
import es.caib.pinbal.logic.helper.IntegracioHelper;
import es.caib.pinbal.plugin.dadescomuns.DadesComunsPlugin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import es.caib.pinbal.logic.intf.dto.IdiomaEnumDto;
import es.caib.pinbal.plugin.SistemaExternException;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.Method;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

/**
 * Creació del plugin de dades comunes (sense connexió: no es fa cap crida al servei).
 */
@ExtendWith(MockitoExtension.class)
public class DadesExternesServicePluginTest {

    @InjectMocks
    private DadesExternesServiceImpl dadesExternesService;

    @Mock
    private ConfigHelper configHelper;
    @Mock
    private IntegracioHelper integracioHelper;

    @BeforeEach
    public void setUp() {
        lenient().when(configHelper.getEnvironmentProperties()).thenReturn(new Properties());
    }

    private DadesComunsPlugin getPlugin() {
        return ReflectionTestUtils.invokeMethod(dadesExternesService, "getPlugin");
    }

    @Test
    public void getPlugin_senseCanvis_reutilitzaLaInstancia() {
        when(configHelper.getConfig(DadesExternesServiceImpl.PROPERTY_LOG_PLUGIN_DADES_COMUNS)).thenReturn("false");

        DadesComunsPlugin primer = getPlugin();

        assertNotNull(primer);
        assertSame(primer, getPlugin());
    }

    @Test
    public void getPlugin_activantElsLogs_tornaACrearElPlugin() {
        when(configHelper.getConfig(DadesExternesServiceImpl.PROPERTY_LOG_PLUGIN_DADES_COMUNS)).thenReturn("false", "true", "true");

        DadesComunsPlugin ambLogsDesactivats = getPlugin();
        DadesComunsPlugin ambLogsActivats = getPlugin();

        // Abans calia reiniciar el servidor perquè el plugin llegís el nou valor
        assertNotSame(ambLogsDesactivats, ambLogsActivats);
        assertSame(ambLogsActivats, getPlugin());
    }

    // #375: diagnòstic de dades comunes. El servei apunta a un port local sense res escoltant
    // (la URL per defecte és la de proves de la CAIB i la prova no ha de dependre de la xarxa).

    private void serveiNoDisponible() {
        Properties properties = new Properties();
        properties.setProperty("es.caib.pinbal.dadescomunes.base.url", "http://127.0.0.1:1/dadescomunsfront");
        when(configHelper.getEnvironmentProperties()).thenReturn(properties);
    }

    @Test
    public void provarConnexio_ambErrorDelServei_llancaExcepcio() {
        serveiNoDisponible();
        // Abans el diagnòstic cridava findPaisos, que retorna null si falla, i sortia correcte
        assertThrows(SistemaExternException.class, () -> dadesExternesService.provarConnexio());
    }

    @Test
    public void findPaisos_ambErrorDelServei_retornaNull() {
        serveiNoDisponible();
        assertNull(dadesExternesService.findPaisos(IdiomaEnumDto.CA));
    }

    @Test
    public void consultesAmbMemoriaCau_noDesenElsErrors() throws Exception {
        // Un null (error) no s'ha de desar a la memòria cau
        for (Method metode : new Method[] {
                DadesExternesServiceImpl.class.getMethod("findPaisos", IdiomaEnumDto.class),
                DadesExternesServiceImpl.class.getMethod("findProvincies", IdiomaEnumDto.class),
                DadesExternesServiceImpl.class.getMethod("findMunicipisPerProvincia", String.class) }) {
            Cacheable cacheable = metode.getAnnotation(Cacheable.class);
            assertNotNull(cacheable, metode.getName());
            assertEquals("#result == null", cacheable.unless(), metode.getName());
        }
    }
}
