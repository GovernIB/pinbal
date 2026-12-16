package es.caib.pinbal.plugin.utils;

import org.slf4j.Logger;

public class LoggerPlugin {

	private boolean mostrarLogs = false;

	private Logger log;

	public LoggerPlugin(Logger log) {
		this.log = log;
	}

	public void setMostrarLogs(Boolean mostrarLogs) {
		this.mostrarLogs = mostrarLogs;
	}

	public void info(String msg) {

		try {
			if (mostrarLogs) {
				log.info(msg);
			}
		} catch (Exception ex) {
			log.error("Error creant el log ", ex);
		}
	}

	public void debug(String msg) {

		try {
			if (mostrarLogs) {
				log.debug(msg);
			}
		} catch (Exception ex) {
			log.error("Error creant el log ", ex);
		}
	}

}
