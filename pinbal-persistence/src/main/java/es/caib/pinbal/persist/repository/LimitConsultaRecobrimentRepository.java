package es.caib.pinbal.persist.repository;

import es.caib.pinbal.persist.entity.LimitConsultaRecobriment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LimitConsultaRecobrimentRepository extends JpaRepository<LimitConsultaRecobriment, Long> {
	LimitConsultaRecobriment findByUsuariCodi(String usuariCodi);

	/**
	 * Canvi de codi d'usuari amb fusió: si l'usuari nou ja té límit, s'esborra el de l'usuari antic
	 * (es manté el de l'usuari nou). S'ha d'executar abans de {@link #updateUsuariCodi}.
	 */
	@Modifying
	@Query("delete from LimitConsultaRecobriment l " +
			"where l.usuariCodi = :codiAntic " +
			"  and exists (select n.id from LimitConsultaRecobriment n where n.usuariCodi = :codiNou)")
	int deleteUsuariCodiSiDuplicat(@Param("codiAntic") String codiAntic, @Param("codiNou") String codiNou);

	/** Canvi de codi d'usuari: el límit de l'usuari antic passa a l'usuari nou. */
	@Modifying
	@Query("update LimitConsultaRecobriment l set l.usuariCodi = :codiNou where l.usuariCodi = :codiAntic")
	int updateUsuariCodi(@Param("codiAntic") String codiAntic, @Param("codiNou") String codiNou);
}
