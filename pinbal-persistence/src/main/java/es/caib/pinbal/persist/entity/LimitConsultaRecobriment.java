package es.caib.pinbal.persist.entity;

import es.caib.pinbal.logic.intf.dto.LimitConsultaRecobrimentDto;
import org.springframework.data.jpa.domain.AbstractPersistable;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EntityListeners;
import javax.persistence.Table;

@Entity
@Table(	name = "PBL_LIMIT_CONSULTA_RECOBRIMENT")
@EntityListeners(AuditingEntityListener.class)
public class LimitConsultaRecobriment extends AbstractPersistable<Long> {
	@Column(name = "usuari_codi", unique = true)
	private String usuariCodi;

	@Column(name = "descripcio")
	private String descripcio;

	@Column(name = "lim_min_lab")
	private Integer limitMinutLaboral;

	@Column(name = "lim_min_nolab")
	private Integer limitMinutNoLaboral;

	@Column(name = "lim_dia_lab")
	private Integer limitDiaLaboral;

	@Column(name = "lim_dia_nolab")
	private Integer limitDiaNoLaboral;

	public static Builder getBuilder(String usuariCodi,
	                                 String descripcio,
	                                 Integer limitMinutLaboral,
	                                 Integer limitMinutNoLaboral,
	                                 Integer limitDiaLaboral,
	                                 Integer limitDiaNoLaboral) {
		return new Builder(usuariCodi,
			descripcio,
			limitMinutLaboral,
			limitMinutNoLaboral,
			limitDiaLaboral,
			limitDiaNoLaboral);
	}
	public static class Builder {
		LimitConsultaRecobriment built;
		Builder(String usuariCodi,
		        String descripcio,
		        Integer limitMinutLaboral,
		        Integer limitMinutNoLaboral,
		        Integer limitDiaLaboral,
		        Integer limitDiaNoLaboral) {
			built = new LimitConsultaRecobriment();
			built.usuariCodi = usuariCodi;
			built.descripcio = descripcio;
			built.limitMinutLaboral = limitMinutLaboral;
			built.limitMinutNoLaboral = limitMinutNoLaboral;
			built.limitDiaLaboral = limitDiaLaboral;
			built.limitDiaNoLaboral = limitDiaNoLaboral;
		}
		public LimitConsultaRecobriment build() {
			return built;
		}
	}

	public void update(LimitConsultaRecobrimentDto limitConsultaRecobrimentDto) {
		this.update(
			limitConsultaRecobrimentDto.getUsuariCodi(),
			limitConsultaRecobrimentDto.getDescripcio(),
			limitConsultaRecobrimentDto.getLimitMinutLaboral(),
			limitConsultaRecobrimentDto.getLimitMinutNoLaboral(),
			limitConsultaRecobrimentDto.getLimitDiaLaboral(),
			limitConsultaRecobrimentDto.getLimitDiaNoLaboral()
		);
	}
	public void update(String usuariCodi,
	                   String descripcio,
	                   Integer limitMinutLaboral,
	                   Integer limitMinutNoLaboral,
	                   Integer limitDiaLaboral,
	                   Integer limitDiaNoLaboral) {
		this.usuariCodi = usuariCodi;
		this.descripcio = descripcio;
		this.limitMinutLaboral = limitMinutLaboral;
		this.limitMinutNoLaboral = limitMinutNoLaboral;
		this.limitDiaLaboral = limitDiaLaboral;
		this.limitDiaNoLaboral = limitDiaNoLaboral;
	}

	public String getUsuariCodi() {
		return usuariCodi;
	}

	public String getDescripcio() {
		return descripcio;
	}

	public Integer getLimitMinutLaboral() {
		return limitMinutLaboral;
	}

	public Integer getLimitMinutNoLaboral() {
		return limitMinutNoLaboral;
	}

	public Integer getLimitDiaLaboral() {
		return limitDiaLaboral;
	}

	public Integer getLimitDiaNoLaboral() {
		return limitDiaNoLaboral;
	}
}
