package es.caib.pinbal.back.command;

import es.caib.pinbal.logic.intf.dto.AplicacioClientApiEnumDto;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * Command per a filtrar les aplicacions client del recobriment (#368).
 *
 * @author Límit Tecnologies
 */
@Data
@NoArgsConstructor
public class AplicacioClientFiltreCommand implements Serializable {

	/** Text a cercar dins el codi d'usuari o el client (User-Agent). */
	private String text;
	private AplicacioClientApiEnumDto api;

}
