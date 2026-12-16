package es.caib.pinbal.logic.helper;

import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RequiredArgsConstructor
@Component
public class LoggerHelper {

    private final ConfigHelper configHelper;

    @Setter
    private static Map<String, Boolean> logs = new HashMap<>();

    private static LoggerHelper INSTANCE = null;

    public static LoggerHelper getInstance() {
        return INSTANCE;
    }

    @PostConstruct
    public void postConstruct() {
        INSTANCE = this;
    }

    public static final String PREFIX = "es.caib.pinbal.log.";
	public static final String PREFIX_TIPUS =  PREFIX + "tipus.";
	public static final String PREFIX_PLUGIN = PREFIX + "plugin.";
    public static final String PREFIX_SERVEI = PREFIX + "servei.";


	public void info(String msg, Logger log, String... tipus) {
		if (log != null && Arrays.stream(tipus).anyMatch(this::mostrarLog)) {
			log.info(Arrays.toString(tipus) + ">>> " + msg);
		}
	}

	public void info(String msg, Exception ex, Logger log, String... tipus) {
		if (log != null && Arrays.stream(tipus).anyMatch(this::mostrarLog)) {
			log.info(Arrays.toString(tipus) + ">>> " + msg, ex);
		}
	}

	public void debug(String msg, Logger log, String... tipus) {
		if (log != null && Arrays.stream(tipus).anyMatch(this::mostrarLog)) {
			log.debug(Arrays.toString(tipus) + ">>> " + msg);
		}
	}

	public void debug(String msg, Exception ex, Logger log, String... tipus) {
		if (log != null && Arrays.stream(tipus).anyMatch(this::mostrarLog)) {
			log.debug(Arrays.toString(tipus) + ">>> " + msg, ex);
		}
	}

    private boolean mostrarLog(String tipus) {

        if (tipus == null) {
            return false;
        }
        if (!logs.containsKey(tipus)) {
			getLog(tipus);
        }
        return logs.get(tipus);
    }

    private void getLog(String tipus) {

        try {
            logs.put(tipus, this.findLogConfig(tipus));
        } catch (Exception ex) {
            logs.put(tipus, false);
            log.error("Error obtenint la config key ", ex);
        }
    }

    private boolean findLogConfig(String tipus) {
		if (configHelper.getConfig(PREFIX_TIPUS + tipus) != null) {
			return configHelper.getConfigAsBoolean(PREFIX_TIPUS + tipus);
		} else if (configHelper.getConfig(PREFIX_PLUGIN + tipus) != null) {
			return configHelper.getConfigAsBoolean(PREFIX_PLUGIN + tipus);
		} else if (configHelper.getConfig(PREFIX_SERVEI + tipus) != null) {
			return configHelper.getConfigAsBoolean(PREFIX_SERVEI + tipus);
		}
		return false;
    }

    public static void resetLogs() {
        logs = new HashMap<>();
    }

    public enum LoggingTipus {

        GENERIC,
        CONSULTA,
        CONS_MULT,
        CONS_REC,
        CONS_REC_MULT;

    }

}
