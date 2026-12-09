package es.caib.pinbal.logic.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.FactoryBean;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.EnvironmentAware;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.datasource.lookup.JndiDataSourceLookup;

import javax.sql.DataSource;

/**
 * Datasource independent per a les llibreries SCSP.
 *
 * La llibreria SCSP gestiona les seves pròpies transaccions JDBC (beginTransaction/commit),
 * per això necessita un datasource que no participi en transaccions JTA:
 * <ul>
 *   <li>Dins JBoss s'obté per JNDI ({@value #JNDI_NAME}, definit amb jta="false").</li>
 *   <li>Fora de JBoss (execució Spring Boot en local) no hi ha JNDI: es crea un pool JDBC
 *       propi amb les mateixes propietats de connexió que el datasource principal
 *       (spring.datasource.*), igual que fa el datasource SCSP de JBoss.</li>
 * </ul>
 *
 * @author Limit Tecnologies
 */
@Slf4j
public class ScspDataSourceFactoryBean implements FactoryBean<DataSource>, EnvironmentAware, DisposableBean {

	public static final String JNDI_NAME = "java:jboss/datasources/pinbalScspDS";
	private static final String POOL_NAME = "pinbalScspDS";
	private static final int POOL_MAX_SIZE = 5;

	private Environment environment;
	private DataSource dataSource;
	private boolean poolPropi;

	@Override
	public void setEnvironment(Environment environment) {
		this.environment = environment;
	}

	@Override
	public synchronized DataSource getObject() {
		if (dataSource == null) {
			if (environment.getProperty("jboss.home.dir") != null) {
				log.debug("Obtenint el datasource SCSP per JNDI (" + JNDI_NAME + ")");
				dataSource = new JndiDataSourceLookup().getDataSource(JNDI_NAME);
			} else {
				dataSource = creaPoolPropi();
				poolPropi = true;
			}
		}
		return dataSource;
	}

	private DataSource creaPoolPropi() {
		String url = environment.getProperty("spring.datasource.url");
		if (url == null) {
			throw new IllegalStateException(
					"Fora de JBoss el datasource SCSP es crea a partir de spring.datasource.url, que no està configurada");
		}
		log.info("Creant el datasource SCSP sense JNDI (url=" + url + ")");
		DataSource ds = DataSourceBuilder.create()
				.url(url)
				.username(environment.getProperty("spring.datasource.username"))
				.password(environment.getProperty("spring.datasource.password"))
				.driverClassName(environment.getProperty("spring.datasource.driver-class-name"))
				.build();
		configuraPool(ds);
		return ds;
	}

	/** Si el pool és Hikari (el per defecte de Spring Boot), l'identifiquem i en limitem la mida. */
	private static void configuraPool(DataSource ds) {
		if ("com.zaxxer.hikari.HikariDataSource".equals(ds.getClass().getName())) {
			try {
				ds.getClass().getMethod("setPoolName", String.class).invoke(ds, POOL_NAME);
				ds.getClass().getMethod("setMaximumPoolSize", int.class).invoke(ds, POOL_MAX_SIZE);
			} catch (ReflectiveOperationException ex) {
				log.warn("No s'ha pogut configurar el pool del datasource SCSP", ex);
			}
		}
	}

	@Override
	public Class<?> getObjectType() {
		return DataSource.class;
	}

	@Override
	public boolean isSingleton() {
		return true;
	}

	@Override
	public void destroy() throws Exception {
		// Només tancam el pool que hem creat nosaltres; el de JNDI el gestiona JBoss
		if (poolPropi && dataSource instanceof AutoCloseable) {
			((AutoCloseable) dataSource).close();
		}
	}

}
