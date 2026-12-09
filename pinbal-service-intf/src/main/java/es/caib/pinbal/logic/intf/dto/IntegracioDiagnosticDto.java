package es.caib.pinbal.logic.intf.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class IntegracioDiagnosticDto {

	private boolean correcte;
	private String errMsg;
	private String prova;
	private String excepcioStacktrace;

}
