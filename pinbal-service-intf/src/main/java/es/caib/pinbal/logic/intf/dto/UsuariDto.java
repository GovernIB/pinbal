package es.caib.pinbal.logic.intf.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * Objecte DTO amb informació d'un servei SCSP.
 *
 * @author Limit Tecnologies <limit@limit.es>
 */
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter @Setter
@ToString
public class UsuariDto extends AbstractIdentificable<Long> implements Serializable, Comparable<UsuariDto> {

	private String codi;
	private String nif;
	private String nom;
	private boolean inicialitzat;
	private boolean noInicialitzatNif;
	private boolean noInicialitzatCodi;
	private String[] rols;
	private String email;
	private String emailAlternatiu;
	private String idioma;
	// Valors per defecte
	private Long procedimentId;
	private String serveiCodi;
	private Long entitatId;
	private String departament;
	private String finalitat;
	private boolean hasMultiplesEntitats;
	private NumElementsPaginaEnum numElementsPagina;
	/** Si el justificant de les consultes de recobriment el gestiona l'aplicació client (no es desa a l'arxiu). */
	private boolean justificantGestionatPerAplicacio;

	public UsuariDto(
			String codi,
			String nif,
			String nom,
			boolean inicialitzat,
			boolean noInicialitzatNif,
			boolean noInicialitzatCodi) {
		this.codi = codi;
		this.nif = nif;
		this.nom = nom;
		this.inicialitzat = inicialitzat;
		this.noInicialitzatNif = noInicialitzatNif;
		this.noInicialitzatCodi = noInicialitzatCodi;
	}

	public String getDescripcio() {
		if (inicialitzat) {
			if (nif == null || nif.isEmpty())
				return nom + " (" + codi + ")";
			else
				return nom + " (NIF: " + nif + ")";
		} else {
			if (noInicialitzatNif) {
				return "NIF: " + nif;
			} else if (noInicialitzatCodi) {
				return codi;
			} else {
				// En teoria no pot passar
				return "¿" + codi + "?";
			}
		}
	}

	public String getNomCodi() {
		// Si no es coneix el nom (p.e. l'usuari ja no existeix), es mostra només el codi
		if (nom == null || nom.trim().isEmpty() || nom.equals(codi)) {
			return codi;
		}
		return nom + " (" + codi + ")";
	}

	public String getUsuariCodiNomNif() {
		return codi + " - " + nom + (nif == null || nif.isEmpty() ? "" : " (" + nif + ")");
	}


	private static final long serialVersionUID = -5757581909233321212L;

	@Override
	public int compareTo(UsuariDto o) {
		return this.getCodi().compareTo(o.getCodi());
	}

}
