package es.caib.pinbal.logic.intf.dto;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.Date;

/**
 * Registre de connexions d'una aplicació client al recobriment: una entrada per
 * usuari d'aplicació, API i client (User-Agent).
 *
 * @author Límit Tecnologies
 */
@Getter
@Setter
public class AplicacioClientDto extends AbstractIdentificable<Long> implements Serializable {

	private String usuariCodi;
	private AplicacioClientApiEnumDto api;
	private String client;
	private String darreraIp;
	private Date dataPrimera;
	private Date dataDarrera;
	private Date dataDarrerError;
	private Long numPeticions;
	private Long numErrors;

}
