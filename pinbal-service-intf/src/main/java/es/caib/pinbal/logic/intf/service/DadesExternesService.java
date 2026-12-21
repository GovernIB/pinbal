/**
 * 
 */
package es.caib.pinbal.logic.intf.service;

import es.caib.pinbal.logic.intf.dto.IdiomaEnumDto;
import es.caib.pinbal.plugin.dadescomuns.Municipi;
import es.caib.pinbal.plugin.SistemaExternException;
import es.caib.pinbal.plugin.dadescomuns.Pais;
import es.caib.pinbal.plugin.dadescomuns.Provincia;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

/**
 * Mètodes per a obtenir dades de fonts externes.
 * 
 * @author Limit Tecnologies <limit@limit.es>
 */
public interface DadesExternesService {

	/**
	 * Retorna el llistat de totes les províncies en format
	 * JSON.
	 * 
	 * @return el llistat de províncies.
	 */
	@PreAuthorize("isAuthenticated()")
	List<Provincia> findProvincies(IdiomaEnumDto idioma);

	/**
	 * Retorna el llistat dels municipis d'una província en
	 * format JSON.
	 * 
	 * @param provinciaCodi
	 *            El codi de la província.
	 * @return el llistat de municipis.
	 */
	@PreAuthorize("isAuthenticated()")
	public List<Municipi> findMunicipisPerProvincia(String provinciaCodi);

	/**
	 * Retorna el llistat de tots els països en format
	 * JSON.
	 * 
	 * @return el llistat de països.
	 */
	List<Pais> findPaisos(IdiomaEnumDto idioma);

	/**
	 * Comprova la connexió amb el servei de dades comunes per al diagnòstic de la integració.
	 * Consulta els països sense memòria cau.
	 *
	 * @throws SistemaExternException si el servei no respon o no retorna cap país.
	 */
	void provarConnexio() throws SistemaExternException;

}
