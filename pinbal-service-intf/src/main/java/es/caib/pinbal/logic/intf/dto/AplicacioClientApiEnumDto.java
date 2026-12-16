package es.caib.pinbal.logic.intf.dto;

/**
 * API de recobriment per la qual es connecta una aplicació client.
 *
 * @author Límit Tecnologies
 */
public enum AplicacioClientApiEnumDto {
	/** Servei web SOAP de recobriment (obsolet). */
	SOAP,
	/** API REST de recobriment v1 (/recobriment/...). */
	REST_V1,
	/** API REST de recobriment v2 (/recobriment/v2/...). */
	REST_V2
}
