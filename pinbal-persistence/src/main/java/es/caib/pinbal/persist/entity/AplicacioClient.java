package es.caib.pinbal.persist.entity;

import es.caib.pinbal.logic.intf.dto.AplicacioClientApiEnumDto;
import org.springframework.data.jpa.domain.AbstractPersistable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.UniqueConstraint;
import java.util.Date;

/**
 * Registre de les aplicacions client que es connecten al recobriment (#368).
 *
 * Hi ha una fila per usuari d'aplicació, API (SOAP, REST v1, REST v2) i client
 * (capçalera User-Agent), amb la primera i la darrera connexió i els comptadors
 * de peticions i errors.
 *
 * @author Límit Tecnologies
 */
@Entity
@Table(
		name = "PBL_APLICACIO_CLIENT",
		uniqueConstraints = @UniqueConstraint(
				name = "PBL_APLICACIO_CLIENT_UK",
				columnNames = { "USUARI_CODI", "API", "CLIENT" }))
public class AplicacioClient extends AbstractPersistable<Long> {

	public static final int USUARI_CODI_MAX = 64;
	public static final int CLIENT_MAX = 255;
	public static final int IP_MAX = 64;

	@Column(name = "USUARI_CODI", length = USUARI_CODI_MAX, nullable = false)
	private String usuariCodi;

	@Enumerated(EnumType.STRING)
	@Column(name = "API", length = 16, nullable = false)
	private AplicacioClientApiEnumDto api;

	@Column(name = "CLIENT", length = CLIENT_MAX, nullable = false)
	private String client;

	@Column(name = "DARRERA_IP", length = IP_MAX)
	private String darreraIp;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DATA_PRIMERA", nullable = false)
	private Date dataPrimera;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DATA_DARRERA", nullable = false)
	private Date dataDarrera;

	@Temporal(TemporalType.TIMESTAMP)
	@Column(name = "DATA_DARRER_ERROR")
	private Date dataDarrerError;

	@Column(name = "NUM_PETICIONS", nullable = false)
	private Long numPeticions;

	@Column(name = "NUM_ERRORS", nullable = false)
	private Long numErrors;

	public static AplicacioClient nova(
			String usuariCodi,
			AplicacioClientApiEnumDto api,
			String client,
			String ip,
			boolean error,
			Date data) {
		AplicacioClient built = new AplicacioClient();
		built.usuariCodi = usuariCodi;
		built.api = api;
		built.client = client;
		built.darreraIp = ip;
		built.dataPrimera = data;
		built.dataDarrera = data;
		built.dataDarrerError = error ? data : null;
		built.numPeticions = 1L;
		built.numErrors = error ? 1L : 0L;
		return built;
	}

	public String getUsuariCodi() {
		return usuariCodi;
	}
	public AplicacioClientApiEnumDto getApi() {
		return api;
	}
	public String getClient() {
		return client;
	}
	public String getDarreraIp() {
		return darreraIp;
	}
	public Date getDataPrimera() {
		return dataPrimera;
	}
	public Date getDataDarrera() {
		return dataDarrera;
	}
	public Date getDataDarrerError() {
		return dataDarrerError;
	}
	public Long getNumPeticions() {
		return numPeticions;
	}
	public Long getNumErrors() {
		return numErrors;
	}

}
