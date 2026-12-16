package es.caib.pinbal.ejb;

import es.caib.pinbal.logic.intf.dto.LimitConsultaRecobrimentDto;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;

/**
 * EJB que implementa LimitConsultaRecobrimentService. Accedeix a la funcionalitat del service Spring amb una clase delegada.
 *
 * @author Límit Tecnologies
 */
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
@Primary
@Stateless
public class LimitConsultaRecobrimentService extends AbstractService<es.caib.pinbal.logic.intf.service.LimitConsultaRecobrimentService> implements es.caib.pinbal.logic.intf.service.LimitConsultaRecobrimentService {

	@Override
	public LimitConsultaRecobrimentDto findById(Long id) {
		return getDelegateService().findById(id);
	}

	@Override
	public LimitConsultaRecobrimentDto findByUsuariCodi(String usuariCodi) {
		return getDelegateService().findByUsuariCodi(usuariCodi);
	}

	@Override
	public LimitConsultaRecobrimentDto create(LimitConsultaRecobrimentDto limitCanviEstatDto) {
		return getDelegateService().create(limitCanviEstatDto);
	}

	@Override
	public LimitConsultaRecobrimentDto update(LimitConsultaRecobrimentDto limitCanviEstatDto) {
		return getDelegateService().update(limitCanviEstatDto);
	}

	@Override
	public LimitConsultaRecobrimentDto delete(Long limitCanviEstatId) {
		return getDelegateService().delete(limitCanviEstatId);
	}

	@Override
	public Page<LimitConsultaRecobrimentDto> findAllPaged(Pageable pageable) {
		return getDelegateService().findAllPaged(pageable);
	}

}
