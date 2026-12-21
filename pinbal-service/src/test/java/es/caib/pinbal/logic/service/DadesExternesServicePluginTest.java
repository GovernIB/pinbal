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
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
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
        when(configHelper.getEnvironmentProperties()).thenReturn(new Properties());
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
}
