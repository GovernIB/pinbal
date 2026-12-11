/**
 * 
 */
package es.caib.pinbal.logic.intf.service;

import es.caib.pinbal.logic.intf.dto.EntitatUsuariDto;
import es.caib.pinbal.logic.intf.dto.InformeUsuariDto;
import es.caib.pinbal.logic.intf.dto.UsuariDto;
import es.caib.pinbal.logic.intf.service.exception.EntitatNotFoundException;
import es.caib.pinbal.logic.intf.service.exception.EntitatUsuariNotFoundException;
import es.caib.pinbal.logic.intf.service.exception.EntitatUsuariProtegitException;
import es.caib.pinbal.logic.intf.service.exception.UsuariExternNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

/**
 * Declaració dels mètodes per al manteniment dels usuaris.
 * 
 * @author Limit Tecnologies <limit@limit.es>
 */
public interface UsuariService {

	/**
	 * Inicialitza les dades de l'usuari actual a la taula d'usuaris consultant
	 * el plugin de dades d'usuari.
	 */
	@PreAuthorize("isAuthenticated()")
	public void inicialitzarUsuariActual();

	/**
	 * Consulta les entitats segons el filtre.
	 * 
	 * @param codi
	 *            Codi a cercar.
	 * @param nom
	 *            Nom a cercar.
	 * @param paginacioAmbOrdre
	 *            Paràmetres per a la paginació i ordenació dels resultats.
	 * @return El llistat d'entitats paginat.
	 */
	@PreAuthorize("hasRole('PBL_ADMIN')")
	public Page<EntitatUsuariDto> findAmbFiltrePaginat(
			Long id_entitat,
			Boolean isRepresentant,
			Boolean isDelegat,
			Boolean isAuditor,
			Boolean isAplicacio,
			String codi,
			String nom,
			String nif,
			String departament,
			Pageable pageable);
	
	/**
	 * Obté les dades de l'usuari actual del sistema extern definit al plugin
	 * de dades d'usuari.
	 * 
	 * @return Les dades de l'usuari.
	 */
	@PreAuthorize("isAuthenticated()")
	public UsuariDto getDades();

	/**
	 * Obté les dades d'un usuari del sistema extern definit al plugin
	 * de dades d'usuari.
	 * 
	 * @param usuariCodi
	 *            El codi de l'usuari.
	 * 
	 * @return Les dades de l'usuari.
	 */
	@PreAuthorize("isAuthenticated()")
	public UsuariDto getDades(
			String usuariCodi);

	/**
	 * Actualitza les dades d'un usuari  per a un administrador.
	 * 
	 * @param id
	 *            Atribut id de l'entitat.
	 * @param codi
	 *            Codi de l'usuari.
	 * @param nif
	 *            NIF de l'usuari.
	 * @param departament
	 *            Departament de l'usuari.
	 * @param representant
	 *            Indica si l'usuari és representant de l'entitat.
	 * @param delegat
	 *            Indica si l'usuari és delegat de l'entitat.
	 * @param auditor
	 *            Indica si l'usuari és auditor de l'entitat.
	 * @param aplicacio
	 *            Indica si l'usuari és una aplicació amb accés a l'entitat.
	 * @param afegir
	 *            Si es false els rols s'han de configurar talment. Si és
	 *            true s'han d'afegir.
	 * @param actiu
	 *            Indica si l'usuari està actiu.
	 * @throws EntitatNotFoundException
	 *            Si no hi ha cap entitat amb l'id especificat.
	 * @throws UsuariExternNotFoundException
	 *            Si l'usuari no existeix al sistema extern.
	 */
	@PreAuthorize("hasRole('PBL_ADMIN')")
	public void actualitzarDadesAdmin(
			Long id,
			String codi,
			String nif,
			String departament,
			boolean representant,
			boolean delegat,
			boolean auditor,
			boolean aplicacio,
			boolean afegir,
			boolean actiu) throws EntitatNotFoundException, UsuariExternNotFoundException;

	/**
	 * Actualitza les dades d'un usuari per a un administrador, incloent la
	 * configuració de client (usuari d'aplicació) de la gestió del justificant.
	 *
	 * @param justificantGestionatPerAplicacio
	 *            Si és true, el justificant de les consultes de recobriment
	 *            que faci aquest usuari no es desa a l'arxiu: es genera i firma
	 *            sota demanda i és l'aplicació client qui el desa. Si és false,
	 *            PINBAL genera automàticament el justificant i el desa a
	 *            l'arxiu. Si és null no es modifica la configuració actual.
	 * @see #actualitzarDadesAdmin(Long, String, String, String, boolean, boolean, boolean, boolean, boolean, boolean)
	 */
	@PreAuthorize("hasRole('PBL_ADMIN')")
	public void actualitzarDadesAdmin(
			Long id,
			String codi,
			String nif,
			String departament,
			boolean representant,
			boolean delegat,
			boolean auditor,
			boolean aplicacio,
			boolean afegir,
			boolean actiu,
			Boolean justificantGestionatPerAplicacio) throws EntitatNotFoundException, UsuariExternNotFoundException;

	/**
	 * Actualitza les dades d'un usuari per a un representant.
	 * 
	 * @param id
	 *            Atribut id de l'entitat.
	 * @param codi
	 *            Codi de l'usuari.
	 * @param nif
	 *            NIF de l'usuari.
	 * @param departament
	 *            Departament de l'usuari.
	 * @param representant
	 *            Indica si l'usuari és representant de l'entitat.
	 * @param delegat
	 *            Indica si l'usuari és delegat de l'entitat.
	 * @param aplicacio
	 *            Indica si l'usuari és una aplicació amb accés a l'entitat.
	 * @param afegir
	 *            Si es false els rols s'han de configurar talment. Si és
	 *            true s'han d'afegir.
	 * @param actiu
	 *            Indica si l'usuari està actiu.
	 * @throws EntitatNotFoundException
	 *            Si no hi ha cap entitat amb l'id especificat.
	 * @throws EntitatUsuariProtegitException
	 *            Si s'intenta modificar un usuari principal.
	 * @throws UsuariExternNotFoundException
	 *            Si l'usuari no existeix al sistema extern.
	 */
	@PreAuthorize("hasRole('PBL_REPRES')")
	public void actualitzarDadesRepresentant(
			Long id,
			String codi,
			String nif,
			String departament,
			boolean representant,
			boolean delegat,
			boolean aplicacio,
			boolean afegir,
			boolean actiu) throws EntitatNotFoundException, EntitatUsuariProtegitException, UsuariExternNotFoundException;

	/**
	 * Actualitza les dades d'un usuari per a un representant, incloent la
	 * configuració de client (usuari d'aplicació) de la gestió del justificant.
	 *
	 * @param justificantGestionatPerAplicacio
	 *            Si és true, el justificant de les consultes de recobriment
	 *            que faci aquest usuari no es desa a l'arxiu: es genera i firma
	 *            sota demanda i és l'aplicació client qui el desa. Si és false,
	 *            PINBAL genera automàticament el justificant i el desa a
	 *            l'arxiu. Si és null no es modifica la configuració actual.
	 * @see #actualitzarDadesRepresentant(Long, String, String, String, boolean, boolean, boolean, boolean, boolean)
	 */
	@PreAuthorize("hasRole('PBL_REPRES')")
	public void actualitzarDadesRepresentant(
			Long id,
			String codi,
			String nif,
			String departament,
			boolean representant,
			boolean delegat,
			boolean aplicacio,
			boolean afegir,
			boolean actiu,
			Boolean justificantGestionatPerAplicacio) throws EntitatNotFoundException, EntitatUsuariProtegitException, UsuariExternNotFoundException;

	/**
	 * Actualitza les dades d'un usuari per a un auditor.
	 * 
	 * @param id
	 *            Atribut id de l'entitat.
	 * @param codi
	 *            Codi de l'usuari.
	 * @param nif
	 *            NIF de l'usuari.
	 * @param auditor
	 *            Indica si l'usuari a crear és auditor de l'entitat.
	 * @param afegir
	 *            Si es false els rols s'han de configurar talment. Si és
	 *            true s'han d'afegir.
	 * @throws EntitatNotFoundException
	 *            Si no hi ha cap entitat amb l'id especificat.
	 * @throws EntitatUsuariProtegitException
	 *            Si s'intenta modificar un usuari principal.
	 * @throws UsuariExternNotFoundException
	 *            Si l'usuari no existeix al sistema extern.
	 */
	@PreAuthorize("hasRole('PBL_AUDIT')")
	public void actualitzarDadesAuditor(
			Long id,
			String codi,
			String nif,
			boolean auditor,
			boolean afegir) throws EntitatNotFoundException, EntitatUsuariProtegitException, UsuariExternNotFoundException;

	/**
	 * Configura un usuari com a principal de l'entitat.
	 * 
	 * @param id
	 *            Atribut id de l'entitat.
	 * @param usuariCodi
	 *            Codi de l'usuari.
	 * @return true si l'usuari ha quedat protegit o false en cas contrari.
	 * @throws EntitatNotFoundException
	 *            Si no hi ha cap entitat amb l'id especificat.
	 * @throws EntitatUsuariNotFoundException
	 *            Si l'entitat no té aquest usuari afegit.
	 */
	@PreAuthorize("hasRole('PBL_ADMIN')")
	public boolean establirPrincipal(
			Long id,
			String usuariCodi) throws EntitatNotFoundException, EntitatUsuariNotFoundException;

	/**
	 * Activar o desactivar un usuari.
	 *
	 * @param entitatId Atribut id de l'entitat.
	 * @param usuariCodi Codi de l'usuari.
	 *
	 * @return true si s'usuari queda en estat actiu o false en cas contrari.
	 */
	@PreAuthorize("hasRole('PBL_ADMIN') or hasRole('PBL_REPRES')")
	boolean canviActiu(Long entitatId, String usuariCodi) throws EntitatNotFoundException, EntitatUsuariNotFoundException;

	/**
	 * Torna a consultar les dades de l'usuari al sistema extern definit al
	 * plugin de dades d'usuari (pel seu codi) i actualitza les dades locals
	 * (nom, nif) de l'usuari.
	 *
	 * @param entitatId Atribut id de l'entitat.
	 * @param usuariCodi Codi de l'usuari.
	 *
	 * @throws EntitatNotFoundException
	 *            Si no hi ha cap entitat amb l'id especificat.
	 * @throws EntitatUsuariNotFoundException
	 *            Si l'entitat no té aquest usuari afegit.
	 * @throws UsuariExternNotFoundException
	 *            Si l'usuari no existeix al sistema extern.
	 */
	@PreAuthorize("hasRole('PBL_ADMIN') or hasRole('PBL_REPRES')")
	void actualitzarInformacio(Long entitatId, String usuariCodi) throws EntitatNotFoundException, EntitatUsuariNotFoundException, UsuariExternNotFoundException;

	/**
	 * Retorna les dades necessàries per a generar l'informe d'usuaris.
	 * 
	 * @return Les dades per a generar l'informe.
	 */
	@PreAuthorize("isAuthenticated()")
	public List<InformeUsuariDto> informeUsuarisAgrupatsEntitatDepartament();

	/**
	 * Obté l'usuari actual.
	 * 
	 * @return L'usuari actual.
	 */
	@PreAuthorize("isAuthenticated()")
	public UsuariDto getUsuariActual();
	@PreAuthorize("isAuthenticated()")
	public String getIdiomaUsuariActual();
	@PreAuthorize("isAuthenticated()")
	public Integer getNumElementsPaginaDefecte();

	/**
	 * Modifica la configuració de l'usuari actual
	 * 
	 * @return L'usuari actual.
	 */
	@PreAuthorize("isAuthenticated()")
	public UsuariDto updateUsuariActual(UsuariDto dto, boolean updateEntitat);

	@PreAuthorize("isAuthenticated()")
    public List<UsuariDto> findLikeCodiONom(String text);

	@PreAuthorize("isAuthenticated()")
	public List<UsuariDto> findLikeCodiONomONif(String text);

	@PreAuthorize("isAuthenticated()")
	public EntitatUsuariDto getEntitatUsuari(Long entitatId, String usuariCodi);

	/**
	 * Consulta una relació entitat-usuari pel seu identificador.
	 *
	 * @param id
	 *            Identificador de la relació entitat-usuari.
	 * @return La relació trobada (amb l'entitatId emplenat), o null si no existeix.
	 */
	@PreAuthorize("hasRole('PBL_ADMIN')")
	public EntitatUsuariDto findEntitatUsuariById(Long id);

	@PreAuthorize("isAuthenticated()")
    public UsuariDto getUsuariExtern(String codi) throws Exception;

	@PreAuthorize("isAuthenticated()")
	List<UsuariDto> getUsuarisExterns(String text) throws Exception;

	@PreAuthorize("isAuthenticated()")
	UsuariDto getUsuariEntitat(Long entitatId, String codi);

	@PreAuthorize("isAuthenticated()")
	List<UsuariDto> getUsuarisEntitat(Long entitatId, String text);

	/**
	 * Compta les consultes de l'històric creades per un usuari.
	 *
	 * @param usuariCodi Codi de l'usuari.
	 * @return el nombre de consultes de l'històric de l'usuari.
	 */
	@PreAuthorize("hasRole('PBL_ADMIN')")
	long countConsultesHistoric(String usuariCodi);

	/**
	 * Canvia el codi d'un usuari, traspassant totes les seves referències al codi nou. Si ja existeix
	 * un usuari amb el codi nou, s'hi fusiona l'usuari antic (entitats, rols, permisos i estadístiques).
	 *
	 * @param codiAntic Codi actual de l'usuari.
	 * @param codiNou Codi nou de l'usuari.
	 * @param actualitzarHistoric Indica si s'han d'actualitzar també les consultes de l'històric.
	 * @param actualitzarEstadistiques Indica si s'han d'actualitzar també les taules de dades estadístiques
	 *            (dimensions d'explotació). Si no s'actualitzen, les estadístiques ja generades continuen
	 *            associades al codi antic.
	 * @return el nombre de registres modificats.
	 */
	@PreAuthorize("hasRole('PBL_ADMIN')")
	Long updateUsuariCodi(String codiAntic, String codiNou, boolean actualitzarHistoric, boolean actualitzarEstadistiques);

	@PreAuthorize("hasRole('PBL_ADMIN')")
	void updateUsuariCodi(String codiAntic, String codiNou, String nom, String nif, String email, String idioma, boolean actualitzarHistoric, boolean actualitzarEstadistiques);
}
