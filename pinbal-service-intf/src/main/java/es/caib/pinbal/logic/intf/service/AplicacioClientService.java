package es.caib.pinbal.logic.intf.service;

import es.caib.pinbal.logic.intf.dto.AplicacioClientApiEnumDto;
import es.caib.pinbal.logic.intf.dto.AplicacioClientDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;

/**
 * Registre de les aplicacions client que es connecten a PINBAL per recobriment (#368).
 *
 * @author Límit Tecnologies
 */
public interface AplicacioClientService {

	/**
	 * Registra una petició de recobriment de l'usuari autenticat. Crea la connexió si
	 * és la primera vegada que l'aplicació es connecta amb aquesta API i aquest client,
	 * i si no, n'actualitza la darrera connexió i els comptadors.
	 *
	 * @param api    API per la qual s'ha fet la petició.
	 * @param client identificació del client (capçalera User-Agent); pot ser null.
	 * @param ip     adreça IP d'origen; pot ser null.
	 * @param error  true si la petició ha acabat amb error.
	 */
	@PreAuthorize("hasRole('PBL_WS')")
	void registrarPeticio(AplicacioClientApiEnumDto api, String client, String ip, boolean error);

	/**
	 * Consulta paginada de les connexions registrades.
	 *
	 * @param text filtre sobre el codi d'usuari o el client (pot ser null).
	 * @param api  filtre per API (pot ser null).
	 */
	@PreAuthorize("hasRole('PBL_ADMIN')")
	Page<AplicacioClientDto> findAmbFiltrePaginat(String text, AplicacioClientApiEnumDto api, Pageable pageable);

}
