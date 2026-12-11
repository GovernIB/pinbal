package es.caib.pinbal.back.controller;

import es.caib.pinbal.logic.intf.dto.UsuariDto;
import es.caib.pinbal.logic.intf.service.HistoricConsultaService;
import es.caib.pinbal.logic.intf.service.UsuariService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class AjaxUsuariControllerTest {

    private AjaxUsuariController controller;
    private UsuariService usuariService;
    private HistoricConsultaService historicConsultaService;
    private HttpServletRequest request;

    @BeforeEach
    public void configurar() {
        controller = new AjaxUsuariController();
        usuariService = mock(UsuariService.class);
        historicConsultaService = mock(HistoricConsultaService.class);
        ControllerTestSupport.setField(controller, "usuariService", usuariService);
        ControllerTestSupport.setField(controller, "historicConsultaService", historicConsultaService);
        controller.setMessageSource(ControllerTestSupport.mockMessageSourceEcoDeLaClau());
        request = ControllerTestSupport.mockRequest();
    }

    private void cerca(String text) {
        when(request.getRequestURI()).thenReturn("/pinbalback/usuariajax/usuariFiltre/" + text);
    }

    private static UsuariDto usuari(String codi, String nom) {
        UsuariDto usuari = new UsuariDto();
        usuari.setCodi(codi);
        usuari.setNom(nom);
        return usuari;
    }

    @Test
    public void filtre_codiNomesALHistoric_afegeixOpcioAmbElCodi() {
        cerca("u_esborrat");
        when(usuariService.findLikeCodiONomONif("u_esborrat")).thenReturn(List.of());
        when(historicConsultaService.existeixUsuariCodiHistoric("u_esborrat")).thenReturn(true);

        List<UsuariDto> resultat = controller.getUsuarisFiltre(request, "u_esborrat");

        assertEquals(1, resultat.size());
        assertEquals("u_esborrat", resultat.get(0).getCodi());
        assertTrue(resultat.get(0).getNom().startsWith("u_esborrat"));
    }

    @Test
    public void filtre_codiExistent_noAfegeixOpcioNiConsultaLHistoric() {
        cerca("u1");
        when(usuariService.findLikeCodiONomONif("u1")).thenReturn(List.of(usuari("u1", "Usuari 1")));

        List<UsuariDto> resultat = controller.getUsuarisFiltre(request, "u1");

        assertEquals(1, resultat.size());
        assertEquals("Usuari 1", resultat.get(0).getNom());
        verify(historicConsultaService, never()).existeixUsuariCodiHistoric(any());
    }

    @Test
    public void filtre_codiSenseHistoric_noAfegeixOpcio() {
        cerca("desconegut");
        when(usuariService.findLikeCodiONomONif("desconegut")).thenReturn(List.of());
        when(historicConsultaService.existeixUsuariCodiHistoric("desconegut")).thenReturn(false);

        assertTrue(controller.getUsuarisFiltre(request, "desconegut").isEmpty());
    }

    @Test
    public void filtre_textAmbEspais_noConsultaLHistoric() {
        cerca("Joan%20Garcia");
        when(usuariService.findLikeCodiONomONif("Joan Garcia")).thenReturn(List.of());

        assertTrue(controller.getUsuarisFiltre(request, "Joan Garcia").isEmpty());
        verify(historicConsultaService, never()).existeixUsuariCodiHistoric(any());
    }

    @Test
    public void filtre_sensePermisosHistoric_noAfegeixOpcio() {
        cerca("u_esborrat");
        when(usuariService.findLikeCodiONomONif("u_esborrat")).thenReturn(List.of());
        when(historicConsultaService.existeixUsuariCodiHistoric("u_esborrat")).thenThrow(new AccessDeniedException("no"));

        assertTrue(controller.getUsuarisFiltre(request, "u_esborrat").isEmpty());
    }

    @Test
    public void filtreItem_usuariExistent_retornaUsuari() {
        UsuariDto usuari = usuari("u1", "Usuari 1");
        when(usuariService.getDades("u1")).thenReturn(usuari);

        assertSame(usuari, controller.getUsuariFiltre(request, "u1"));
    }

    @Test
    public void filtreItem_usuariNomesALHistoric_retornaElCodi() {
        when(usuariService.getDades("u_esborrat")).thenReturn(null);
        when(historicConsultaService.existeixUsuariCodiHistoric("u_esborrat")).thenReturn(true);

        UsuariDto resultat = controller.getUsuariFiltre(request, "u_esborrat");

        assertEquals("u_esborrat", resultat.getCodi());
    }
}
