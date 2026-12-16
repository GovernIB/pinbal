package es.caib.pinbal.api.interna.config;

import es.caib.pinbal.api.interna.filter.AplicacioClientFilter;
import es.caib.pinbal.logic.intf.service.AplicacioClientService;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

/**
 * Registre del filtre que enregistra les aplicacions client del recobriment (#368).
 *
 * L'ordre 0 el situa darrere el filtre de Spring Security (-100), de manera que només
 * arriben les peticions autenticades i autoritzades.
 *
 * @author Límit Tecnologies
 */
@Configuration
public class AplicacioClientFilterConfig {

	static final int FILTER_ORDER = 0;

	@Bean
	public FilterRegistrationBean<AplicacioClientFilter> aplicacioClientFilterRegistration(
			@Lazy AplicacioClientService aplicacioClientService) {
		FilterRegistrationBean<AplicacioClientFilter> registration = new FilterRegistrationBean<>(
				new AplicacioClientFilter(aplicacioClientService));
		registration.setName("aplicacioClientFilter");
		registration.addUrlPatterns("/recobriment", "/recobriment/*", "/ws/recobriment", "/ws/recobriment/*");
		registration.setOrder(FILTER_ORDER);
		return registration;
	}

}
