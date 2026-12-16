package es.caib.pinbal.logic.intf.dto;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class LimitConsultaRecobrimentDto extends AbstractIdentificable<Long> implements Serializable {
//	protected Long id;
	private String usuariCodi;
	private String descripcio;
	private Integer limitMinutLaboral;
	private Integer limitMinutNoLaboral;
	private Integer limitDiaLaboral;
	private Integer limitDiaNoLaboral;
}
