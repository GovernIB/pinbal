package es.caib.pinbal.persist.audit;

import es.caib.pinbal.persist.entity.Usuari;
import org.hibernate.annotations.NotFound;
import org.hibernate.annotations.NotFoundAction;
import org.springframework.data.domain.Auditable;
import org.springframework.data.jpa.domain.AbstractPersistable;
import org.springframework.lang.Nullable;

import javax.persistence.ManyToOne;
import javax.persistence.MappedSuperclass;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.Optional;

/**
 * Classe base auditable per a les consultes (actuals i històric).
 *
 * <p>És equivalent a {@link PinbalAuditable} (mateixos camps i columnes), però
 * tolera que l'usuari de creació o de modificació ja no existeixi: la taula de
 * l'històric no té clau forana cap a l'usuari, i en canviar el codi d'un usuari
 * es pot optar per no actualitzar l'històric i esborrar l'usuari antic. En aquest
 * cas {@link #getCreatedBy()} retorna buit en lloc de llançar una excepció en
 * carregar la consulta. El codi original es manté a la columna
 * {@code createdby_codi} i a la taula de llistat de l'històric.</p>
 *
 * @author Limit Tecnologies <limit@limit.es>
 */
@MappedSuperclass
public abstract class PinbalConsultaAuditable<PK extends Serializable> extends AbstractPersistable<PK>
		implements Auditable<Usuari, PK, LocalDateTime> {

	private static final long serialVersionUID = 2794632093217514087L;

	@ManyToOne
	@NotFound(action = NotFoundAction.IGNORE)
	private @Nullable Usuari createdBy;

	@Temporal(TemporalType.TIMESTAMP)
	private @Nullable Date createdDate;

	@ManyToOne
	@NotFound(action = NotFoundAction.IGNORE)
	private @Nullable Usuari lastModifiedBy;

	@Temporal(TemporalType.TIMESTAMP)
	private @Nullable Date lastModifiedDate;

	@Override
	public Optional<Usuari> getCreatedBy() {
		return Optional.ofNullable(createdBy);
	}

	@Override
	public void setCreatedBy(Usuari createdBy) {
		this.createdBy = createdBy;
	}

	@Override
	public Optional<LocalDateTime> getCreatedDate() {
		return null == createdDate ? Optional.empty()
				: Optional.of(LocalDateTime.ofInstant(createdDate.toInstant(), ZoneId.systemDefault()));
	}

	@Override
	public void setCreatedDate(LocalDateTime createdDate) {
		this.createdDate = Date.from(createdDate.atZone(ZoneId.systemDefault()).toInstant());
	}

	@Override
	public Optional<Usuari> getLastModifiedBy() {
		return Optional.ofNullable(lastModifiedBy);
	}

	@Override
	public void setLastModifiedBy(Usuari lastModifiedBy) {
		this.lastModifiedBy = lastModifiedBy;
	}

	@Override
	public Optional<LocalDateTime> getLastModifiedDate() {
		return null == lastModifiedDate ? Optional.empty()
				: Optional.of(LocalDateTime.ofInstant(lastModifiedDate.toInstant(), ZoneId.systemDefault()));
	}

	@Override
	public void setLastModifiedDate(LocalDateTime lastModifiedDate) {
		this.lastModifiedDate = Date.from(lastModifiedDate.atZone(ZoneId.systemDefault()).toInstant());
	}

	/**
	 * Indica si la consulta l'ha creada l'usuari amb el codi indicat. Si
	 * l'usuari de creació ja no existeix, retorna false.
	 *
	 * @param usuariCodi codi de l'usuari.
	 * @return true si l'usuari de creació existeix i té aquest codi.
	 */
	public boolean isCreadaPer(String usuariCodi) {
		return usuariCodi != null && createdBy != null && usuariCodi.equals(createdBy.getCodi());
	}

}
