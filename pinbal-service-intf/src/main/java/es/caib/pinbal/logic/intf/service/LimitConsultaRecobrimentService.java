package es.caib.pinbal.logic.intf.service;

import es.caib.pinbal.logic.intf.dto.LimitConsultaRecobrimentDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;

public interface LimitConsultaRecobrimentService {

	@PreAuthorize("hasRole('PBL_ADMIN')")
	LimitConsultaRecobrimentDto findById(Long id);

//    @PreAuthorize("hasRole('PBL_ADMIN')")
	LimitConsultaRecobrimentDto findByUsuariCodi(String usuariCodi);

	@PreAuthorize("hasRole('PBL_ADMIN')")
	LimitConsultaRecobrimentDto create(LimitConsultaRecobrimentDto limitCanviEstatDto);

	@PreAuthorize("hasRole('PBL_ADMIN')")
	LimitConsultaRecobrimentDto update(LimitConsultaRecobrimentDto limitCanviEstatDto);

	@PreAuthorize("hasRole('PBL_ADMIN')")
	LimitConsultaRecobrimentDto delete(Long limitCanviEstatId);

	@PreAuthorize("hasRole('PBL_ADMIN')")
	public Page<LimitConsultaRecobrimentDto> findAllPaged(Pageable pageable);
}
