package es.caib.pinbal.plugin.utils;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

class LoggerPluginTest {

    @Test
    void debug_ambLogsActivats_escriuAInfo() {
        Logger log = mock(Logger.class);
        LoggerPlugin loggerPlugin = new LoggerPlugin(log);
        loggerPlugin.setMostrarLogs(true);

        loggerPlugin.debug("missatge");

        // La propietat de logs del plugin ha de ser suficient: no s'ha de dependre del nivell DEBUG
        verify(log).info("missatge");
        verify(log, never()).debug(anyString());
    }

    @Test
    void debug_ambLogsDesactivats_noEscriu() {
        Logger log = mock(Logger.class);
        LoggerPlugin loggerPlugin = new LoggerPlugin(log);
        loggerPlugin.setMostrarLogs(false);

        loggerPlugin.debug("missatge");

        verifyNoInteractions(log);
    }

    @Test
    void info_ambLogsActivats_escriuAInfo() {
        Logger log = mock(Logger.class);
        LoggerPlugin loggerPlugin = new LoggerPlugin(log);
        loggerPlugin.setMostrarLogs(true);

        loggerPlugin.info("missatge");

        verify(log).info("missatge");
    }
}
