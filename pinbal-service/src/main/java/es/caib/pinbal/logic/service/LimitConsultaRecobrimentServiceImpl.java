package es.caib.pinbal.logic.service;

import es.caib.pinbal.logic.helper.DtoMappingHelper;
import es.caib.pinbal.logic.intf.dto.LimitConsultaRecobrimentDto;
import es.caib.pinbal.logic.intf.service.LimitConsultaRecobrimentService;
import es.caib.pinbal.logic.intf.service.exception.NotFoundException;
import es.caib.pinbal.persist.entity.LimitConsultaRecobriment;
import es.caib.pinbal.persist.repository.LimitConsultaRecobrimentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@RequiredArgsConstructor
@Service
public class LimitConsultaRecobrimentServiceImpl implements LimitConsultaRecobrimentService {

	private final LimitConsultaRecobrimentRepository limitConsultaRecobrimentRepository;
	private final DtoMappingHelper dtoMappingHelper;

	@Transactional
	@Override
	public LimitConsultaRecobrimentDto create(LimitConsultaRecobrimentDto limitConsultaRecobrimentDto) {
		log.debug("Creant una nova limitConsultaRecobrimentDto (limitConsultaRecobrimentDto={})", limitConsultaRecobrimentDto);
		LimitConsultaRecobriment entity = LimitConsultaRecobriment.getBuilder(
			limitConsultaRecobrimentDto.getUsuariCodi(),
			limitConsultaRecobrimentDto.getDescripcio(),
			limitConsultaRecobrimentDto.getLimitMinutLaboral(),
			limitConsultaRecobrimentDto.getLimitMinutNoLaboral(),
			limitConsultaRecobrimentDto.getLimitDiaLaboral(),
			limitConsultaRecobrimentDto.getLimitDiaNoLaboral()
		).build();
		return dtoMappingHelper.getMapperFacade().map(
			limitConsultaRecobrimentRepository.save(entity),
			LimitConsultaRecobrimentDto.class);
	}

	@Transactional
	@Override
	public LimitConsultaRecobrimentDto update(
		LimitConsultaRecobrimentDto limitConsultaRecobrimentDto) {
		log.debug("Actualitzant limitConsultaRecobrimentDto existent (limitConsultaRecobrimentDto={})", limitConsultaRecobrimentDto);
		LimitConsultaRecobriment limitConsultaRecobrimentDtoEntity = limitConsultaRecobrimentRepository.findById(limitConsultaRecobrimentDto.getId()).orElseThrow(() -> new NotFoundException(limitConsultaRecobrimentDto.getId(), LimitConsultaRecobriment.class));
		limitConsultaRecobrimentDtoEntity.update(limitConsultaRecobrimentDto);
		return dtoMappingHelper.getMapperFacade().map(
			limitConsultaRecobrimentDtoEntity,
			LimitConsultaRecobrimentDto.class);
	}

	@Transactional
	@Override
	public LimitConsultaRecobrimentDto delete(Long id) {
		log.debug("Esborrant limitConsultaRecobrimentDto (id={})", id);
		LimitConsultaRecobriment limitConsultaRecobrimentDtoEntity = limitConsultaRecobrimentRepository.findById(id).orElseThrow(() -> new NotFoundException(id, LimitConsultaRecobriment.class));
		limitConsultaRecobrimentRepository.delete(limitConsultaRecobrimentDtoEntity);
		return dtoMappingHelper.getMapperFacade().map(
			limitConsultaRecobrimentDtoEntity,
			LimitConsultaRecobrimentDto.class);
	}

	@Override
	public Page<LimitConsultaRecobrimentDto> findAllPaged(Pageable pageable) {
		log.debug("Consulta de totls els limits de consulta per recobriment paginades (pageable={})", pageable);
		Page<LimitConsultaRecobriment> paginaEntitats = limitConsultaRecobrimentRepository.findAll(pageable);
		return dtoMappingHelper.pageEntities2pageDto(
			paginaEntitats,
			LimitConsultaRecobrimentDto.class,
			pageable);
	}

	@Transactional(readOnly = true)
	@Override
	public LimitConsultaRecobrimentDto findById(Long id) {
		log.debug("Consulta de limitConsultaRecobrimentDto (id={})", id);
		LimitConsultaRecobriment limitConsultaRecobrimentDtoEntity = limitConsultaRecobrimentRepository.findById(id).orElse(null);
		return dtoMappingHelper.getMapperFacade().map(
			limitConsultaRecobrimentDtoEntity,
			LimitConsultaRecobrimentDto.class);
	}

	@Override
	public LimitConsultaRecobrimentDto findByUsuariCodi(String usuariCodi) {
		log.debug("Consulta de limitConsultaRecobrimentDto (usuariCodi={})", usuariCodi);
		LimitConsultaRecobriment limitConsultaRecobrimentDtoEntity = limitConsultaRecobrimentRepository.findByUsuariCodi(usuariCodi);
		return dtoMappingHelper.getMapperFacade().map(
			limitConsultaRecobrimentDtoEntity,
			LimitConsultaRecobrimentDto.class);
	}

}
