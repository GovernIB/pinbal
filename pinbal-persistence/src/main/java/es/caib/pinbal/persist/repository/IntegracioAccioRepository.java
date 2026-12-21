/**
 *
 */
package es.caib.pinbal.persist.repository;

import es.caib.pinbal.logic.intf.dto.IntegracioAccioEstatEnumDto;
import es.caib.pinbal.logic.intf.dto.IntegracioAccioTipusEnumDto;
import es.caib.pinbal.persist.entity.IntegracioAccioEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;

/**
 * Definició dels mètodes necessaris per a gestionar un monitor d'integració
 *
 * @author Limit Tecnologies <limit@limit.es>
 */
public interface IntegracioAccioRepository extends JpaRepository<IntegracioAccioEntity, Long> {

	@Query( " from IntegracioAccioEntity mon " +
			"where lower(mon.codi) like lower(:codiMonitor) " +
			"  and (:isDataIniciNull = true or mon.data >= :dataInici) " +
			"  and (:isDataFiNull = true or mon.data < :dataFi) " +
			"  and (:isNullDescripcio = true or lower(mon.descripcio) like lower('%'||:descripcio||'%')) " +
			"  and (:isNullEstat = true or mon.estat like :estat) " +
			"  and (:isNullTipus = true or mon.tipus like :tipus) " +
			"  and (:isNullPeticio = true or lower(mon.idPeticio) like lower('%'||:idPeticio||'%')) " +
			"  and (:isNullCodiUsuari = true or lower(mon.codiUsuari) like lower('%'||:codiUsuari||'%')) " +
			"  and (:isNullEntitat = true or lower(mon.codiEntitat) like lower('%'||:codiEntitat||'%')) " +
			"order by mon.id desc")
	Page<IntegracioAccioEntity> findByFiltrePaginat(
			@Param("codiMonitor") String codiMonitor,
			@Param("isDataIniciNull") boolean isDataIniciNull,
			@Param("dataInici") Date dataInici,
			@Param("isDataFiNull") boolean isDataFiNull,
			@Param("dataFi") Date dataFi,
			@Param("isNullDescripcio") boolean isNullDescripcio,
			@Param("descripcio") String descripcio,
			@Param("isNullEstat") boolean isNullEstat,
			@Param("estat") IntegracioAccioEstatEnumDto estat,
			@Param("isNullTipus") boolean isNullTipus,
			@Param("tipus") IntegracioAccioTipusEnumDto tipus,
			@Param("isNullPeticio") boolean isNullPeticio,
			@Param("idPeticio") String idPeticio,
			@Param("isNullCodiUsuari") boolean isNullCodiUsuari,
			@Param("codiUsuari") String codiUsuari,
			@Param("isNullEntitat") boolean isNullEntitat,
			@Param("codiEntitat") String codiEntitat,
			Pageable pageable);

	@Query( "select count(mon) " +
			"from " +
			"IntegracioAccioEntity mon " +
			"where " +
			"lower(mon.codi) like lower(:codi)")
	public Integer countByCodi(
			@Param("codi") String codi);

	@Query( "select count(mon) " +
			"from " +
			"IntegracioAccioEntity mon "
			)
	public Integer countAll();

	/** Esborra les dades filtrant pel codi */
	@Modifying
	@Query("delete from IntegracioAccioEntity mon " +
			"where mon.codi = :codi")
	public void deleteByCodiMonitor(
			@Param("codi") String codi);

	/** Esborra totes les dades */
	@Modifying
	@Query("delete from IntegracioAccioEntity mon ")
	public void deleteAll();

	@Query(	"select mon.codi, count(mon)" +
			"from IntegracioAccioEntity mon " +
			"where mon.estat = 'ERROR' " +
			"and mon.data >= :dataInici " +
			"group by mon.codi ")
	public List<Object[]> countErrorsGroupByCodi(
			@Param("dataInici") Date dataInici);

	@Query(	" 	select count(mon) " +
			"	from IntegracioAccioEntity mon " +
			"	where mon.data < :data ")
	public Integer countMonitorByDataBefore(
			@Param("data") Date data);

	/** Esborra les dades anteriors a la data passada per paràmetre. */
	@Modifying
	@Query(	"delete from IntegracioAccioEntity mon " +
			"where mon.data < :data ")
	public void deleteDataBefore(
			@Param("data") Date data);

	@Query(	"select count(mon)" +
			"from IntegracioAccioEntity mon " +
			"where mon.estat = 'ERROR' " +
			"and mon.codi= :codi")
	long countErrorsByCodi(@Param("codi") String codi);

	@Query(	"select mon.codi, count(mon)" +
			"from IntegracioAccioEntity mon " +
			"where mon.estat = 'ERROR' " +
			"group by mon.codi ")
	public List<Object[]> countErrorsGroupByCodi();




	@Modifying
	@Query(value = "UPDATE PBL_MON_INT " +
			"SET CREATEDBY_CODI = CASE WHEN CREATEDBY_CODI = :codiAntic THEN :codiNou ELSE CREATEDBY_CODI END, " +
			"    LASTMODIFIEDBY_CODI = CASE WHEN LASTMODIFIEDBY_CODI = :codiAntic THEN :codiNou ELSE LASTMODIFIEDBY_CODI END " +
			"WHERE CREATEDBY_CODI = :codiAntic OR LASTMODIFIEDBY_CODI = :codiAntic",
			nativeQuery = true)
	int updateUsuariAuditoria(@Param("codiAntic") String codiAntic, @Param("codiNou") String codiNou);

	@Modifying
	@Query(value = "UPDATE PBL_MON_INT SET CREATEDBY_CODI = :codiNou WHERE CREATEDBY_CODI = :codiAntic", nativeQuery = true)
	int updateCreatedByCodi(@Param("codiAntic") String codiAntic, @Param("codiNou") String codiNou);

	@Modifying
	@Query(value = "UPDATE PBL_MON_INT SET LASTMODIFIEDBY_CODI = :codiNou WHERE LASTMODIFIEDBY_CODI = :codiAntic", nativeQuery = true)
	int updateLastModifiedByCodi(@Param("codiAntic") String codiAntic, @Param("codiNou") String codiNou);

	/** Canvi de codi d'usuari: l'usuari que ha fet l'acció (columna Usuari del monitor d'integracions). */
	@Modifying
	@Query(value = "UPDATE PBL_MON_INT SET CODI_USUARI = :codiNou WHERE CODI_USUARI = :codiAntic", nativeQuery = true)
	int updateCodiUsuari(@Param("codiAntic") String codiAntic, @Param("codiNou") String codiNou);

	/**
	 * Obtén un lot d'IDs de PBL_MON_INT anteriors a la data indicada, ordenats per ID, limitat per :batchSize.
	 * Oracle implementation (per defecte)
	 */
	@Query(value = "SELECT ID FROM (SELECT ID FROM PBL_MON_INT WHERE DATA < :data ORDER BY ID) WHERE ROWNUM <= :batchSize", nativeQuery = true)
	List<Long> findIdsBatchBefore(@Param("data") Date data, @Param("batchSize") int batchSize);

	/**
	 * PostgreSQL implementation
	 */
	@Query(value = "SELECT ID FROM PBL_MON_INT WHERE DATA < :data ORDER BY ID LIMIT :batchSize", nativeQuery = true)
	List<Long> findIdsBatchBeforePostgres(@Param("data") Date data, @Param("batchSize") int batchSize);

	/**
	 * Esborra en lot registres de PBL_MON_INT per ID.
	 */
	@Modifying
	@Query(value = "DELETE FROM PBL_MON_INT WHERE ID IN (:ids)", nativeQuery = true)
	int deleteByIds(@Param("ids") List<Long> ids);
}

