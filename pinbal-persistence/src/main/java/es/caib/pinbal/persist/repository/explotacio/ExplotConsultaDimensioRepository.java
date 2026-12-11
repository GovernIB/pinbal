package es.caib.pinbal.persist.repository.explotacio;

import es.caib.pinbal.persist.entity.explotacio.ExplotConsultaDimensioEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ExplotConsultaDimensioRepository extends JpaRepository<ExplotConsultaDimensioEntity, Long> {

    @Query("from ExplotConsultaDimensioEntity order by entitatId, procedimentId, serveiCodi, usuariCodi")
    List<ExplotConsultaDimensioEntity> findAllOrdered();




    /** Condició que relaciona una dimensió de l'usuari antic (o) amb la dimensió equivalent de l'usuari nou (n). */
    String DIM_EQUIVALENT = "n.USUARI_CODI = :codiNou " +
            "AND (n.ENTITAT_ID = o.ENTITAT_ID OR (n.ENTITAT_ID IS NULL AND o.ENTITAT_ID IS NULL)) " +
            "AND (n.PROCEDIMENT_ID = o.PROCEDIMENT_ID OR (n.PROCEDIMENT_ID IS NULL AND o.PROCEDIMENT_ID IS NULL)) " +
            "AND (n.SERVEI_CODI = o.SERVEI_CODI OR (n.SERVEI_CODI IS NULL AND o.SERVEI_CODI IS NULL))";

    /**
     * Fusió d'usuaris: els fets de les dimensions de l'usuari antic que ja tenen una dimensió equivalent
     * per a l'usuari nou passen a aquesta dimensió (les consultes d'estadístiques sumen els fets per dimensió).
     */
    @Modifying
    @Query(value = "UPDATE PBL_EXPLOT_CONSULTA_FET f SET DIMENSIO_ID = (" +
            "   SELECT n.ID FROM PBL_EXPLOT_CONSULTA_DIM n, PBL_EXPLOT_CONSULTA_DIM o " +
            "   WHERE o.ID = f.DIMENSIO_ID AND " + DIM_EQUIVALENT + ") " +
            "WHERE f.DIMENSIO_ID IN (" +
            "   SELECT o.ID FROM PBL_EXPLOT_CONSULTA_DIM o " +
            "   WHERE o.USUARI_CODI = :codiAntic " +
            "   AND EXISTS (SELECT 1 FROM PBL_EXPLOT_CONSULTA_DIM n WHERE " + DIM_EQUIVALENT + "))", nativeQuery = true)
    int mergeFetsDimensionsDuplicades(@Param("codiAntic") String codiAntic, @Param("codiNou") String codiNou);

    /** Fusió d'usuaris: elimina les dimensions de l'usuari antic que ja existeixen per a l'usuari nou (sense fets, prèviament traspassats). */
    @Modifying
    @Query(value = "DELETE FROM PBL_EXPLOT_CONSULTA_DIM o " +
            "WHERE o.USUARI_CODI = :codiAntic " +
            "AND EXISTS (SELECT 1 FROM PBL_EXPLOT_CONSULTA_DIM n WHERE " + DIM_EQUIVALENT + ")", nativeQuery = true)
    int deleteDimensionsDuplicades(@Param("codiAntic") String codiAntic, @Param("codiNou") String codiNou);

    @Modifying
    @Query(value = "UPDATE PBL_EXPLOT_CONSULTA_DIM SET USUARI_CODI = :codiNou WHERE USUARI_CODI = :codiAntic", nativeQuery = true)
    int updateUsuariCodi(@Param("codiAntic") String codiAntic, @Param("codiNou") String codiNou);
}
