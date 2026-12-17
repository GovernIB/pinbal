package es.caib.pinbal.api.interna.controller.recobriment.v2;

import com.fasterxml.jackson.databind.ObjectMapper;
import es.caib.pinbal.client.procediments.ProcedimentBasic;
import es.caib.pinbal.client.recobriment.model.ScspJustificante;
import es.caib.pinbal.client.recobriment.v2.DadaEspecifica;
import es.caib.pinbal.client.recobriment.v2.GrupDadesEspecifiques;
import es.caib.pinbal.client.recobriment.v2.Regla;
import es.caib.pinbal.client.recobriment.v2.DadesComunesResposta;
import es.caib.pinbal.client.recobriment.v2.Entitat;
import es.caib.pinbal.client.recobriment.v2.PeticioAsincrona;
import es.caib.pinbal.client.recobriment.v2.PeticioConfirmacioAsincrona;
import es.caib.pinbal.client.recobriment.v2.PeticioRespostaAsincrona;
import es.caib.pinbal.client.recobriment.v2.PeticioRespostaSincrona;
import es.caib.pinbal.client.recobriment.v2.PeticioSincrona;
import es.caib.pinbal.client.recobriment.v2.Titular;
import es.caib.pinbal.client.recobriment.v2.ValorEnum;
import es.caib.pinbal.client.serveis.ServeiBasic;
import es.caib.pinbal.logic.intf.dto.apiresponse.ServiceExecutionException;
import es.caib.pinbal.logic.intf.service.RecobrimentService;
import es.caib.pinbal.logic.intf.service.exception.RecobrimentLimitSuperatException;
import es.caib.pinbal.logic.intf.service.exception.AccessDenegatException;
import es.caib.pinbal.logic.intf.service.exception.ConsultaNotFoundException;
import es.caib.pinbal.logic.intf.service.exception.EntitatNotFoundException;
import es.caib.pinbal.logic.intf.service.exception.ProcedimentNotFoundException;
import es.caib.pinbal.logic.intf.service.exception.ServeiNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.hamcrest.CoreMatchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
public class RecobrimentRestV2ControllerTest {

    private MockMvc mockMvc;

    @Mock
    private RecobrimentService recobrimentService;

    @InjectMocks
    private RecobrimentRestV2Controller recobrimentRestV2Controller;

    @BeforeEach
    public void setUp() {
        // Configurar el MockMvc amb el convertidor personalitzat
        MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter();
        converter.setObjectMapper(new ObjectMapper());

        // Configurem MockMvc directament sense context de WebApplicationContext
        this.mockMvc = MockMvcBuilders
                .standaloneSetup(recobrimentRestV2Controller)
                .setMessageConverters(converter)
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();
    }

    // TESTS getEntitats
    // /////////////////////////////////////////////////////////

    @Test
    public void testGetEntitats_ReturnsOkWithEntitats() throws Exception {
        List<Entitat> entitats = Arrays.asList(
                Entitat.builder().codi("ENTITAT_001").nom("Entitat 1").build(),
                Entitat.builder().codi("ENTITAT_002").nom("Entitat 2").build()
        );

        when(recobrimentService.getEntitats()).thenReturn(entitats);

        mockMvc.perform(get("/recobriment/v2/entitats")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.[0].codi").value("ENTITAT_001"))
                .andExpect(jsonPath("$.[0].nom").value("Entitat 1"))
                .andExpect(jsonPath("$.[1].codi").value("ENTITAT_002"))
                .andExpect(jsonPath("$.[1].nom").value("Entitat 2"));
    }

    @Test
    public void testGetEntitats_ReturnsNoContentWhenEmpty() throws Exception {
        when(recobrimentService.getEntitats()).thenReturn(new ArrayList<Entitat>());

        mockMvc.perform(get("/recobriment/v2/entitats")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
    }

    @Test
    public void testGetEntitats_ReturnsForbiddenWhenAccessDenied() throws Exception {
        when(recobrimentService.getEntitats()).thenThrow(new AccessDenegatException(Arrays.asList("PBL_WS")));

        mockMvc.perform(get("/recobriment/v2/entitats")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    public void testGetEntitats_ReturnsInternalServerErrorWhenServiceException() throws Exception {
        when(recobrimentService.getEntitats()).thenThrow(new ServiceExecutionException("Error occurred"));

        mockMvc.perform(get("/recobriment/v2/entitats")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());
    }

    // TESTS getProcediments
    // /////////////////////////////////////////////////////////

    @Test
    public void testGetProcediments_ReturnsOkWithProcediments() throws Exception {
        List<ProcedimentBasic> procediments = Arrays.asList(
                ProcedimentBasic.builder().codi("PROC_001").nom("Procediment 1").codiSia("123456").build(),
                ProcedimentBasic.builder().codi("PROC_002").nom("Procediment 2").build()
        );

        when(recobrimentService.getProcediments("ENTITAT01")).thenReturn(procediments);

        mockMvc.perform(get("/recobriment/v2/entitats/ENTITAT01/procediments")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.[0].codi").value("PROC_001"))
                .andExpect(jsonPath("$.[0].nom").value("Procediment 1"))
                .andExpect(jsonPath("$.[0].codiSia").value("123456"))
                .andExpect(jsonPath("$.[1].codi").value("PROC_002"))
                .andExpect(jsonPath("$.[1].nom").value("Procediment 2"));
    }

    @Test
    public void testGetProcediments_ReturnsNoContentWhenEmpty() throws Exception {
        when(recobrimentService.getProcediments("ENTITAT01")).thenReturn(new ArrayList<ProcedimentBasic>());

        mockMvc.perform(get("/recobriment/v2/entitats/ENTITAT01/procediments")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
    }

    @Test
    public void testGetProcediments_ReturnsNotFoundWhenEntitatNotFound() throws Exception {
        when(recobrimentService.getProcediments("ENTITAT01")).thenThrow(new EntitatNotFoundException("Entity not found"));

        mockMvc.perform(get("/recobriment/v2/entitats/ENTITAT01/procediments")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testGetProcediments_ReturnsForbiddenWhenAccessDenied() throws Exception {
        when(recobrimentService.getProcediments("ENTITAT01")).thenThrow(new AccessDenegatException(Arrays.asList("PBL_WS")));

        mockMvc.perform(get("/recobriment/v2/entitats/ENTITAT01/procediments")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    public void testGetProcediments_ReturnsInternalServerErrorWhenServiceException() throws Exception {
        when(recobrimentService.getProcediments("ENTITAT01")).thenThrow(new ServiceExecutionException("Error occurred"));

        mockMvc.perform(get("/recobriment/v2/entitats/ENTITAT01/procediments")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());
    }

    // TESTS getServeis
    // /////////////////////////////////////////////////////////

    @Test
    public void testGetServeis_ReturnsOkWithServeis() throws Exception {
        List<ServeiBasic> serveis = Arrays.asList(
                ServeiBasic.builder().codi("SERVEI_001").descripcio("Servei 1").build(),
                ServeiBasic.builder().codi("SERVEI_002").descripcio("Servei 2").build()
        );

        when(recobrimentService.getServeis(false)).thenReturn(serveis);

        mockMvc.perform(get("/recobriment/v2/serveis")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.[0].codi").value("SERVEI_001"))
                .andExpect(jsonPath("$.[0].descripcio").value("Servei 1"))
                .andExpect(jsonPath("$.[1].codi").value("SERVEI_002"))
                .andExpect(jsonPath("$.[1].descripcio").value("Servei 2"));
    }

    /**
     * Sense el paràmetre 'ambPermisos' la resposta ha de ser idèntica a la de
     * les versions anteriors de l'API: els camps nous no s'hi han d'incloure.
     */
    @Test
    public void testGetServeis_SenseAmbPermisos_NoInclouElsCampsNous() throws Exception {
        List<ServeiBasic> serveis = Arrays.asList(
                ServeiBasic.builder().codi("SERVEI_001").descripcio("Servei 1").actiu(true).build()
        );

        when(recobrimentService.getServeis(false)).thenReturn(serveis);

        mockMvc.perform(get("/recobriment/v2/serveis")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.[0].codi").value("SERVEI_001"))
                .andExpect(jsonPath("$.[0].actiu").value(true))
                .andExpect(jsonPath("$.[0].permis").doesNotExist())
                .andExpect(jsonPath("$.[0].documentsTipusPermesos").doesNotExist());
    }

    @Test
    public void testGetServeis_AmbPermisos_InclouElsCampsNous() throws Exception {
        List<ServeiBasic> serveis = Arrays.asList(
                ServeiBasic.builder()
                        .codi("SERVEI_001")
                        .descripcio("Servei 1")
                        .actiu(true)
                        .permis(true)
                        .documentsTipusPermesos(Arrays.asList(Titular.DocumentTipus.DNI, Titular.DocumentTipus.NIF))
                        .build()
        );

        when(recobrimentService.getServeis(true)).thenReturn(serveis);

        mockMvc.perform(get("/recobriment/v2/serveis")
                        .param("ambPermisos", "true")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.[0].permis").value(true))
                .andExpect(jsonPath("$.[0].documentsTipusPermesos[0]").value("DNI"))
                .andExpect(jsonPath("$.[0].documentsTipusPermesos[1]").value("NIF"));
    }

    @Test
    public void testGetServeis_ReturnsNoContentWhenEmpty() throws Exception {
        when(recobrimentService.getServeis(false)).thenReturn(new ArrayList<ServeiBasic>());

        mockMvc.perform(get("/recobriment/v2/serveis")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
    }

    @Test
    public void testGetServeis_ReturnsForbiddenWhenAccessDenied() throws Exception {
        when(recobrimentService.getServeis(false)).thenThrow(new AccessDenegatException(Arrays.asList("PBL_WS")));

        mockMvc.perform(get("/recobriment/v2/serveis")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    public void testGetServeis_ReturnsInternalServerErrorWhenServiceException() throws Exception {
        when(recobrimentService.getServeis(false)).thenThrow(new ServiceExecutionException("Error occurred"));

        mockMvc.perform(get("/recobriment/v2/serveis")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());
    }

    // TESTS getServeisByEntitat
    // /////////////////////////////////////////////////////////

    @Test
    public void testGetServeisPerEntitat_ReturnsOkWithServeis() throws Exception {
        List<ServeiBasic> serveis = Arrays.asList(
                ServeiBasic.builder().codi("SERVEI_001").descripcio("Servei 1").build(),
                ServeiBasic.builder().codi("SERVEI_002").descripcio("Servei 2").build()
        );

        when(recobrimentService.getServeisByEntitat("ENTITAT01", false)).thenReturn(serveis);

        mockMvc.perform(get("/recobriment/v2/entitats/ENTITAT01/serveis")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.[0].codi").value("SERVEI_001"))
                .andExpect(jsonPath("$.[0].descripcio").value("Servei 1"))
                .andExpect(jsonPath("$.[1].codi").value("SERVEI_002"))
                .andExpect(jsonPath("$.[1].descripcio").value("Servei 2"));
    }

    @Test
    public void testGetServeisPerEntitat_ReturnsNoContentWhenEmpty() throws Exception {
        when(recobrimentService.getServeisByEntitat("ENTITAT01", false)).thenReturn(new ArrayList<ServeiBasic>());

        mockMvc.perform(get("/recobriment/v2/entitats/ENTITAT01/serveis")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
    }

    @Test
    public void testGetServeisPerEntitat_ReturnsNotFoundWhenEntityNotFound() throws Exception {
        when(recobrimentService.getServeisByEntitat("ENTITAT01", false)).thenThrow(new EntitatNotFoundException("Entity not found"));

        mockMvc.perform(get("/recobriment/v2/entitats/ENTITAT01/serveis")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testGetServeisPerEntitat_ReturnsForbiddenWhenAccessDenied() throws Exception {
        when(recobrimentService.getServeisByEntitat("ENTITAT01", false)).thenThrow(new AccessDenegatException(Arrays.asList("PBL_WS")));

        mockMvc.perform(get("/recobriment/v2/entitats/ENTITAT01/serveis")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    public void testGetServeisPerEntitat_ReturnsInternalServerErrorWhenServiceException() throws Exception {
        when(recobrimentService.getServeisByEntitat("ENTITAT01", false)).thenThrow(new ServiceExecutionException("Error occurred"));

        mockMvc.perform(get("/recobriment/v2/entitats/ENTITAT01/serveis")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());
    }

    // TESTS getServeisByProcediment
    // /////////////////////////////////////////////////////////

    @Test
    public void testGetServeisPerProcediment_ReturnsOkWithServeis() throws Exception {
        List<ServeiBasic> serveis = Arrays.asList(
                ServeiBasic.builder().codi("SERVEI_001").descripcio("Servei 1").build(),
                ServeiBasic.builder().codi("SERVEI_002").descripcio("Servei 2").build()
        );

        when(recobrimentService.getServeisByProcediment("ENT001", "PROC001", false)).thenReturn(serveis);

        mockMvc.perform(get("/recobriment/v2/entitats/ENT001/procediments/PROC001/serveis")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.[0].codi").value("SERVEI_001"))
                .andExpect(jsonPath("$.[0].descripcio").value("Servei 1"))
                .andExpect(jsonPath("$.[1].codi").value("SERVEI_002"))
                .andExpect(jsonPath("$.[1].descripcio").value("Servei 2"));
    }

    @Test
    public void testGetServeisPerProcediment_ReturnsNoContentWhenEmpty() throws Exception {
        when(recobrimentService.getServeisByProcediment("ENT001", "PROC001", false)).thenReturn(new ArrayList<ServeiBasic>());

        mockMvc.perform(get("/recobriment/v2/entitats/ENT001/procediments/PROC001/serveis")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
    }

    @Test
    public void testGetServeisPerProcediment_ReturnsNotFoundWhenProcedimentNotFound() throws Exception {
        when(recobrimentService.getServeisByProcediment("ENT001", "PROC001", false)).thenThrow(new ProcedimentNotFoundException("Procediment not found"));

        mockMvc.perform(get("/recobriment/v2/entitats/ENT001/procediments/PROC001/serveis")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testGetServeisPerProcediment_ReturnsForbiddenWhenAccessDenied() throws Exception {
        when(recobrimentService.getServeisByProcediment("ENT001", "PROC001", false)).thenThrow(new AccessDenegatException(Arrays.asList("PBL_WS")));

        mockMvc.perform(get("/recobriment/v2/entitats/ENT001/procediments/PROC001/serveis")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    public void testGetServeisPerProcediment_ReturnsInternalServerErrorWhenServiceException() throws Exception {
        when(recobrimentService.getServeisByProcediment("ENT001", "PROC001", false)).thenThrow(new ServiceExecutionException("Error occurred"));

        mockMvc.perform(get("/recobriment/v2/entitats/ENT001/procediments/PROC001/serveis")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());
    }

    // TESTS getDadesEspecifiques
    // /////////////////////////////////////////////////////////

    @Test
    public void testGetDadesEspecifiques() throws Exception {
        List<DadaEspecifica> dadesEspecifiques = Arrays.asList(
                DadaEspecifica.builder().codi("DADA_001").etiqueta("Dada 1").grup("Grup 1")
                        .enumTipus(DadaEspecifica.EnumTipus.PAIS).visible(true).ordre(3).build(),
                DadaEspecifica.builder().codi("DADA_002").etiqueta("Dada 2").build()
        );

        when(recobrimentService.getDadesEspecifiquesByServei("SERVEI001")).thenReturn(dadesEspecifiques);

        mockMvc.perform(get("/recobriment/v2/serveis/SERVEI001/dadesEspecifiques")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.[0].codi").value("DADA_001"))
                .andExpect(jsonPath("$.[0].etiqueta").value("Dada 1"))
                .andExpect(jsonPath("$.[0].grup").value("Grup 1"))
                .andExpect(jsonPath("$.[0].enumTipus").value("PAIS"))
                .andExpect(jsonPath("$.[0].visible").value(true))
                .andExpect(jsonPath("$.[0].ordre").value(3))
                .andExpect(jsonPath("$.[1].codi").value("DADA_002"))
                .andExpect(jsonPath("$.[1].etiqueta").value("Dada 2"));
    }

    @Test
    public void testGetDadesEspecifiques_ReturnsNoContentWhenEmpty() throws Exception {
        when(recobrimentService.getDadesEspecifiquesByServei("SERVEI001")).thenReturn(new ArrayList<DadaEspecifica>());

        mockMvc.perform(get("/recobriment/v2/serveis/SERVEI001/dadesEspecifiques")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
    }

    @Test
    public void testGetDadesEspecifiques_ReturnsNotFoundWhenServeiNotFound() throws Exception {
        when(recobrimentService.getDadesEspecifiquesByServei("SERVEI001")).thenThrow(new ServeiNotFoundException("Servei not found"));

        mockMvc.perform(get("/recobriment/v2/serveis/SERVEI001/dadesEspecifiques")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testGetDadesEspecifiques_ReturnsAccessDenied() throws Exception {
        when(recobrimentService.getDadesEspecifiquesByServei("SERVEI001")).thenThrow(new AccessDenegatException(Arrays.asList("PBL_WS")));

        mockMvc.perform(get("/recobriment/v2/serveis/SERVEI001/dadesEspecifiques")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    public void testGetDadesEspecifiques_ReturnsInternalServerErrorWhenServiceException() throws Exception {
        when(recobrimentService.getDadesEspecifiquesByServei("SERVEI001")).thenThrow(new ServiceExecutionException("Error occurred"));

        mockMvc.perform(get("/recobriment/v2/serveis/SERVEI001/dadesEspecifiques")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());
    }

    // TESTS getGrups
    // /////////////////////////////////////////////////////////

    @Test
    public void testGetGrups_ReturnsOkWithGrups() throws Exception {
        GrupDadesEspecifiques subgrup = GrupDadesEspecifiques.builder().codi("Grup 1/Subgrup").nom("Subgrup").ordre(1).build();
        List<GrupDadesEspecifiques> grups = Arrays.asList(
                GrupDadesEspecifiques.builder().codi("Grup 1").nom("Grup 1").ordre(1).ajuda("Ajuda")
                        .subgrups(Arrays.asList(subgrup)).build());

        when(recobrimentService.getGrupsByServei("SERVEI001")).thenReturn(grups);

        mockMvc.perform(get("/recobriment/v2/serveis/SERVEI001/grups")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.[0].codi").value("Grup 1"))
                .andExpect(jsonPath("$.[0].ordre").value(1))
                .andExpect(jsonPath("$.[0].ajuda").value("Ajuda"))
                .andExpect(jsonPath("$.[0].subgrups[0].codi").value("Grup 1/Subgrup"))
                .andExpect(jsonPath("$.[0].subgrups[0].nom").value("Subgrup"));
    }

    @Test
    public void testGetGrups_ReturnsNoContentWhenEmpty() throws Exception {
        when(recobrimentService.getGrupsByServei("SERVEI001")).thenReturn(new ArrayList<GrupDadesEspecifiques>());

        mockMvc.perform(get("/recobriment/v2/serveis/SERVEI001/grups")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
    }

    @Test
    public void testGetGrups_ReturnsNotFoundWhenServeiNotFound() throws Exception {
        when(recobrimentService.getGrupsByServei("SERVEI001")).thenThrow(new ServeiNotFoundException("Servei not found"));

        mockMvc.perform(get("/recobriment/v2/serveis/SERVEI001/grups")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testGetGrups_ReturnsAccessDenied() throws Exception {
        when(recobrimentService.getGrupsByServei("SERVEI001")).thenThrow(new AccessDenegatException(Arrays.asList("PBL_WS")));

        mockMvc.perform(get("/recobriment/v2/serveis/SERVEI001/grups")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    public void testGetGrups_ReturnsInternalServerErrorWhenServiceException() throws Exception {
        when(recobrimentService.getGrupsByServei("SERVEI001")).thenThrow(new ServiceExecutionException("Error occurred"));

        mockMvc.perform(get("/recobriment/v2/serveis/SERVEI001/grups")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());
    }

    // TESTS getRegles
    // /////////////////////////////////////////////////////////

    @Test
    public void testGetRegles_ReturnsOkWithRegles() throws Exception {
        List<Regla> regles = Arrays.asList(
                Regla.builder()
                        .nom("Regla 1")
                        .ordre(1)
                        .modificat(Regla.ReglaModificat.ALGUN_CAMP)
                        .modificatValors(Arrays.asList("path/campA"))
                        .accio(Regla.ReglaAccio.OBLIGATORI)
                        .afectatValors(Arrays.asList("path/campB"))
                        .build());

        when(recobrimentService.getReglesByServei("SERVEI001")).thenReturn(regles);

        mockMvc.perform(get("/recobriment/v2/serveis/SERVEI001/regles")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.[0].nom").value("Regla 1"))
                .andExpect(jsonPath("$.[0].ordre").value(1))
                .andExpect(jsonPath("$.[0].modificat").value("ALGUN_CAMP"))
                .andExpect(jsonPath("$.[0].modificatValors[0]").value("path/campA"))
                .andExpect(jsonPath("$.[0].accio").value("OBLIGATORI"))
                .andExpect(jsonPath("$.[0].afectatValors[0]").value("path/campB"));
    }

    @Test
    public void testGetRegles_ReturnsNoContentWhenEmpty() throws Exception {
        when(recobrimentService.getReglesByServei("SERVEI001")).thenReturn(new ArrayList<Regla>());

        mockMvc.perform(get("/recobriment/v2/serveis/SERVEI001/regles")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
    }

    @Test
    public void testGetRegles_ReturnsNotFoundWhenServeiNotFound() throws Exception {
        when(recobrimentService.getReglesByServei("SERVEI001")).thenThrow(new ServeiNotFoundException("Servei not found"));

        mockMvc.perform(get("/recobriment/v2/serveis/SERVEI001/regles")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testGetRegles_ReturnsAccessDenied() throws Exception {
        when(recobrimentService.getReglesByServei("SERVEI001")).thenThrow(new AccessDenegatException(Arrays.asList("PBL_WS")));

        mockMvc.perform(get("/recobriment/v2/serveis/SERVEI001/regles")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    public void testGetRegles_ReturnsInternalServerErrorWhenServiceException() throws Exception {
        when(recobrimentService.getReglesByServei("SERVEI001")).thenThrow(new ServiceExecutionException("Error occurred"));

        mockMvc.perform(get("/recobriment/v2/serveis/SERVEI001/regles")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());
    }

    // TESTS getValorsEnum
    // /////////////////////////////////////////////////////////

    @Test
    public void testGetValorsEnum_ReturnsOkWithValors() throws Exception {
        List<ValorEnum> valorsEnum = Arrays.asList(
                ValorEnum.builder().codi("ENUM_001").valor("Valor 1").build(),
                ValorEnum.builder().codi("ENUM_002").valor("Valor 2").build()
        );

        when(recobrimentService.getValorsEnumByServei("SERVEI001", "CAMP001", "ENUM001", "filtre"))
                .thenReturn(valorsEnum);

        mockMvc.perform(get("/recobriment/v2/serveis/SERVEI001/camps/CAMP001/enumerat/ENUM001")
                        .param("filtre", "filtre")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.[0].codi").value("ENUM_001"))
                .andExpect(jsonPath("$.[0].valor").value("Valor 1"))
                .andExpect(jsonPath("$.[1].codi").value("ENUM_002"))
                .andExpect(jsonPath("$.[1].valor").value("Valor 2"));
    }

    @Test
    public void testGetValorsEnum_ReturnsNoContentWhenEmpty() throws Exception {
        when(recobrimentService.getValorsEnumByServei("SERVEI001", "CAMP001", "ENUM001", "filtre"))
                .thenReturn(new ArrayList<ValorEnum>());

        mockMvc.perform(get("/recobriment/v2/serveis/SERVEI001/camps/CAMP001/enumerat/ENUM001")
                        .param("filtre", "filtre")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
    }

    @Test
    public void testGetValorsEnum_ReturnsForbiddenWhenAccessDenied() throws Exception {
        when(recobrimentService.getValorsEnumByServei("SERVEI001", "CAMP001", "ENUM001", "filtre"))
                .thenThrow(new AccessDenegatException(Arrays.asList("PBL_WS")));

        mockMvc.perform(get("/recobriment/v2/serveis/SERVEI001/camps/CAMP001/enumerat/ENUM001")
                        .param("filtre", "filtre")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    public void testGetValorsEnum_ReturnsNotFoundWhenServeiNotFound() throws Exception {
        when(recobrimentService.getValorsEnumByServei("SERVEI001", "CAMP001", "ENUM001", "filtre"))
                .thenThrow(new ServeiNotFoundException("Servei not found"));

        mockMvc.perform(get("/recobriment/v2/serveis/SERVEI001/camps/CAMP001/enumerat/ENUM001")
                        .param("filtre", "filtre")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testGetValorsEnum_ReturnsInternalServerErrorWhenServiceException() throws Exception {
        when(recobrimentService.getValorsEnumByServei("SERVEI001", "CAMP001", "ENUM001", "filtre"))
                .thenThrow(new ServiceExecutionException("Error occurred"));

        mockMvc.perform(get("/recobriment/v2/serveis/SERVEI001/camps/CAMP001/enumerat/ENUM001")
                        .param("filtre", "filtre")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());
    }

    // TESTS peticioSincrona
    // /////////////////////////////////////////////////////////

    @Test
    public void testPeticioSincrona_ReturnsOkWithValidRequest() throws Exception {
        PeticioSincrona peticio = PeticioSincrona.builder().build();
        PeticioRespostaSincrona resposta = PeticioRespostaSincrona.builder().error(false).build();
        Map<String, List<String>> respostaValidacio = new java.util.HashMap<>();

        when(recobrimentService.validatePeticio(anyString(), eq(peticio))).thenReturn(respostaValidacio);
        when(recobrimentService.peticionSincrona(peticio)).thenReturn(resposta);

        mockMvc.perform(post("/recobriment/v2/serveis/SERVEI001/peticioSincrona")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(peticio)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.error").value(false));
    }

    @Test
    public void testPeticioSincrona_LimitSuperat_RetornaTooManyRequests() throws Exception {
        PeticioSincrona peticio = PeticioSincrona.builder().build();
        when(recobrimentService.validatePeticio(anyString(), eq(peticio))).thenReturn(new java.util.HashMap<>());
        when(recobrimentService.peticionSincrona(peticio))
                .thenThrow(new RecobrimentLimitSuperatException("S'ha superat el nombre màxim d'enviaments per minut (4)"));

        mockMvc.perform(post("/recobriment/v2/serveis/SERVEI001/peticioSincrona")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(peticio)))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.error").value(true))
                .andExpect(jsonPath("$.estat").value("ERROR"))
                .andExpect(jsonPath("$.missatge").value("S'ha superat el nombre màxim d'enviaments per minut (4)"));
    }

    @Test
    public void testPeticioAsincrona_LimitSuperat_RetornaTooManyRequests() throws Exception {
        PeticioAsincrona peticio = PeticioAsincrona.builder().build();
        when(recobrimentService.validatePeticio(anyString(), eq(peticio))).thenReturn(new java.util.HashMap<>());
        when(recobrimentService.peticionAsincrona(peticio))
                .thenThrow(new RecobrimentLimitSuperatException("S'ha superat el nombre màxim d'enviaments per dia (8000)"));

        mockMvc.perform(post("/recobriment/v2/serveis/SERVEI001/peticioAsincrona")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(peticio)))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.error").value(true))
                .andExpect(jsonPath("$.missatge").value("S'ha superat el nombre màxim d'enviaments per dia (8000)"));
    }

    @Test
    public void testPeticioSincrona_ReturnsForbiddenWhenEjbAccessDenied() throws Exception {
        PeticioSincrona peticio = PeticioSincrona.builder().build();
        when(recobrimentService.validatePeticio(anyString(), eq(peticio))).thenThrow(new javax.ejb.EJBAccessException("WFLYEJB0364"));

        mockMvc.perform(post("/recobriment/v2/serveis/SERVEI001/peticioSincrona")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(peticio)))
                .andExpect(status().isForbidden());
    }

    @Test
    public void testPeticioSincrona_IgnoraAplicacioGuardaJustificantArxiuDesfasat() throws Exception {
        PeticioRespostaSincrona resposta = PeticioRespostaSincrona.builder().error(false).build();
        Map<String, List<String>> respostaValidacio = new java.util.HashMap<>();

        when(recobrimentService.validatePeticio(anyString(), any(PeticioSincrona.class))).thenReturn(respostaValidacio);
        when(recobrimentService.peticionSincrona(any(PeticioSincrona.class))).thenReturn(resposta);

        String peticio = "{"
                + "\"dadesComunes\":{},"
                + "\"solicitud\":{"
                + "\"expedient\":\"1234\","
                + "\"aplicacioGuardaJustificantArxiu\":false"
                + "},"
                + "\"aplicacioGuardaJustificantArxiu\":false"
                + "}";

        mockMvc.perform(post("/recobriment/v2/serveis/SERVEI001/peticioSincrona")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(peticio))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.error").value(false));
    }

    @Test
    public void testPeticioSincrona_ReturnsOkWithValidationErrors() throws Exception {
        PeticioSincrona peticio = PeticioSincrona.builder().build();
        java.util.Map<String, List<String>> errors = new java.util.HashMap<>();
        errors.put("field1", Arrays.asList("Error 1", "Error 2"));

        PeticioRespostaSincrona resposta = PeticioRespostaSincrona.builder()
                .error(true)
                .errorsValidacio(errors)
                .missatge("S'han produït errors en la validació de les dades de la petició.")
                .build();

        when(recobrimentService.validatePeticio(anyString(), eq(peticio))).thenReturn(errors);

        mockMvc.perform(post("/recobriment/v2/serveis/SERVEI001/peticioSincrona")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(peticio)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.error").value(true))
                .andExpect(jsonPath("$.missatge").value(containsString("errors en la validaci")));
    }

    @Test
    public void testPeticioSincrona_ReturnsInternalServerErrorWhenExceptionOccurs() throws Exception {
        PeticioSincrona peticio = PeticioSincrona.builder().build();

        when(recobrimentService.validatePeticio(anyString(), eq(peticio))).thenThrow(new ServiceExecutionException("Error occurred"));

        mockMvc.perform(post("/recobriment/v2/serveis/SERVEI001/peticioSincrona")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(peticio)))
                .andExpect(status().isInternalServerError());
    }


    // TESTS peticioAsincrona
    // /////////////////////////////////////////////////////////

    @Test
    public void testPeticioAsincrona_ReturnsOkWithValidRequest() throws Exception {
        PeticioAsincrona peticio = PeticioAsincrona.builder().build();
        PeticioConfirmacioAsincrona resposta = PeticioConfirmacioAsincrona.builder().error(false).build();
        Map<String, List<String>> respostaValidacio = new java.util.HashMap<>();

        when(recobrimentService.validatePeticio(anyString(), eq(peticio))).thenReturn(respostaValidacio);
        when(recobrimentService.peticionAsincrona(peticio)).thenReturn(resposta);

        mockMvc.perform(post("/recobriment/v2/serveis/SERVEI001/peticioAsincrona")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(peticio)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.error").value(false));
    }

    @Test
    public void testPeticioAsincrona_ReturnsOkWithValidationErrors() throws Exception {
        PeticioAsincrona peticio = PeticioAsincrona.builder().build();
        java.util.Map<String, List<String>> errors = new java.util.HashMap<>();
        errors.put("field1", Arrays.asList("Error 1", "Error 2"));

        PeticioRespostaAsincrona resposta = PeticioRespostaAsincrona.builder()
                .error(true)
                .errorsValidacio(errors)
                .missatge("S'han produït errors en la validació de les dades de la petició.")
                .build();

        when(recobrimentService.validatePeticio(anyString(), eq(peticio))).thenReturn(errors);

        mockMvc.perform(post("/recobriment/v2/serveis/SERVEI001/peticioAsincrona")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(peticio)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.error").value(true))
                .andExpect(jsonPath("$.missatge").value(containsString("errors en la validaci")));
    }

    @Test
    public void testPeticioAsincrona_ReturnsInternalServerErrorWhenExceptionOccurs() throws Exception {
        PeticioAsincrona peticio = PeticioAsincrona.builder().build();

        when(recobrimentService.validatePeticio(anyString(), eq(peticio))).thenThrow(new ServiceExecutionException("Error occurred"));

        mockMvc.perform(post("/recobriment/v2/serveis/SERVEI001/peticioAsincrona")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(peticio)))
                .andExpect(status().isInternalServerError());
    }


    // TESTS getResposta
    // /////////////////////////////////////////////////////////

    @Test
    public void testGetResposta_ReturnsOkWithResponse() throws Exception {
        PeticioRespostaAsincrona mockResposta = new PeticioRespostaAsincrona();
        mockResposta.setDadesComunes(DadesComunesResposta.builder().idPeticio("001").build());

        when(recobrimentService.getResposta("REQUEST001")).thenReturn(mockResposta);

        mockMvc.perform(get("/recobriment/v2/consultes/REQUEST001/resposta")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.error").value(false))
                .andExpect(jsonPath("$.dadesComunes.idPeticio").value("001"));
    }

    @Test
    public void testGetResposta_ReturnsNoContentWhenEmpty() throws Exception {
        when(recobrimentService.getResposta("REQUEST001")).thenReturn(null);

        mockMvc.perform(get("/recobriment/v2/consultes/REQUEST001/resposta")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
    }

    @Test
    public void testGetResposta_ReturnsNotFoundWhenConsultaNotFound() throws Exception {
        when(recobrimentService.getResposta("REQUEST001")).thenThrow(new ConsultaNotFoundException());

        mockMvc.perform(get("/recobriment/v2/consultes/REQUEST001/resposta")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testGetResposta_ReturnsInternalServerErrorWhenServiceException() throws Exception {
        when(recobrimentService.getResposta("REQUEST001")).thenThrow(new ServiceExecutionException("An error occurred"));

        mockMvc.perform(get("/recobriment/v2/consultes/REQUEST001/resposta")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());
    }


    // TESTS getJustificant
    // /////////////////////////////////////////////////////////

    @Test
    public void testGetJustificant_ReturnsOkWithValidResponse() throws Exception {
        ScspJustificante justificant = new ScspJustificante();
        justificant.setNom("Justificant");
        justificant.setContentType("application/pdf");
        justificant.setContingut(new byte[]{1, 2, 3, 4});

        when(recobrimentService.getJustificant("idPeticio", "idSolicitud")).thenReturn(justificant);

        mockMvc.perform(get("/recobriment/v2/consultes/idPeticio/solicitud/idSolicitud/justificant")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Justificant"))
                .andExpect(jsonPath("$.contentType").value("application/pdf"))
                .andExpect(jsonPath("$.contingut").exists());
    }

    @Test
    public void testGetJustificant_ReturnsNoContentWhenEmpty() throws Exception {
        when(recobrimentService.getJustificant("idPeticio", "idSolicitud")).thenReturn(null);

        mockMvc.perform(get("/recobriment/v2/consultes/idPeticio/solicitud/idSolicitud/justificant")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
    }

    @Test
    public void testGetJustificant_ReturnsNotFoundWhenConsultaNotFound() throws Exception {
        when(recobrimentService.getJustificant("idPeticio", "idSolicitud")).thenThrow(new ConsultaNotFoundException());

        mockMvc.perform(get("/recobriment/v2/consultes/idPeticio/solicitud/idSolicitud/justificant")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testGetJustificant_ReturnsInternalServerErrorWhenServiceException() throws Exception {
        when(recobrimentService.getJustificant("idPeticio", "idSolicitud")).thenThrow(new ServiceExecutionException("Error occurred"));

        mockMvc.perform(get("/recobriment/v2/consultes/idPeticio/solicitud/idSolicitud/justificant")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());
    }

    @Test
    public void testGetJustificant_ReturnsForbiddenWhenEjbAccessDenied() throws Exception {
        // El contenidor denega la crida a l'EJB quan l'usuari no té el rol PBL_WS
        when(recobrimentService.getJustificant("idPeticio", "idSolicitud")).thenThrow(new javax.ejb.EJBAccessException("WFLYEJB0364"));

        mockMvc.perform(get("/recobriment/v2/consultes/idPeticio/solicitud/idSolicitud/justificant")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    public void testGetJustificant_ReturnsForbiddenWhenEjbAccessDeniedEncapsulat() throws Exception {
        when(recobrimentService.getJustificant("idPeticio", "idSolicitud"))
                .thenThrow(new RuntimeException(new javax.ejb.EJBAccessException("WFLYEJB0364")));

        mockMvc.perform(get("/recobriment/v2/consultes/idPeticio/solicitud/idSolicitud/justificant")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }

    // TESTS getJustificantImprimible
    // /////////////////////////////////////////////////////////

    @Test
    public void testGetJustificantImprimible_ReturnsOkWithValidResponse() throws Exception {
        ScspJustificante justificant = new ScspJustificante();
        justificant.setNom("Justificant Imprimible");
        justificant.setContentType("application/pdf");
        justificant.setContingut(new byte[]{1, 2, 3, 4});

        when(recobrimentService.getJustificantImprimible("idPeticio", "idSolicitud")).thenReturn(justificant);

        mockMvc.perform(get("/recobriment/v2/consultes/idPeticio/solicitud/idSolicitud/justificantImprimible")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Justificant Imprimible"))
                .andExpect(jsonPath("$.contentType").value("application/pdf"))
                .andExpect(jsonPath("$.contingut").exists());
    }

    @Test
    public void testGetJustificantImprimible_ReturnsNoContentWhenEmpty() throws Exception {
        when(recobrimentService.getJustificantImprimible("idPeticio", "idSolicitud")).thenReturn(null);

        mockMvc.perform(get("/recobriment/v2/consultes/idPeticio/solicitud/idSolicitud/justificantImprimible")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
    }

    @Test
    public void testGetJustificantImprimible_ReturnsNotFoundWhenConsultaNotFound() throws Exception {
        when(recobrimentService.getJustificantImprimible("idPeticio", "idSolicitud"))
                .thenThrow(new ConsultaNotFoundException());

        mockMvc.perform(get("/recobriment/v2/consultes/idPeticio/solicitud/idSolicitud/justificantImprimible")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testGetJustificantImprimible_ReturnsInternalServerErrorWhenServiceException() throws Exception {
        when(recobrimentService.getJustificantImprimible("idPeticio", "idSolicitud"))
                .thenThrow(new ServiceExecutionException("Error occurred"));

        mockMvc.perform(get("/recobriment/v2/consultes/idPeticio/solicitud/idSolicitud/justificantImprimible")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());
    }


    // TESTS getJustificantCsv
    // /////////////////////////////////////////////////////////

    @Test
    public void testGetJustificantCsv_ReturnsOkWithValidCsv() throws Exception {
        String expectedCsv = "field1,field2\nvalue1,value2";
        when(recobrimentService.getJustificantCsv("idPeticio", "idSolicitud")).thenReturn(expectedCsv);

        mockMvc.perform(get("/recobriment/v2/consultes/idPeticio/solicitud/idSolicitud/justificantCsv")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(expectedCsv));
    }

    @Test
    public void testGetJustificantCsv_ReturnsNoContentWhenEmpty() throws Exception {
        when(recobrimentService.getJustificantCsv("idPeticio", "idSolicitud")).thenReturn(null);

        mockMvc.perform(get("/recobriment/v2/consultes/idPeticio/solicitud/idSolicitud/justificantCsv")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
    }

    @Test
    public void testGetJustificantCsv_ReturnsNotFoundWhenConsultaNotFound() throws Exception {
        when(recobrimentService.getJustificantCsv("idPeticio", "idSolicitud")).thenThrow(new ConsultaNotFoundException());

        mockMvc.perform(get("/recobriment/v2/consultes/idPeticio/solicitud/idSolicitud/justificantCsv")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testGetJustificantCsv_ReturnsInternalServerErrorWhenServiceException() throws Exception {
        when(recobrimentService.getJustificantCsv("idPeticio", "idSolicitud")).thenThrow(new ServiceExecutionException("Error occurred"));

        mockMvc.perform(get("/recobriment/v2/consultes/idPeticio/solicitud/idSolicitud/justificantCsv")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());
    }

    // TESTS getJustificantUuid
    // /////////////////////////////////////////////////////////

    @Test
    public void testGetJustificantUuid_ReturnsOkWithValidResponse() throws Exception {
        String expectedUuid = "123e4567-e89b-12d3-a456-426614174000";

        when(recobrimentService.getJustificantUuid("idPeticio", "idSolicitud")).thenReturn(expectedUuid);

        mockMvc.perform(get("/recobriment/v2/consultes/idPeticio/solicitud/idSolicitud/justificantUuid")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(expectedUuid));
    }

    @Test
    public void testGetJustificantUuid_ReturnsNoContentWhenEmpty() throws Exception {
        when(recobrimentService.getJustificantUuid("idPeticio", "idSolicitud")).thenReturn(null);

        mockMvc.perform(get("/recobriment/v2/consultes/idPeticio/solicitud/idSolicitud/justificantUuid")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
    }

    @Test
    public void testGetJustificantUuid_ReturnsNotFoundWhenConsultaNotFound() throws Exception {
        when(recobrimentService.getJustificantUuid("idPeticio", "idSolicitud")).thenThrow(new ConsultaNotFoundException());

        mockMvc.perform(get("/recobriment/v2/consultes/idPeticio/solicitud/idSolicitud/justificantUuid")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testGetJustificantUuid_ReturnsInternalServerErrorWhenServiceException() throws Exception {
        when(recobrimentService.getJustificantUuid("idPeticio", "idSolicitud")).thenThrow(new ServiceExecutionException("Error occurred"));

        mockMvc.perform(get("/recobriment/v2/consultes/idPeticio/solicitud/idSolicitud/justificantUuid")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());
    }

}