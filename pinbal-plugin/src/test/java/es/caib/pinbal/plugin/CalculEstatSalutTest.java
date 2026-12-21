package es.caib.pinbal.plugin;

import es.caib.comanda.model.server.monitoring.EstatSalutEnum;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CalculEstatSalutTest {

    private static LastRequestsFifo darreres(int ok, int errors) {
        LastRequestsFifo finestra = CalculEstatSalut.novaFinestraDarreresPeticions();
        for (int i = 0; i < ok; i++) finestra.add(true);
        for (int i = 0; i < errors; i++) finestra.add(false);
        return finestra;
    }

    @Test
    void senseCapPeticio_UNKNOWN() {
        assertThat(CalculEstatSalut.calculaEstat("X", 0, 0, darreres(0, 0))).isEqualTo(EstatSalutEnum.UNKNOWN);
    }

    @Test
    void periodeBuitAmbDarreresPeticions_usaLesDarreres() {
        assertThat(CalculEstatSalut.calculaEstat("X", 0, 0, darreres(1, 1))).isEqualTo(EstatSalutEnum.DEGRADED);
    }

    @Test
    void periodeAmbMenysDelMinim_usaLesDarreres() {
        // El període (1 correcta) no és significatiu: les darreres 20 tenen 19 errors (95%)
        assertThat(CalculEstatSalut.calculaEstat("X", 1, 0, darreres(1, 19))).isEqualTo(EstatSalutEnum.ERROR);
    }

    @Test
    void periodeAmbElMinim_usaNomesElPeriode() {
        assertThat(CalculEstatSalut.calculaEstat("X", CalculEstatSalut.MIN_PETICIONS, 0, darreres(0, 20)))
                .isEqualTo(EstatSalutEnum.UP);
    }

    @Test
    void elPercentatgeEsCalculaSobreElTotalDePeticions() {
        // 1 correcta i 1 errònia és un 50% (no un 100%)
        assertThat(CalculEstatSalut.calculaEstat("X", 1, 1, darreres(1, 1))).isEqualTo(EstatSalutEnum.DEGRADED);
    }

    @Test
    void llindarsDeComanda() {
        LastRequestsFifo buida = darreres(0, 0);
        assertThat(CalculEstatSalut.calculaEstat("X", 90, 10, buida)).isEqualTo(EstatSalutEnum.UP);       // 10%
        assertThat(CalculEstatSalut.calculaEstat("X", 89, 11, buida)).isEqualTo(EstatSalutEnum.WARN);     // 11%
        assertThat(CalculEstatSalut.calculaEstat("X", 80, 20, buida)).isEqualTo(EstatSalutEnum.WARN);     // 20%
        assertThat(CalculEstatSalut.calculaEstat("X", 79, 21, buida)).isEqualTo(EstatSalutEnum.DEGRADED); // 21%
        assertThat(CalculEstatSalut.calculaEstat("X", 50, 50, buida)).isEqualTo(EstatSalutEnum.DEGRADED); // 50%
        assertThat(CalculEstatSalut.calculaEstat("X", 49, 51, buida)).isEqualTo(EstatSalutEnum.ERROR);    // 51%
        assertThat(CalculEstatSalut.calculaEstat("X", 1, 99, buida)).isEqualTo(EstatSalutEnum.ERROR);     // 99%
        assertThat(CalculEstatSalut.calculaEstat("X", 0, 100, buida)).isEqualTo(EstatSalutEnum.DOWN);     // 100%
    }
}
