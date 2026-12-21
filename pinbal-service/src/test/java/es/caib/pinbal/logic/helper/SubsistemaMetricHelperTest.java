package es.caib.pinbal.logic.helper;

import es.caib.comanda.model.server.monitoring.EstatSalutEnum;
import es.caib.comanda.model.server.monitoring.IntegracioSalut;
import es.caib.pinbal.plugin.CalculEstatSalut;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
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

		// Les mètriques són estàtiques: cada prova comença sense peticions
		SubsistemaMetricHelper.reiniciaMetriques();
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


    // Estat de salut de les integracions SCSP i CLI
    // /////////////////////////////////////////////////////////

    private static final String CRS = SubsistemaMetricHelper.SubsistemesEnum.CRS.name();

    private static void peticions(String servei, int ok, int errors) {
        for (int i = 0; i < ok; i++) {
            SubsistemaMetricHelper.addSuccessOperation(CRS, servei, 10L);
        }
        for (int i = 0; i < errors; i++) {
            SubsistemaMetricHelper.addErrorOperation(CRS, servei);
        }
    }

    private static IntegracioSalut integracio(java.util.List<IntegracioSalut> integracions, String codi) {
        return integracions.stream()
                .filter(i -> codi.equals(i.getCodi()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("No hi ha la integració " + codi));
    }

    private static EstatSalutEnum estatServeis() {
        return integracio(SubsistemaMetricHelper.getIntegracionsSalut(), "SCSP").getEstat();
    }

    @Test
    public void estatIntegracio_senseCapPeticio_noRetornaIntegracions() {
        assertTrue(SubsistemaMetricHelper.getIntegracionsSalut().isEmpty());
    }

    @Test
    public void estatIntegracio_esCalculaSobreElTotalDePeticionsINoNomesLesCorrectes() {
        // 1 correcta i 1 errònia: 50% d'errors (abans es dividia per les correctes: 100% i DOWN)
        peticions("SV001", 1, 1);

        assertEquals(EstatSalutEnum.DEGRADED, estatServeis());
    }

    @Test
    public void estatIntegracio_totesCorrectes_UP() {
        peticions("SV001", 5, 0);

        assertEquals(EstatSalutEnum.UP, estatServeis());
    }

    @Test
    public void estatIntegracio_totesErronies_DOWN() {
        peticions("SV001", 0, 5);

        assertEquals(EstatSalutEnum.DOWN, estatServeis());
    }

    @Test
    public void estatIntegracio_periodeAmbPeticionsSuficients_usaElPercentatgeDelPeriode() {
        peticions("SV001", 18, 2); // 10% d'errors
        assertEquals(EstatSalutEnum.UP, estatServeis());

        peticions("SV001", 17, 3); // 15% d'errors
        assertEquals(EstatSalutEnum.WARN, estatServeis());
    }

    @Test
    public void estatIntegracio_periodeAmbPocsPeticions_usaLesDarreres20() {
        peticions("SV001", 0, CalculEstatSalut.MIN_PETICIONS);
        assertEquals(EstatSalutEnum.DOWN, estatServeis());

        // Una sola petició correcta no és significativa: les darreres 20 tenen 19 errors (95%)
        peticions("SV001", 1, 0);
        assertEquals(EstatSalutEnum.ERROR, estatServeis());
    }

    @Test
    public void estatIntegracio_periodeAmbPeticionsSuficients_ignoraLesAnteriors() {
        peticions("SV001", 0, CalculEstatSalut.MIN_PETICIONS);
        assertEquals(EstatSalutEnum.DOWN, estatServeis());

        peticions("SV001", CalculEstatSalut.MIN_PETICIONS, 0);
        assertEquals(EstatSalutEnum.UP, estatServeis());
    }

    @Test
    public void estatIntegracio_periodeSensePeticions_mantéLEstatDeLesDarreres() {
        peticions("SV001", 0, 3);
        assertEquals(EstatSalutEnum.DOWN, estatServeis());

        // Sense peticions noves no surt WARN (abans 0/0 donava NaN), sinó l'estat de les darreres peticions
        IntegracioSalut scsp = integracio(SubsistemaMetricHelper.getIntegracionsSalut(), "SCSP");
        assertEquals(EstatSalutEnum.DOWN, scsp.getEstat());
        assertEquals(0L, scsp.getPeticions().getPeticionsOkUltimPeriode());
        assertEquals(0L, scsp.getPeticions().getPeticionsErrorUltimPeriode());
    }

    @Test
    public void estatIntegracio_agregaTotsElsServeis() {
        peticions("SV001", 10, 0);
        peticions("SV002", 0, 10);

        IntegracioSalut scsp = integracio(SubsistemaMetricHelper.getIntegracionsSalut(), "SCSP");

        assertEquals(EstatSalutEnum.DEGRADED, scsp.getEstat()); // 50% d'errors entre els dos serveis
        assertEquals(10L, scsp.getPeticions().getPeticionsOkUltimPeriode());
        assertEquals(10L, scsp.getPeticions().getPeticionsErrorUltimPeriode());
        assertEquals(2, scsp.getPeticions().getPeticionsPerEntorn().size());
    }

    @Test
    public void estatIntegracio_aplicacionsClient_comptaLesPeticionsDelPeriode() {
        // Abans, en llegir SCSP es reiniciaven també els comptadors de CLI i sempre sortien a 0
        peticions("SV001", 3, 1);

        java.util.List<IntegracioSalut> integracions = SubsistemaMetricHelper.getIntegracionsSalut();
        IntegracioSalut cli = integracio(integracions, "CLI");

        assertEquals(3L, cli.getPeticions().getPeticionsOkUltimPeriode());
        assertEquals(1L, cli.getPeticions().getPeticionsErrorUltimPeriode());
        assertEquals(EstatSalutEnum.DEGRADED, cli.getEstat()); // 25% d'errors (1 de 4)
    }

    @Test
    public void estatIntegracio_aplicacionsClientIServeisEsCalculenPerSeparat() {
        // Peticions sense servei: només compten per a les aplicacions client
        SubsistemaMetricHelper.addErrorOperation(CRS);
        SubsistemaMetricHelper.addErrorOperation(CRS);
        peticions("SV001", 2, 0);

        java.util.List<IntegracioSalut> integracions = SubsistemaMetricHelper.getIntegracionsSalut();

        assertEquals(EstatSalutEnum.UP, integracio(integracions, "SCSP").getEstat());
        assertEquals(EstatSalutEnum.DEGRADED, integracio(integracions, "CLI").getEstat()); // 2 de 4
    }

    // Només les entrades de recobriment (API) compten com a aplicacions client

    @Test
    public void consultesWebIJustificants_noRegistrenClient() {
        // Abans, qualsevol usuari web autenticat sortia a "Aplicacions client"
        SubsistemaMetricHelper.addSuccessOperation(SubsistemaMetricHelper.SubsistemesEnum.CWS.name(), "SV001", 10L);
        SubsistemaMetricHelper.addErrorOperation(SubsistemaMetricHelper.SubsistemesEnum.CWA.name(), "SV001");
        SubsistemaMetricHelper.addSuccessOperation(SubsistemaMetricHelper.SubsistemesEnum.JUS.name(), 10L);
        SubsistemaMetricHelper.addErrorOperation(SubsistemaMetricHelper.SubsistemesEnum.JUS.name());

        java.util.List<IntegracioSalut> integracions = SubsistemaMetricHelper.getIntegracionsSalut();
        assertTrue(integracions.stream().noneMatch(i -> "CLI".equals(i.getCodi())));
        // El servei SCSP sí que es compta
        assertEquals(1L, integracio(integracions, "SCSP").getPeticions().getPeticionsOkUltimPeriode());
        assertEquals(1L, integracio(integracions, "SCSP").getPeticions().getPeticionsErrorUltimPeriode());
    }

    @Test
    public void consultesRecobrimentSincronesIAsincrones_registrenClient() {
        SubsistemaMetricHelper.addSuccessOperation(CRS, "SV001", 10L);
        SubsistemaMetricHelper.addErrorOperation(SubsistemaMetricHelper.SubsistemesEnum.CRA.name(), "SV001");

        IntegracioSalut cli = integracio(SubsistemaMetricHelper.getIntegracionsSalut(), "CLI");
        assertEquals(1L, cli.getPeticions().getPeticionsOkUltimPeriode());
        assertEquals(1L, cli.getPeticions().getPeticionsErrorUltimPeriode());
        assertTrue(cli.getPeticions().getPeticionsPerEntorn().containsKey("USERNAME"));
    }

    // Sense usuari autenticat (tasques programades): no s'ha de registrar cap aplicació client

    @Test
    public void senseAutenticacio_noLlancaExceptionINoRegistraClient() {
        SecurityContextHolder.setContext(SecurityContextHolder.createEmptyContext());

        // Abans: NullPointerException a getAuthentication().getName()
        assertDoesNotThrow(() -> peticions("SV001", 1, 1));

        java.util.List<IntegracioSalut> integracions = SubsistemaMetricHelper.getIntegracionsSalut();
        assertEquals(1L, integracio(integracions, "SCSP").getPeticions().getPeticionsOkUltimPeriode());
        assertTrue(integracions.stream().noneMatch(i -> "CLI".equals(i.getCodi())));
    }

    @Test
    public void usuariAnonim_noRegistraClient() {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(new AnonymousAuthenticationToken("clau", "anonymousUser",
                AuthorityUtils.createAuthorityList("ROLE_ANONYMOUS")));
        SecurityContextHolder.setContext(context);

        peticions("SV001", 1, 1);

        assertTrue(SubsistemaMetricHelper.getIntegracionsSalut().stream().noneMatch(i -> "CLI".equals(i.getCodi())));
    }

    // Estat dels subsistemes (mateixa política)

    @Test
    public void estatSubsistema_senseCapPeticio_UNKNOWN() {
        SubsistemaMetricHelper.SubsistemesInfo info = SubsistemaMetricHelper.getSubsistemesInfo();

        info.getSubsistemesSalut().forEach(s -> assertEquals(EstatSalutEnum.UNKNOWN, s.getEstat(), s.getCodi()));
        assertEquals(EstatSalutEnum.UNKNOWN, info.getEstatGlobal());
    }

    @Test
    public void estatSubsistema_ambPocsPeticions_usaLesDarreres() {
        peticions(null, 1, 1);

        SubsistemaMetricHelper.SubsistemesInfo info = SubsistemaMetricHelper.getSubsistemesInfo();

        assertEquals(EstatSalutEnum.DEGRADED, info.getSubsistemesSalut().stream()
                .filter(s -> CRS.equals(s.getCodi())).findFirst().orElseThrow().getEstat());
    }
}
