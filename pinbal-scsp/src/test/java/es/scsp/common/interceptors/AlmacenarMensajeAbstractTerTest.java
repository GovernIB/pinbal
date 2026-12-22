package es.scsp.common.interceptors;

import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/**
 * TER d'una resposta del cedent que encara no té les transmissions (la petició encara no està resolta).
 */
public class AlmacenarMensajeAbstractTerTest {

    private static final long ARA = 1_800_000_000_000L;
    private static final long HORA = 3600000L;

    @Test
    public void ambTerInformat_araMesElTer() {
        assertEquals(ARA + 48 * HORA, AlmacenarMensajeAbstract.calcularTerRespostaPendent("0002", 48, true, ARA).getTime());
    }

    @Test
    public void enProcesSenseTer_esperaLes24HoresPerDefecte() {
        // Abans quedava a null i el PollingTask no la tornava a consultar mai
        Date ter = AlmacenarMensajeAbstract.calcularTerRespostaPendent("0002", 0, false, ARA);
        assertEquals(ARA + AlmacenarMensajeAbstract.TER_PER_DEFECTE_HORES * HORA, ter.getTime());
    }

    @Test
    public void enProcesAmbTerZero_esTornaAConsultarAlCicleSeguent() {
        assertEquals(ARA, AlmacenarMensajeAbstract.calcularTerRespostaPendent("0002", 0, true, ARA).getTime());
    }

    @Test
    public void altresEstatsSenseTer_noEsTornenAConsultar() {
        assertNull(AlmacenarMensajeAbstract.calcularTerRespostaPendent("0003", 0, false, ARA));
        assertNull(AlmacenarMensajeAbstract.calcularTerRespostaPendent("0233", 0, true, ARA));
    }

    @Test
    public void terDeMesDe596Hores_noDesborda() {
        // Amb aritmètica int, 600 * 3600000 desbordava i el TER quedava en el passat
        assertEquals(ARA + 600 * HORA, AlmacenarMensajeAbstract.calcularTerRespostaPendent("0002", 600, true, ARA).getTime());
    }
}
