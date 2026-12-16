package es.caib.pinbal.persist.repository;

import es.caib.pinbal.logic.intf.dto.AplicacioClientApiEnumDto;
import es.caib.pinbal.persist.entity.AplicacioClient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Date;

/**
 * Repositori del registre d'aplicacions client del recobriment.
 *
 * @author Límit Tecnologies
 */
public interface AplicacioClientRepository extends JpaRepository<AplicacioClient, Long> {

	/**
	 * Incrementa els comptadors d'una connexió existent amb una sola sentència, perquè
	 * peticions concurrents de la mateixa aplicació no es trepitgin.
	 *
	 * @return el nombre de files modificades (0 si la connexió encara no existeix).
	 */
	@Modifying
	@Query("update AplicacioClient a set " +
			"    a.numPeticions = a.numPeticions + 1, " +
			"    a.dataDarrera = :data, " +
			"    a.darreraIp = :ip " +
			"where a.usuariCodi = :usuariCodi " +
			"  and a.api = :api " +
			"  and a.client = :client")
	int registrarPeticioOk(
			@Param("usuariCodi") String usuariCodi,
			@Param("api") AplicacioClientApiEnumDto api,
			@Param("client") String client,
			@Param("ip") String ip,
			@Param("data") Date data);

	/**
	 * Com {@link #registrarPeticioOk} però comptant la petició com a errònia.
	 */
	@Modifying
	@Query("update AplicacioClient a set " +
			"    a.numPeticions = a.numPeticions + 1, " +
			"    a.numErrors = a.numErrors + 1, " +
			"    a.dataDarrera = :data, " +
			"    a.dataDarrerError = :data, " +
			"    a.darreraIp = :ip " +
			"where a.usuariCodi = :usuariCodi " +
			"  and a.api = :api " +
			"  and a.client = :client")
	int registrarPeticioError(
			@Param("usuariCodi") String usuariCodi,
			@Param("api") AplicacioClientApiEnumDto api,
			@Param("client") String client,
			@Param("ip") String ip,
			@Param("data") Date data);

	@Query("from AplicacioClient a " +
			"where (:esNullText = true " +
			"       or lower(a.usuariCodi) like lower(:text) " +
			"       or lower(a.client) like lower(:text)) " +
			"  and (:esNullApi = true or a.api = :api)")
	Page<AplicacioClient> findByFiltre(
			@Param("esNullText") boolean esNullText,
			@Param("text") String text,
			@Param("esNullApi") boolean esNullApi,
			@Param("api") AplicacioClientApiEnumDto api,
			Pageable pageable);

}
