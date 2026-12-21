package es.caib.pinbal.logic.intf.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class IntegracioDiagnosticDto {

	private boolean correcte;
	private String errMsg;
	private String prova;
	private String excepcioStacktrace;
	/** Resultat de cada prova, si el diagnòstic en fa més d'una (per exemple, un per servidor SCSP). */
	private List<IntegracioDiagnosticDetallDto> detalls;

}
