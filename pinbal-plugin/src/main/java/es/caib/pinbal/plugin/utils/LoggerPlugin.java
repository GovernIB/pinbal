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

	/**
	 * Escriu a nivell INFO, igual que {@link #info(String)}: el que decideix si es mostra és la propietat
	 * es.caib.pinbal.log.plugin.*, no el nivell del logger. Amb log.debug, activar la propietat no tenia
	 * cap efecte si el servidor no tenia el logger del plugin a DEBUG.
	 */
	public void debug(String msg) {

		try {
			if (mostrarLogs) {
				log.info(msg);
			}
		} catch (Exception ex) {
			log.error("Error creant el log ", ex);
		}
	}

}
