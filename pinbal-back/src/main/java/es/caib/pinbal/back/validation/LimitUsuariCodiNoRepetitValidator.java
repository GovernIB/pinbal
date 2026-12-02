/**
 *
 */
package es.caib.pinbal.back.validation;

import es.caib.pinbal.logic.intf.dto.LimitConsultaRecobrimentDto;
import es.caib.pinbal.logic.intf.service.LimitConsultaRecobrimentService;
import org.apache.commons.beanutils.BeanUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import java.util.Objects;


/**
 * Constraint de validació que controla que no es repeteixi
 * el codi d'usuari al limit de consultes per reobriment.
 *
 * @author Limit Tecnologies <limit@limit.es>
 */
public class LimitUsuariCodiNoRepetitValidator implements ConstraintValidator<LimitUsuariCodiNoRepetit, Object> {

	private String campId;
	private String campCodi;

	@Autowired
	private LimitConsultaRecobrimentService limitService;

	@Override
	public void initialize(final LimitUsuariCodiNoRepetit constraintAnnotation) {
		this.campId = constraintAnnotation.campId();
		this.campCodi = constraintAnnotation.campCodi();
	}

	@Override
	public boolean isValid(final Object value, final ConstraintValidatorContext context) {
		try {
			final String id = BeanUtils.getProperty(value, campId);
			final String codi = BeanUtils.getProperty(value, campCodi);
			LimitConsultaRecobrimentDto limit = limitService.findByUsuariCodi(codi);
			if (limit == null) {
				return true;
			} else {
				return Objects.equals(id, limit.getId().toString());
			}
        } catch (final Exception ex) {
        	LOGGER.error("Error en la validació de limit de consulta per reobriment", ex);
        }
        return false;
	}

	private static final Logger LOGGER = LoggerFactory.getLogger(LimitUsuariCodiNoRepetitValidator.class);

}
