package es.caib.pinbal.plugin;

import es.caib.comanda.model.server.monitoring.EstatSalutEnum;
import es.caib.comanda.ms.salut.helper.components.EstadistiquesComponent;
import es.caib.comanda.ms.salut.helper.components.PoliticaSalutPerDefecte;

import java.time.Instant;

/**
 * Càlcul de l'estat de salut que s'informa a COMANDA, comú per als plugins, els subsistemes i les
 * integracions de PINBAL. Aplica la política per defecte de COMANDA:
 * <ul>
 *     <li>si el període té almenys {@link #MIN_PETICIONS} peticions, l'estat surt del percentatge d'errors del període;</li>
 *     <li>si en té menys, del percentatge d'errors de les darreres {@link #MIN_PETICIONS} peticions;</li>
 *     <li>si no n'hi ha cap, és UNKNOWN.</li>
 * </ul>
 * Els llindars són els de {@link es.caib.comanda.ms.salut.helper.EstatHelper}.
 */
public final class CalculEstatSalut {

    /** Nombre mínim de peticions perquè el percentatge d'errors d'un període sigui significatiu. */
    public static final int MIN_PETICIONS = 20;

    private static final PoliticaSalutPerDefecte POLITICA = new PoliticaSalutPerDefecte(MIN_PETICIONS);

    private CalculEstatSalut() {
    }

    /** Crea la finestra de les darreres {@link #MIN_PETICIONS} peticions que fa servir el càlcul. */
    public static LastRequestsFifo novaFinestraDarreresPeticions() {
        return new LastRequestsFifo(MIN_PETICIONS);
    }

    public static EstatSalutEnum calculaEstat(String codi, long okPeriode, long errorPeriode, LastRequestsFifo darreresPeticions) {
        EstadistiquesComponent estadistiques = new EstadistiquesComponent(
                codi, null, okPeriode, errorPeriode, 0, 0, 0, 0, Instant.now());
        return POLITICA.calculaEstat(
                estadistiques,
                darreresPeticions.getOkCount(),
                darreresPeticions.getErrorCount(),
                darreresPeticions.size() > 0);
    }
}
