package es.caib.pinbal.persist.repository;

import es.caib.pinbal.persist.entity.LimitConsultaRecobriment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LimitConsultaRecobrimentRepository extends JpaRepository<LimitConsultaRecobriment, Long> {
	LimitConsultaRecobriment findByUsuariCodi(String usuariCodi);
}
