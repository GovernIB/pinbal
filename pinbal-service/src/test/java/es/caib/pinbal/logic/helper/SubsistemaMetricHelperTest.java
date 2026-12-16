package es.caib.pinbal.logic.helper;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class SubsistemaMetricHelperTest {

	@BeforeEach
	public void setUp() {
		// Simular autenticació
		Authentication authentication = mock(Authentication.class);
		when(authentication.getName()).thenReturn("USERNAME");

		SecurityContext securityContext = mock(SecurityContext.class);
		when(securityContext.getAuthentication()).thenReturn(authentication);

		// Establir el SecurityContext simulat a SecurityContextHolder
		SecurityContextHolder.setContext(securityContext);
		when(SecurityContextHolder.getContext().getAuthentication().getName()).thenReturn("USERNAME");
	}

    @Test
    public void getSubsistemesInfo_retornaSubsistemes() {
        SubsistemaMetricHelper.SubsistemesInfo info = SubsistemaMetricHelper.getSubsistemesInfo();
        assertNotNull(info);
        assertNotNull(info.getSubsistemesSalut());
        assertNotNull(info.getEstatGlobal());
    }

    @Test
    public void getSubsistemesInfo_conteTotsElsSubsistemes() {
        SubsistemaMetricHelper.SubsistemesInfo info = SubsistemaMetricHelper.getSubsistemesInfo();
        assertEquals(SubsistemaMetricHelper.SubsistemesEnum.values().length,
                info.getSubsistemesSalut().size());
    }

    @Test
    public void addSuccessOperation_noLlancaException() {
        assertDoesNotThrow(() ->
                SubsistemaMetricHelper.addSuccessOperation(
                        SubsistemaMetricHelper.SubsistemesEnum.CWS.name(), 100L));
    }

    @Test
    public void addErrorOperation_noLlancaException() {
        assertDoesNotThrow(() ->
                SubsistemaMetricHelper.addErrorOperation(
                        SubsistemaMetricHelper.SubsistemesEnum.CWS.name()));
    }

    @Test
    public void addSuccessOperationAmbServei_noLlancaException() {
        assertDoesNotThrow(() ->
                SubsistemaMetricHelper.addSuccessOperation(
                        SubsistemaMetricHelper.SubsistemesEnum.CRS.name(), "SV001", 50L));
    }

    @Test
    public void addErrorOperationAmbServei_noLlancaException() {
        assertDoesNotThrow(() ->
                SubsistemaMetricHelper.addErrorOperation(
                        SubsistemaMetricHelper.SubsistemesEnum.CRS.name(), "SV001"));
    }

    @Test
    public void addSuccessAmbServeiNull_noLlancaException() {
        assertDoesNotThrow(() ->
                SubsistemaMetricHelper.addSuccessOperation(
                        SubsistemaMetricHelper.SubsistemesEnum.CWA.name(), null, 100L));
    }

    @Test
    public void getMetrica_crearNovaMetrica_retornaMetrica() {
        assertNotNull(SubsistemaMetricHelper.getSubsistema("TEST_SUBSISTEMA"));
    }

    @Test
    public void getIntegracionsSalut_retornaLlista() {
        assertDoesNotThrow(() -> {
            var result = SubsistemaMetricHelper.getIntegracionsSalut();
            assertNotNull(result);
        });
    }

    @Test
    public void subsistemesEnum_nomNoNull() {
        for (SubsistemaMetricHelper.SubsistemesEnum s : SubsistemaMetricHelper.SubsistemesEnum.values()) {
            assertNotNull(s.getNom());
        }
    }

    @Test
    public void subsistemesEnum_valueOfCodi_trobat() {
        SubsistemaMetricHelper.SubsistemesEnum result =
                SubsistemaMetricHelper.SubsistemesEnum.valueOfCodi("CWS");
        assertEquals(SubsistemaMetricHelper.SubsistemesEnum.CWS, result);
    }

    @Test
    public void subsistemesEnum_valueOfCodi_noTrobat_retornaNull() {
        assertNull(SubsistemaMetricHelper.SubsistemesEnum.valueOfCodi("INEXISTENT"));
    }

    @Test
    public void sistemesCritics_cwsICrsSOnsistemaCritic() {
        assertTrue(SubsistemaMetricHelper.SubsistemesEnum.CWS.isSistemaCritic());
        assertTrue(SubsistemaMetricHelper.SubsistemesEnum.CRS.isSistemaCritic());
        assertFalse(SubsistemaMetricHelper.SubsistemesEnum.CWA.isSistemaCritic());
        assertFalse(SubsistemaMetricHelper.SubsistemesEnum.CRA.isSistemaCritic());
        assertFalse(SubsistemaMetricHelper.SubsistemesEnum.JUS.isSistemaCritic());
    }
}
