package es.caib.pinbal.logic.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverPropertyInfo;
import java.util.Properties;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ScspDataSourceFactoryBeanTest {

	@Test
	void foraDeJboss_creaPoolPropiAmbLesPropietatsDelDatasourcePrincipal() throws Exception {
		MockEnvironment env = new MockEnvironment()
				.withProperty("spring.datasource.url", "jdbc:oracle:thin:@//localhost:1521/PROVA")
				.withProperty("spring.datasource.username", "usuari")
				.withProperty("spring.datasource.password", "clau")
				.withProperty("spring.datasource.driver-class-name", DriverProva.class.getName());
		ScspDataSourceFactoryBean factoryBean = new ScspDataSourceFactoryBean();
		factoryBean.setEnvironment(env);

		DataSource ds = factoryBean.getObject();

		// El pool és mandrós: no es connecta fins que no es demana una connexió
		assertEquals("com.zaxxer.hikari.HikariDataSource", ds.getClass().getName());
		assertEquals("jdbc:oracle:thin:@//localhost:1521/PROVA", ds.getClass().getMethod("getJdbcUrl").invoke(ds));
		assertEquals("usuari", ds.getClass().getMethod("getUsername").invoke(ds));
		assertEquals("pinbalScspDS", ds.getClass().getMethod("getPoolName").invoke(ds));
		assertEquals(5, ds.getClass().getMethod("getMaximumPoolSize").invoke(ds));
		assertSame(ds, factoryBean.getObject());
		factoryBean.destroy();
	}

	@Test
	void foraDeJbossSenseUrl_llancaExcepcioEntenedora() {
		ScspDataSourceFactoryBean factoryBean = new ScspDataSourceFactoryBean();
		factoryBean.setEnvironment(new MockEnvironment());

		assertThrows(IllegalStateException.class, factoryBean::getObject);
	}

	@Test
	void dinsJboss_cercaElDatasourcePerJndi() {
		MockEnvironment env = new MockEnvironment()
				.withProperty("jboss.home.dir", "/opt/jboss")
				.withProperty("spring.datasource.url", "jdbc:oracle:thin:@//localhost:1521/PROVA");
		ScspDataSourceFactoryBean factoryBean = new ScspDataSourceFactoryBean();
		factoryBean.setEnvironment(env);

		// Sense contenidor no hi ha context JNDI: es demostra que no es crea el pool propi
		assertThrows(RuntimeException.class, factoryBean::getObject);
	}

	/** Driver JDBC buit: el driver d'Oracle no és al classpath de test i el pool no arriba a connectar. */
	public static class DriverProva implements Driver {
		@Override public Connection connect(String url, Properties info) { return null; }
		@Override public boolean acceptsURL(String url) { return true; }
		@Override public DriverPropertyInfo[] getPropertyInfo(String url, Properties info) { return new DriverPropertyInfo[0]; }
		@Override public int getMajorVersion() { return 1; }
		@Override public int getMinorVersion() { return 0; }
		@Override public boolean jdbcCompliant() { return false; }
		@Override public Logger getParentLogger() { return Logger.getGlobal(); }
	}

}
