package es.caib.pinbal.logic.intf.service.exception;

/**
 * Excepció que es llança quan una petició al servei de recobriment supera el
 * límit de consultes per minut o per dia de l'usuari.
 *
 * @author Limit Tecnologies <limit@limit.es>
 */
@SuppressWarnings("serial")
public class RecobrimentLimitSuperatException extends RecobrimentScspException {

	/** Codi d'error SCSP propi de PINBAL per a les peticions que superen el límit. */
	public static final String ERROR_CODE = "0429";

	public RecobrimentLimitSuperatException(String message) {
		super(message);
	}

	public RecobrimentLimitSuperatException(String message, Throwable cause) {
		super(message, cause);
	}

}
