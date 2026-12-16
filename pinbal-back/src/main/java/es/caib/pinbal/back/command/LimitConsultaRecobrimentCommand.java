package es.caib.pinbal.back.command;

import es.caib.pinbal.back.helper.CommandMappingHelper;
import es.caib.pinbal.back.validation.LimitUsuariCodiNoRepetit;
import es.caib.pinbal.logic.intf.dto.LimitConsultaRecobrimentDto;
import lombok.*;

import javax.validation.constraints.NotEmpty;

@Getter
@Setter
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@LimitUsuariCodiNoRepetit(campId = "id", campCodi = "usuariCodi")
public class LimitConsultaRecobrimentCommand {

	protected Long id;
	@NotEmpty
	private String usuariCodi;
	@NotEmpty
	private String descripcio;
	private Integer limitMinutLaboral;
	private Integer limitMinutNoLaboral;
	private Integer limitDiaLaboral;
	private Integer limitDiaNoLaboral;

	public static LimitConsultaRecobrimentCommand asCommand(LimitConsultaRecobrimentDto dto) {
		LimitConsultaRecobrimentCommand command = CommandMappingHelper.getMapperFacade().map(dto, LimitConsultaRecobrimentCommand.class);
		return command;
	}

	public LimitConsultaRecobrimentDto asDto() {
		LimitConsultaRecobrimentDto dto = CommandMappingHelper.getMapperFacade().map(this, LimitConsultaRecobrimentDto.class);
		return dto;
	}
}
