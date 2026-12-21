package es.caib.pinbal.logic.service;

import es.caib.pinbal.logic.helper.IntegracioHelper;
import es.caib.pinbal.logic.helper.PluginHelper;
import es.caib.pinbal.logic.helper.ScspConnexioHelper;
import es.caib.pinbal.logic.helper.ScspConnexioHelper.ResultatConnexio;
import es.caib.pinbal.logic.intf.dto.IdiomaEnumDto;
import es.caib.pinbal.logic.intf.dto.IntegracioDiagnosticDetallDto;
import es.caib.pinbal.logic.intf.dto.IntegracioDiagnosticDto;
import es.caib.pinbal.logic.intf.service.ConsultaService;
import es.caib.pinbal.logic.intf.service.DadesExternesService;
import es.caib.pinbal.plugin.SistemaExternException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class DiagnosticServiceImplTest {

    @Mock private PluginHelper pluginHelper;
    @Mock private DadesExternesService dadesExternesService;
    @Mock private ConsultaService consultaService;
    @Mock private ScspConnexioHelper scspConnexioHelper;

    @InjectMocks
    private DiagnosticServiceImpl diagnosticService;

    @Test
    public void dadesComunes_serveiCorrecte_diagnosticCorrecte() throws Exception {
        IntegracioDiagnosticDto diagnostic = diagnosticService.diagnostic(IntegracioHelper.INTCODI_DADES_COMUNS, null);

        assertTrue(diagnostic.isCorrecte());
        verify(dadesExternesService).provarConnexio();
        verify(dadesExternesService, never()).findPaisos(any(IdiomaEnumDto.class));
    }

    @Test
    public void dadesComunes_serveiAmbError_diagnosticIncorrecte() throws Exception {
        doThrow(new SistemaExternException("sense connexió")).when(dadesExternesService).provarConnexio();

        IntegracioDiagnosticDto diagnostic = diagnosticService.diagnostic(IntegracioHelper.INTCODI_DADES_COMUNS, null);

        // Abans sortia correcte, perquè findPaisos retorna null quan falla
        assertFalse(diagnostic.isCorrecte());
        assertTrue(diagnostic.getErrMsg().contains("sense connexió"));
    }

    // #375: el diagnòstic SCSP prova la connexió amb els servidors, sense consultes pendents

    @Test
    public void scsp_totsElsServidorsResponen_diagnosticCorrecte() {
        when(scspConnexioHelper.provarConnexio()).thenReturn(Arrays.asList(
                new ResultatConnexio("https://a:443", "https://a/x", true, "HTTP 405"),
                new ResultatConnexio("https://b:443", "https://b/y", true, "HTTP 500")));

        IntegracioDiagnosticDto diagnostic = diagnosticService.diagnostic(IntegracioHelper.INTCODI_SERVEIS_SCSP, null);

        assertTrue(diagnostic.isCorrecte());
        assertTrue(diagnostic.getProva().contains("2 servidors SCSP"));
        assertEquals(2, diagnostic.getDetalls().size());
        assertTrue(diagnostic.getDetalls().stream().allMatch(IntegracioDiagnosticDetallDto::isCorrecte));
        verifyNoInteractions(consultaService);
    }

    @Test
    public void scsp_algunServidorNoRespon_diagnosticIncorrecteAmbElServidor() {
        when(scspConnexioHelper.provarConnexio()).thenReturn(Arrays.asList(
                new ResultatConnexio("https://a:443", "https://a/x", true, "HTTP 405"),
                new ResultatConnexio("https://b:443", "https://b/y", false, "ConnectException: Connection refused")));

        IntegracioDiagnosticDto diagnostic = diagnosticService.diagnostic(IntegracioHelper.INTCODI_SERVEIS_SCSP, null);

        assertFalse(diagnostic.isCorrecte());
        assertTrue(diagnostic.getErrMsg().contains("1 de 2"));
        // El detall de cada servidor va a la taula, primer els errors
        assertEquals(2, diagnostic.getDetalls().size());
        IntegracioDiagnosticDetallDto error = diagnostic.getDetalls().get(0);
        assertEquals("https://b:443", error.getElement());
        assertFalse(error.isCorrecte());
        assertEquals("ConnectException: Connection refused", error.getDetall());
        assertEquals("https://a:443", diagnostic.getDetalls().get(1).getElement());
        assertTrue(diagnostic.getDetalls().get(1).isCorrecte());
    }

    @Test
    public void scsp_senseServeisActius_diagnosticIncorrecte() {
        when(scspConnexioHelper.provarConnexio()).thenReturn(Collections.emptyList());

        IntegracioDiagnosticDto diagnostic = diagnosticService.diagnostic(IntegracioHelper.INTCODI_SERVEIS_SCSP, null);

        assertFalse(diagnostic.isCorrecte());
        assertTrue(diagnostic.getErrMsg().contains("cap servei SCSP actiu"));
    }
}
