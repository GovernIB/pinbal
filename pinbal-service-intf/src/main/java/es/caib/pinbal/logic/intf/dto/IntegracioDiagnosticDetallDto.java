package es.caib.pinbal.logic.intf.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Resultat d'una de les proves d'un diagnòstic d'integració (per exemple, la connexió amb un servidor SCSP).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class IntegracioDiagnosticDetallDto {

	private String element;
	private boolean correcte;
	private String detall;

}
