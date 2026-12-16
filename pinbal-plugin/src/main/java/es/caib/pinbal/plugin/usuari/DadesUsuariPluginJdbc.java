/**
 *
 */
package es.caib.pinbal.plugin.usuari;

import es.caib.comanda.ms.salut.helper.IntegracioApp;
import es.caib.pinbal.plugin.PluginMetricHelper;
import es.caib.pinbal.plugin.SistemaExternException;
import es.caib.pinbal.plugin.utils.LoggerPlugin;
import org.fundaciobit.pluginsib.core.v3.utils.AbstractPluginProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * Implementació del plugin de consulta de dades d'usuaris emprant JDBC.
 *
 * @author Limit Tecnologies <limit@limit.es>
 */
public class DadesUsuariPluginJdbc extends AbstractPluginProperties implements DadesUsuariPlugin {

	private LoggerPlugin loggerPlugin = new LoggerPlugin(LOGGER);

	public DadesUsuariPluginJdbc(String propertyKeyBase, Properties properties) {
		super(propertyKeyBase, properties);
		PluginMetricHelper.addEndpoint(IntegracioApp.USR, getDatasourceJndiName());
		loggerPlugin.setMostrarLogs(Boolean.parseBoolean(properties.getProperty("es.caib.pinbal.log.plugin.USUARIS")));
	}

	@Override
	public DadesUsuari consultarAmbUsuariCodi(String usuariCodi) throws SistemaExternException {
		loggerPlugin.debug("Consulta de les dades de l'usuari (codi=" + usuariCodi + ")");
		return consultaDadesUsuari(
				getJdbcQueryUsuariCodi(),
				"codi",
				usuariCodi);
	}

	@Override
	public DadesUsuari consultarAmbUsuariNif(String usuariNif) throws SistemaExternException {
		loggerPlugin.debug("Consulta de les dades de l'usuari (nif=" + usuariNif + ")");
		return consultaDadesUsuari(
				getJdbcQueryUsuariNif(),
				"nif",
				usuariNif);
	}

	@Override
	public DadesUsuari consultarAmbUsuariNom(String usuariNom) throws SistemaExternException {
		loggerPlugin.debug("Consulta de les dades de l'usuari (nom=" + usuariNom + ")");
		return consultaDadesUsuari(
				getJdbcQueryUsuariNom(),
				"nom",
				usuariNom);
	}

	@Override
	public List<DadesUsuari> consultarAmbUsuariAny(String text) throws SistemaExternException {
		loggerPlugin.debug("Consulta de les dades dels usuaris (text=" + text + ")");
		return consultaDadesUsuariList(
				getJdbcQueryUsuariAny(),
				"text",
				text);
	}


	@Override
	public List<DadesUsuari> findAmbGrup(
			String grupCodi) throws SistemaExternException {
		loggerPlugin.debug("Consulta dels usuaris del grup (grupCodi=" + grupCodi + ")");
		return consultaDadesUsuariList(
				getJdbcQueryUsuariGrup(),
				"grup",
				grupCodi);
	}

	private DadesUsuari consultaDadesUsuari(
			String sqlQuery,
			String paramName,
			String paramValue) throws SistemaExternException {

		DadesUsuari dadesUsuari = null;
		Connection con = null;
		PreparedStatement ps = null;
        long start = System.currentTimeMillis();
        try {
			Context initContext = new InitialContext();
			DataSource ds = (DataSource)initContext.lookup(getDatasourceJndiName());
			con = ds.getConnection();
			if (sqlQuery.contains("?")) {
				ps = con.prepareStatement(sqlQuery);
				ps.setString(1, paramValue);
			} else if (sqlQuery.contains(":" + paramName)) {
				ps = con.prepareStatement(
						sqlQuery.replace(":" + paramName, "'" + paramValue + "'"));
			} else {
				ps = con.prepareStatement(sqlQuery);
			}
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				dadesUsuari = new DadesUsuari();
				dadesUsuari.setCodi(rs.getString(1));
				dadesUsuari.setNom(rs.getString(2));
				dadesUsuari.setNif(rs.getString(3));
				dadesUsuari.setEmail(rs.getString(4));
			}
		} catch (Exception ex) {
            PluginMetricHelper.addErrorOperation(IntegracioApp.USR);
			throw new SistemaExternException(ex);
		} finally {
			try {
				if (ps != null) ps.close();
			} catch (Exception ex) {
				LOGGER.error("Error al tancar el PreparedStatement", ex);
			}
			try {
				if (con != null) con.close();
			} catch (Exception ex) {
				LOGGER.error("Error al tancar la connexió", ex);
			}
		}
		if (dadesUsuari != null) {
			dadesUsuari.setRols(
					consultaRolsUsuari(
							"codi",
							dadesUsuari.getCodi()));
		}
        PluginMetricHelper.addSuccessOperation(IntegracioApp.USR, System.currentTimeMillis() - start);
		return dadesUsuari;
	}

	private List<DadesUsuari> consultaDadesUsuariList(
			String sqlQuery,
			String paramName,
			String paramValue) throws SistemaExternException {
		List<DadesUsuari> llistaUsuaris = new ArrayList<DadesUsuari>();
		Connection con = null;
		PreparedStatement ps = null;
        long start = System.currentTimeMillis();
        try {
			Context initContext = new InitialContext();
			DataSource ds = (DataSource)initContext.lookup(getDatasourceJndiName());
			con = ds.getConnection();
			if (sqlQuery.contains("?")) {
				ps = con.prepareStatement(sqlQuery);
				ps.setString(1, paramValue);
			} else if (sqlQuery.contains(":" + paramName)) {
				ps = con.prepareStatement(
						sqlQuery.replace(":" + paramName, "'" + paramValue + "'"));
			} else {
				ps = con.prepareStatement(sqlQuery);
			}
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				DadesUsuari dadesUsuari = new DadesUsuari();
				dadesUsuari.setCodi(rs.getString(1));
				dadesUsuari.setNom(rs.getString(2));
				dadesUsuari.setNif(rs.getString(3));
				dadesUsuari.setEmail(rs.getString(4));
				llistaUsuaris.add(dadesUsuari);
			}
		} catch (Exception ex) {
            PluginMetricHelper.addErrorOperation(IntegracioApp.USR);
			throw new SistemaExternException(ex);
		} finally {
			try {
				if (ps != null) ps.close();
			} catch (Exception ex) {
				LOGGER.error("Error al tancar el PreparedStatement", ex);
			}
			try {
				if (con != null) con.close();
			} catch (Exception ex) {
				LOGGER.error("Error al tancar la connexió", ex);
			}
		}
        PluginMetricHelper.addSuccessOperation(IntegracioApp.USR, System.currentTimeMillis() - start);
		return llistaUsuaris;
	}

	private String[] consultaRolsUsuari(
			String paramName,
			String paramValue) throws SistemaExternException {
		String sqlQuery = getJdbcQueryUsuariRols();
		if (sqlQuery == null)
			return null;
		Connection con = null;
		PreparedStatement ps = null;
		List<String> rols = new ArrayList<String>();
		try {
			Context initContext = new InitialContext();
			DataSource ds = (DataSource)initContext.lookup(getDatasourceJndiName());
			con = ds.getConnection();
			if (sqlQuery.contains("?")) {
				ps = con.prepareStatement(sqlQuery);
				ps.setString(1, paramValue);
			} else if (sqlQuery.contains(":" + paramName)) {
				ps = con.prepareStatement(
						sqlQuery.replace(":" + paramName, "'" + paramValue + "'"));
			} else {
				ps = con.prepareStatement(sqlQuery);
			}
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				rols.add(rs.getString(1));
			}
		} catch (Exception ex) {
			throw new SistemaExternException(ex);
		} finally {
			try {
				if (ps != null) ps.close();
			} catch (Exception ex) {
				LOGGER.error("Error al tancar el PreparedStatement", ex);
			}
			try {
				if (con != null) con.close();
			} catch (Exception ex) {
				LOGGER.error("Error al tancar la connexió", ex);
			}
		}
		return rols.toArray(new String[rols.size()]);
	}

	private String getDatasourceJndiName() {
		return this.getProperty("jdbc.datasource.jndi.name");
	}
	private String getJdbcQueryUsuariCodi() {
		String query = this.getProperty("jdbc.query");
		if (query == null || query.isEmpty())
			query = this.getProperty("jdbc.query.codi");
		return query;
	}
	private String getJdbcQueryUsuariNif() {
		return this.getProperty("jdbc.query.nif");
	}
	private String getJdbcQueryUsuariNom() {
		return this.getProperty("jdbc.query.nom");
	}
	private String getJdbcQueryUsuariAny() {
		return this.getProperty("jdbc.query.any");
	}
	private String getJdbcQueryUsuariRols() {
		return this.getProperty("jdbc.query.rols");
	}
	private String getJdbcQueryUsuariGrup() {
		return this.getProperty("jdbc.query.grup");
	}

	private static final Logger LOGGER = LoggerFactory.getLogger(DadesUsuariPluginJdbc.class);

}
