package es.caib.pinbal.logic.service;

import es.caib.pinbal.logic.helper.ConfigHelper;
import es.caib.pinbal.logic.helper.RecobrimentHelper;
import es.caib.pinbal.logic.intf.dto.ConsultaDto;
import es.caib.pinbal.logic.intf.dto.JustificantDto;
import es.caib.pinbal.logic.intf.dto.LimitConsultaRecobrimentDto;
import es.caib.pinbal.logic.intf.dto.RespostaAtributsDto;
import es.caib.pinbal.logic.intf.service.ConsultaService;
import es.caib.pinbal.logic.intf.service.HistoricConsultaService;
import es.caib.pinbal.logic.intf.service.LimitConsultaRecobrimentService;
import es.caib.pinbal.persist.entity.Consulta;
import es.caib.pinbal.persist.entity.HistoricConsulta;
import es.caib.pinbal.persist.entity.Usuari;
import es.caib.pinbal.persist.repository.ConsultaRepository;
import es.caib.pinbal.persist.repository.HistoricConsultaRepository;
import es.caib.pinbal.persist.repository.UsuariRepository;
import es.caib.pinbal.scsp.ScspHelper;
import es.scsp.bean.common.confirmacion.ConfirmacionPeticion;
import es.scsp.bean.common.peticion.Atributos;
import es.scsp.bean.common.peticion.Consentimiento;
import es.scsp.bean.common.peticion.DatosGenericos;
import es.scsp.bean.common.peticion.Emisor;
import es.scsp.bean.common.peticion.Funcionario;
import es.scsp.bean.common.peticion.Peticion;
import es.scsp.bean.common.peticion.Procedimiento;
import es.scsp.bean.common.peticion.Solicitante;
import es.scsp.bean.common.peticion.SolicitudTransmision;
import es.scsp.bean.common.peticion.Solicitudes;
import es.scsp.bean.common.peticion.TipoDocumentacion;
import es.scsp.bean.common.peticion.Titular;
import es.scsp.bean.common.peticion.Transmision;
import es.scsp.bean.common.respuesta.Respuesta;
import es.scsp.common.exceptions.ScspException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.MockedStatic;
import org.mockito.stubbing.Answer;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class RecobrimentHelperTest {

    @Mock
    private ConsultaRepository consultaRepository;
    @Mock
    private HistoricConsultaRepository historicConsultaRepository;

    @Mock
    private ConsultaService consultaService;
    @Mock
    private HistoricConsultaService historicConsultaService;
    @Mock
    private ConfigHelper configHelper;
    @Mock
    private UsuariRepository usuariRepository;
    @Mock
    private LimitConsultaRecobrimentService limitConsultaRecobrimentService;

    @InjectMocks
    RecobrimentHelper recobrimentHelper;

    private Peticion peticio;

    @BeforeEach
    public void setUp() {
        peticio = new Peticion();

        // Funcionari
        Funcionario funcionari = new Funcionario();
        funcionari.setNombreCompletoFuncionario("Nom Complet Funcionari");
        funcionari.setNifFuncionario("57610215E");
        funcionari.setSeudonimoEmpleadoPublico("Funcionari");

        // Procediment
        Procedimiento procediment = new Procedimiento();
        procediment.setNombreProcedimiento("Procediment");
        procediment.setCodProcedimiento("COD_PROC");
        procediment.setAutomatizado("No");
        procediment.setClaseTramite(0);

        // Solicitant
        Solicitante solicitant = new Solicitante();
        solicitant.setIdentificadorSolicitante("32549495X");
        solicitant.setNombreSolicitante("Nom Sol.licitant");
        solicitant.setFinalidad("Finalitat");
        solicitant.setConsentimiento(Consentimiento.SI);
        solicitant.setFuncionario(funcionari);
        solicitant.setUnidadTramitadora("Unitat tramitadora");
        solicitant.setCodigoUnidadTramitadora("UT");
        solicitant.setProcedimiento(procediment);

        // Atributs
        Atributos atributs = new Atributos();
        atributs.setIdPeticion("000000001");
        atributs.setNumElementos(1);
        atributs.setTimeStamp(String.valueOf(System.currentTimeMillis()));
        atributs.setCodigoCertificado("COD_CER");
        peticio.setAtributos(atributs);

        Solicitudes solicituds = new Solicitudes();
        ArrayList<SolicitudTransmision> solicitudsTransmissio = new ArrayList<>();

        // Emisor
        Emisor emisor = new Emisor();
        emisor.setNifEmisor("87284566A");
        emisor.setNombreEmisor("Nom emisor");

        // Titular
        Titular titular = new Titular();
        titular.setTipoDocumentacion(TipoDocumentacion.DNI);
        titular.setDocumentacion("95394317T");
        titular.setNombre("Nom Complet Titular");
        titular.setNombre("Nom");
        titular.setApellido1("Complet");
        titular.setApellido2("Titular");

        // Transmissio
        Transmision transmissio = new Transmision();
        transmissio.setCodigoCertificado("COD_CER");
        transmissio.setIdSolicitud("000000001");
        transmissio.setIdTransmision("000001");
        transmissio.setFechaGeneracion(new Date().toString());

        // Datos Genericos
        DatosGenericos datosGenericos = new DatosGenericos();
        datosGenericos.setEmisor(emisor);
        datosGenericos.setSolicitante(solicitant);
        datosGenericos.setTitular(titular);
        datosGenericos.setTransmision(transmissio);

        SolicitudTransmision solicitudTransmisio = new SolicitudTransmision();
        solicitudTransmisio.setDatosGenericos(datosGenericos);
        solicitudTransmisio.setDatosEspecificos(null);

        solicitudsTransmissio.add(solicitudTransmisio);
        solicituds.getSolicitudTransmision().addAll(solicitudsTransmissio);
        peticio.setSolicitudes(solicituds);
    }

    private static final String MSG_ERROR_PETICIO_NULL = "No s'ha trobat l'element peticion";
    private static final String MSG_ERROR_ATRIBUTS_NULL = "No s'ha trobat l'element peticion.atributos";
    private static final String MSG_ERROR_COD_CER_NULL = "No s'ha trobat l'element peticion.atributos.codigoCertificado";
    private static final String MSG_ERROR_SOLICITUD_NULL = "No s'ha trobat l'element peticion.solicitudes";
    private static final String MSG_ERROR_SOL_TRANS_NULL = "No s'ha trobat cap element peticion.solicitudes.solicitudTransmision";
    private static final String MSG_ERROR_MAX_SOLICITUDS = "S'ha excedit el màxim nombre de sol·licituds permeses en la petició (màxim=1)";
    private static final String MSG_ERROR_GENERIQUES_NULL = "No s'ha trobat l'element peticion.solicitudes.solicitudTransmision.datosGenericos (solicitudIndex=0)";
    private static final String MSG_ERROR_TRANS_NULL = "No s'ha trobat l'element peticion.solicitudes.solicitudTransmision.datosGenericos.transmision (solicitudIndex=0)";
    private static final String MSG_ERROR_ID_SOL_NULL = "No s'ha trobat l'element peticion.solicitudes.solicitudTransmision.datosGenericos.transmision.idSolicitud (solicitudIndex=0)";
    private static final String MSG_ERROR_ID_SOL_EMPTY = "L'element peticion.solicitudes.solicitudTransmision.datosGenericos.transmision.idSolicitud (solicitudIndex=0) no pot ser buit";
    private static final String MSG_ERROR_ID_SOL_SIZE = "Camp massa llarg. L'element peticion.solicitudes.solicitudTransmision.datosGenericos.transmision.idSolicitud (solicitudIndex=0) no pot superar els 64 caràcters";
    private static final String MSG_ERROR_SOLICITANT_NULL = "No s'ha trobat l'element peticion.solicitudes.solicitudTransmision.datosGenericos.solicitante (solicitudIndex=0)";
    private static final String MSG_ERROR_ID_SOLIC_NULL = "No s'ha trobat l'element peticion.solicitudes.solicitudTransmision.datosGenericos.solicitante.identificadorSolicitante (solicitudIndex=0)";
    private static final String MSG_ERROR_FINALITAT_NULL = "No s'ha trobat l'element peticion.solicitudes.solicitudTransmision.datosGenericos.solicitante.finalidad (solicitudIndex=0)";
    private static final String MSG_ERROR_FINALITAT_EMPTY = "L'element peticion.solicitudes.solicitudTransmision.datosGenericos.solicitante.finalidad (solicitudIndex=0) no pot ser buit";
    private static final String MSG_ERROR_FINALITAT_SIZE = "Camp massa llarg. L'element peticion.solicitudes.solicitudTransmision.datosGenericos.solicitante.finalidad (solicitudIndex=0) no pot superar els 250 caràcters";
    private static final String MSG_ERROR_CONSENT_NULL = "No s'ha trobat l'element peticion.solicitudes.solicitudTransmision.datosGenericos.solicitante.consentimiento (solicitudIndex=0)";
    private static final String MSG_ERROR_UNITAT_NULL = "No s'ha trobat l'element peticion.solicitudes.solicitudTransmision.datosGenericos.solicitante.unidadTramitadora (solicitudIndex=0)";
    private static final String MSG_ERROR_UNITAT_EMPTY = "L'element peticion.solicitudes.solicitudTransmision.datosGenericos.solicitante.unidadTramitadora (solicitudIndex=0) no pot ser buit";
    private static final String MSG_ERROR_UNITAT_SIZE = "Camp massa llarg. L'element peticion.solicitudes.solicitudTransmision.datosGenericos.solicitante.unidadTramitadora (solicitudIndex=0) no pot superar els 250 caràcters";
    private static final String MSG_ERROR_ID_EXP_SIZE = "Camp massa llarg. L'element peticion.solicitudes.solicitudTransmision.datosGenericos.solicitante.idExpediente (solicitudIndex=0) no pot superar els 25 caràcters";
    private static final String MSG_ERROR_PROC_NULL = "No s'ha trobat l'element peticion.solicitudes.solicitudTransmision.datosGenericos.solicitante.procedimiento (solicitudIndex=0)";
    private static final String MSG_ERROR_COD_PROC_NULL = "No s'ha trobat l'element peticion.solicitudes.solicitudTransmision.datosGenericos.solicitante.procedimiento.codProcedimiento (solicitudIndex=0)";
    private static final String MSG_ERROR_COD_PROC_EMPTY = "L'element peticion.solicitudes.solicitudTransmision.datosGenericos.solicitante.procedimiento.codProcedimiento (solicitudIndex=0) no pot ser buit";
    private static final String MSG_ERROR_FUNC_NULL = "No s'ha trobat l'element peticion.solicitudes.solicitudTransmision.datosGenericos.solicitante.funcionario (solicitudIndex=0)";
    private static final String MSG_ERROR_NIF_FUNC_NULL = "No s'ha trobat l'element peticion.solicitudes.solicitudTransmision.datosGenericos.solicitante.funcionario.nifFuncionario (solicitudIndex=0)";
    private static final String MSG_ERROR_NIF_FUNC_EMPTY = "L'element peticion.solicitudes.solicitudTransmision.datosGenericos.solicitante.funcionario.nifFuncionario (solicitudIndex=0) no pot ser buit";
    private static final String MSG_ERROR_NIF_FUNC_SIZE = "Camp massa llarg. L'element peticion.solicitudes.solicitudTransmision.datosGenericos.solicitante.funcionario.nifFuncionario (solicitudIndex=0) no pot superar els 10 caràcters";
    private static final String MSG_ERROR_NOM_FUNC_NULL = "No s'ha trobat l'element peticion.solicitudes.solicitudTransmision.datosGenericos.solicitante.funcionario.nombreCompletoFuncionario (solicitudIndex=0)";
    private static final String MSG_ERROR_NOM_FUNC_EMPTY = "L'element peticion.solicitudes.solicitudTransmision.datosGenericos.solicitante.funcionario.nombreCompletoFuncionario (solicitudIndex=0) no pot ser buit";
    private static final String MSG_ERROR_NOM_FUNC_SIZE = "Camp massa llarg. L'element peticion.solicitudes.solicitudTransmision.datosGenericos.solicitante.funcionario.nombreCompletoFuncionario (solicitudIndex=0) no pot superar els 122 caràcters";
    private static final String MSG_ERROR_DOCUM_SIZE = "Camp massa llarg. L'element peticion.solicitudes.solicitudTransmision.datosGenericos.titular.documentacion (solicitudIndex=0) no pot superar els 14 caràcters";
    private static final String MSG_ERROR_TIP_DOC_NULL = "No s'ha trobat l'element peticion.solicitudes.solicitudTransmision.datosGenericos.titular.tipoDocumentacion (solicitudIndex=0)";
    private static final String MSG_ERROR_TIT_NOM_SIZE = "Camp massa llarg. L'element peticion.solicitudes.solicitudTransmision.datosGenericos.titular.nombre (solicitudIndex=0) no pot superar els 40 caràcters";
    private static final String MSG_ERROR_TIT_LLIN1_SIZE = "Camp massa llarg. L'element peticion.solicitudes.solicitudTransmision.datosGenericos.titular.apellido1 (solicitudIndex=0) no pot superar els 40 caràcters";
    private static final String MSG_ERROR_TIT_LLIN2_SIZE = "Camp massa llarg. L'element peticion.solicitudes.solicitudTransmision.datosGenericos.titular.apellido2 (solicitudIndex=0) no pot superar els 40 caràcters";
    private static final String MSG_ERROR_TIT_COMP_SIZE = "Camp massa llarg. L'element peticion.solicitudes.solicitudTransmision.datosGenericos.titular.nombreCompleto (solicitudIndex=0) no pot superar els 122 caràcters";
    private static final String MSG_ERROR_SOL_TRANS_TYPE = "L'element peticion.solicitudes.solicitudTransmision.datosEspecificos (solicitudIndex=0) no és del tipus org.w3c.dom.Element";

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorPeticioNull() {
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(null, 1));
        assertTrue(ex.getMessage().contains(MSG_ERROR_PETICIO_NULL));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorAtributsNull() {
        peticio.setAtributos(null);
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 1));
        assertTrue(ex.getMessage().contains(MSG_ERROR_ATRIBUTS_NULL));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorCodiCertificatNull() {
        peticio.getAtributos().setCodigoCertificado(null);
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 1));
        assertTrue(ex.getMessage().contains(MSG_ERROR_COD_CER_NULL));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorSolicitudsNull() {
        peticio.setSolicitudes(null);
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 1));
        assertTrue(ex.getMessage().contains(MSG_ERROR_SOLICITUD_NULL));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorSolicitudsTransmissioNull() {
        peticio.setSolicitudes(new Solicitudes() {
            @Override
            public java.util.List<SolicitudTransmision> getSolicitudTransmision() {
                return null;
            }
        });
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 1));
        assertTrue(ex.getMessage().contains(MSG_ERROR_SOL_TRANS_NULL));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorNombreMàximSolicituds() {
        peticio.getSolicitudes().getSolicitudTransmision().add(new SolicitudTransmision());
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 1));
        assertTrue(ex.getMessage().contains(MSG_ERROR_MAX_SOLICITUDS));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorDadesGeneriquesNull() {
        peticio.getSolicitudes().getSolicitudTransmision().get(0).setDatosGenericos(null);
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 1));
        assertTrue(ex.getMessage().contains(MSG_ERROR_GENERIQUES_NULL));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorDadesTransmissioNull() {
        peticio.getSolicitudes().getSolicitudTransmision().get(0).getDatosGenericos().setTransmision(null);
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 10));
        assertTrue(ex.getMessage().contains(MSG_ERROR_TRANS_NULL));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorIdSolicitudNull() {
        peticio.getSolicitudes().getSolicitudTransmision().get(0).getDatosGenericos().getTransmision().setIdSolicitud(null);
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 10));
        assertTrue(ex.getMessage().contains(MSG_ERROR_ID_SOL_NULL));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorIdSolicitudBuit() {
        peticio.getSolicitudes().getSolicitudTransmision().get(0).getDatosGenericos().getTransmision().setIdSolicitud("");
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 10));
        assertTrue(ex.getMessage().contains(MSG_ERROR_ID_SOL_EMPTY));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorIdSolicitudSize() {
        peticio.getSolicitudes().getSolicitudTransmision().get(0).getDatosGenericos().getTransmision().setIdSolicitud("11111111111111111111111111111111111111111111111111111111111111111111111111111111");
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 10));
        assertTrue(ex.getMessage().contains(MSG_ERROR_ID_SOL_SIZE));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorSolicitantNull() {
        peticio.getSolicitudes().getSolicitudTransmision().get(0).getDatosGenericos().setSolicitante(null);
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 1));
        assertTrue(ex.getMessage().contains(MSG_ERROR_SOLICITANT_NULL));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorIdSolicitantNull() {
        peticio.getSolicitudes().getSolicitudTransmision().get(0).getDatosGenericos().getSolicitante().setIdentificadorSolicitante(null);
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 1));
        assertTrue(ex.getMessage().contains(MSG_ERROR_ID_SOLIC_NULL));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorFinalitatNull() {
        peticio.getSolicitudes().getSolicitudTransmision().get(0).getDatosGenericos().getSolicitante().setFinalidad(null);
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 1));
        assertTrue(ex.getMessage().contains(MSG_ERROR_FINALITAT_NULL));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorFinalitatBuit() {
        peticio.getSolicitudes().getSolicitudTransmision().get(0).getDatosGenericos().getSolicitante().setFinalidad("");
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 1));
        assertTrue(ex.getMessage().contains(MSG_ERROR_FINALITAT_EMPTY));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorFinalitatSize() {
        peticio.getSolicitudes().getSolicitudTransmision().get(0).getDatosGenericos().getSolicitante().setFinalidad("11111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111");
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 1));
        assertTrue(ex.getMessage().contains(MSG_ERROR_FINALITAT_SIZE));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorConsentimentNull() {
        peticio.getSolicitudes().getSolicitudTransmision().get(0).getDatosGenericos().getSolicitante().setConsentimiento(null);
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 1));
        assertTrue(ex.getMessage().contains(MSG_ERROR_CONSENT_NULL));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorUnitatNull() {
        peticio.getSolicitudes().getSolicitudTransmision().get(0).getDatosGenericos().getSolicitante().setUnidadTramitadora(null);
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 1));
        assertTrue(ex.getMessage().contains(MSG_ERROR_UNITAT_NULL));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorUnitatBuid() {
        peticio.getSolicitudes().getSolicitudTransmision().get(0).getDatosGenericos().getSolicitante().setUnidadTramitadora("");
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 1));
        assertTrue(ex.getMessage().contains(MSG_ERROR_UNITAT_EMPTY));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorUnitatSize() {
        peticio.getSolicitudes().getSolicitudTransmision().get(0).getDatosGenericos().getSolicitante().setUnidadTramitadora("11111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111");
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 1));
        assertTrue(ex.getMessage().contains(MSG_ERROR_UNITAT_SIZE));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorIdExpedientSize() {
        peticio.getSolicitudes().getSolicitudTransmision().get(0).getDatosGenericos().getSolicitante().setIdExpediente("11111111111111111111111111111111111111111111111111111111111111111111111111111111");
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 1));
        assertTrue(ex.getMessage().contains(MSG_ERROR_ID_EXP_SIZE));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorProcedimentNull() {
        peticio.getSolicitudes().getSolicitudTransmision().get(0).getDatosGenericos().getSolicitante().setProcedimiento(null);
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 1));
        assertTrue(ex.getMessage().contains(MSG_ERROR_PROC_NULL));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorCodiProcedimentNull() {
        peticio.getSolicitudes().getSolicitudTransmision().get(0).getDatosGenericos().getSolicitante().getProcedimiento().setCodProcedimiento(null);
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 1));
        assertTrue(ex.getMessage().contains(MSG_ERROR_COD_PROC_NULL));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorCodiProcedimentBuit() {
        peticio.getSolicitudes().getSolicitudTransmision().get(0).getDatosGenericos().getSolicitante().getProcedimiento().setCodProcedimiento("");
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 1));
        assertTrue(ex.getMessage().contains(MSG_ERROR_COD_PROC_EMPTY));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorFuncionariNull() {
        peticio.getSolicitudes().getSolicitudTransmision().get(0).getDatosGenericos().getSolicitante().setFuncionario(null);
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 1));
        assertTrue(ex.getMessage().contains(MSG_ERROR_FUNC_NULL));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorNifFuncionariNull() {
        peticio.getSolicitudes().getSolicitudTransmision().get(0).getDatosGenericos().getSolicitante().getFuncionario().setNifFuncionario(null);
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 1));
        assertTrue(ex.getMessage().contains(MSG_ERROR_NIF_FUNC_NULL));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorNifFuncionariBuit() {
        peticio.getSolicitudes().getSolicitudTransmision().get(0).getDatosGenericos().getSolicitante().getFuncionario().setNifFuncionario("");
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 1));
        assertTrue(ex.getMessage().contains(MSG_ERROR_NIF_FUNC_EMPTY));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorNitFuncionariSize() {
        peticio.getSolicitudes().getSolicitudTransmision().get(0).getDatosGenericos().getSolicitante().getFuncionario().setNifFuncionario("11111111111111111111111111111111111111111111111111111111111111111111111111111111");
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 1));
        assertTrue(ex.getMessage().contains(MSG_ERROR_NIF_FUNC_SIZE));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorNomCompletFuncionariNull() {
        peticio.getSolicitudes().getSolicitudTransmision().get(0).getDatosGenericos().getSolicitante().getFuncionario().setNombreCompletoFuncionario(null);
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 1));
        assertTrue(ex.getMessage().contains(MSG_ERROR_NOM_FUNC_NULL));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorNomCompletFuncionariBuit() {
        peticio.getSolicitudes().getSolicitudTransmision().get(0).getDatosGenericos().getSolicitante().getFuncionario().setNombreCompletoFuncionario("");
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 1));
        assertTrue(ex.getMessage().contains(MSG_ERROR_NOM_FUNC_EMPTY));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorNomCompletFuncionariSize() {
        peticio.getSolicitudes().getSolicitudTransmision().get(0).getDatosGenericos().getSolicitante().getFuncionario().setNombreCompletoFuncionario("1111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111");
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 1));
        assertTrue(ex.getMessage().contains(MSG_ERROR_NOM_FUNC_SIZE));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorDocumentTitularSize() {
        peticio.getSolicitudes().getSolicitudTransmision().get(0).getDatosGenericos().getTitular().setDocumentacion("11111111111111111111111111111111111111111111111111111111111111111111111111111111");
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 1));
        assertTrue(ex.getMessage().contains(MSG_ERROR_DOCUM_SIZE));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorTipusDocumentTitularNull() {
        peticio.getSolicitudes().getSolicitudTransmision().get(0).getDatosGenericos().getTitular().setTipoDocumentacion(null);
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 1));
        assertTrue(ex.getMessage().contains(MSG_ERROR_TIP_DOC_NULL));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorNomTitularSize() {
        peticio.getSolicitudes().getSolicitudTransmision().get(0).getDatosGenericos().getTitular().setNombre("11111111111111111111111111111111111111111111111111111111111111111111111111111111");
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 1));
        assertTrue(ex.getMessage().contains(MSG_ERROR_TIT_NOM_SIZE));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorLlinatge1titularSize() {
        peticio.getSolicitudes().getSolicitudTransmision().get(0).getDatosGenericos().getTitular().setApellido1("11111111111111111111111111111111111111111111111111111111111111111111111111111111");
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 1));
        assertTrue(ex.getMessage().contains(MSG_ERROR_TIT_LLIN1_SIZE));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorLlinatge2TitularSize() {
        peticio.getSolicitudes().getSolicitudTransmision().get(0).getDatosGenericos().getTitular().setApellido2("11111111111111111111111111111111111111111111111111111111111111111111111111111111");
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 1));
        assertTrue(ex.getMessage().contains(MSG_ERROR_TIT_LLIN2_SIZE));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorNomCompletTitularSize() {
        peticio.getSolicitudes().getSolicitudTransmision().get(0).getDatosGenericos().getTitular().setNombreCompleto("1111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111111");
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 1));
        assertTrue(ex.getMessage().contains(MSG_ERROR_TIT_COMP_SIZE));
    }

    @Test
    public void whenValidarIObtenirSolicitudsThenErrorDatosEspecificsTipus() {
        peticio.getSolicitudes().getSolicitudTransmision().get(0).setDatosEspecificos("aaa");
        ScspException ex = assertThrows(ScspException.class, () ->
                recobrimentHelper.validarIObtenirSolicituds(peticio, 1));
        assertTrue(ex.getMessage().contains(MSG_ERROR_SOL_TRANS_TYPE));
    }


    // TESTS peticionSincrona
    // /////////////////////////////////////////////////////////

	private void whenCheckLimitConsultesRecobreiment() {
		// Simular autenticació
		Authentication authentication = mock(Authentication.class);
		when(authentication.getName()).thenReturn("USERNAME");

		SecurityContext securityContext = mock(SecurityContext.class);
		when(securityContext.getAuthentication()).thenReturn(authentication);

		// Establir el SecurityContext simulat a SecurityContextHolder
		SecurityContextHolder.setContext(securityContext);
		when(SecurityContextHolder.getContext().getAuthentication().getName()).thenReturn("USERNAME");

		when(configHelper.getConfig(any(), any())).thenAnswer(i -> i.getArgument(1));
		Map<String, Integer> map = new HashMap<>(); map.put("minut", 0); map.put("dia", 0);
		when(consultaService.countConsultaRecobrimentFromUser(any())).thenReturn(map);
	}

    @Test
    public void whenPeticionSincronaOk_thenRetornaRespuesta() throws Exception {
        when(consultaService.isOptimitzarTransaccionsNovaConsulta()).thenReturn(false);
        ConsultaDto consultaDto = new ConsultaDto();
        consultaDto.setEstat(ConsultaDto.EstatTipus.Tramitada.name());
        consultaDto.setScspPeticionId("PETICIO_OK");
        when(consultaService.novaConsultaRecobriment(eq("COD_CER"), any())).thenReturn(consultaDto);

		this.whenCheckLimitConsultesRecobreiment();

        Respuesta respostaEsperada = new Respuesta();
        ScspHelper scspHelperMock = mock(ScspHelper.class);
        when(scspHelperMock.recuperarRespuestaScsp("PETICIO_OK")).thenReturn(respostaEsperada);
        ReflectionTestUtils.setField(recobrimentHelper, "scspHelper", scspHelperMock);

        Respuesta resultat = recobrimentHelper.peticionSincrona(peticio, true);

        assertEquals(respostaEsperada, resultat);
    }

    @Test
    public void whenPeticionSincronaAmbErrorAmbCodi_thenLlençaScspExceptionAmbCodi() throws Exception {
        when(consultaService.isOptimitzarTransaccionsNovaConsulta()).thenReturn(false);
        ConsultaDto consultaDto = new ConsultaDto();
        consultaDto.setEstat(ConsultaDto.EstatTipus.Error.name());
        consultaDto.setScspPeticionId("PETICIO_ERROR");
        consultaDto.setRespostaEstadoCodigo("0100");
        consultaDto.setRespostaEstadoError("Error SCSP");
        when(consultaService.novaConsultaRecobriment(eq("COD_CER"), any())).thenReturn(consultaDto);

		this.whenCheckLimitConsultesRecobreiment();

        ScspException ex = assertThrows(ScspException.class, () -> recobrimentHelper.peticionSincrona(peticio, true));

        assertEquals("0100", ex.getScspCode());
        assertEquals("Error SCSP", ex.getMessage());
    }

    @Test
    public void whenPeticionSincronaAmbErrorSenseCodi_thenLlençaScspException0227() throws Exception {
        when(consultaService.isOptimitzarTransaccionsNovaConsulta()).thenReturn(false);
        ConsultaDto consultaDto = new ConsultaDto();
        consultaDto.setEstat(ConsultaDto.EstatTipus.Error.name());
        consultaDto.setScspPeticionId("PETICIO_ERROR2");
        consultaDto.setError("Error sense codi");
        when(consultaService.novaConsultaRecobriment(eq("COD_CER"), any())).thenReturn(consultaDto);

		this.whenCheckLimitConsultesRecobreiment();

        ScspException ex = assertThrows(ScspException.class, () -> recobrimentHelper.peticionSincrona(peticio, true));

        assertEquals("0227", ex.getScspCode());
        assertEquals("Error sense codi", ex.getMessage());
    }

    @Test
    public void whenPeticionSincronaExcedeixLimit_thenLlançaExcepcio() throws Exception {

		this.whenCheckLimitConsultesRecobreiment();

		Map<String, Integer> map = new HashMap<>(); map.put("minut", 99); map.put("dia", 99);
		when(consultaService.countConsultaRecobrimentFromUser(any())).thenReturn(map);

        ScspException ex = assertThrows(ScspException.class, () -> recobrimentHelper.peticionSincrona(peticio, true));

        assertEquals(RecobrimentHelper.ERROR_CODE_LIMIT_SUPERAT, ex.getScspCode());
        assertEquals("0429", ex.getScspCode());
        assertTrue(ex.getMessage().contains("S'ha superat el nombre màxim d'enviaments per minut"));
    }


    // TESTS límits de consultes (checkLimitConsultesRecobreiment)
    // /////////////////////////////////////////////////////////

    // Setmana del 14 (dilluns) al 20 (diumenge) de desembre de 2026
    private static final LocalDate DILLUNS = LocalDate.of(2026, 12, 14);
    private static final LocalDate DISSABTE = DILLUNS.plusDays(5);
    private static final LocalDate DIUMENGE = DILLUNS.plusDays(6);

    private static LimitConsultaRecobrimentDto limits(Integer minutLaboral, Integer minutNoLaboral, Integer diaLaboral, Integer diaNoLaboral) {
        LimitConsultaRecobrimentDto limit = new LimitConsultaRecobrimentDto();
        limit.setLimitMinutLaboral(minutLaboral);
        limit.setLimitMinutNoLaboral(minutNoLaboral);
        limit.setLimitDiaLaboral(diaLaboral);
        limit.setLimitDiaNoLaboral(diaNoLaboral);
        return limit;
    }

    /**
     * Prepara el context de checkLimitConsultesRecobreiment: usuari autenticat, horari laboral
     * (null = el valor per defecte del codi), límits de l'usuari i consultes ja fetes.
     */
    private void configuraLimits(String horariLaboral, LimitConsultaRecobrimentDto limitUsuari, int consultesMinut, int consultesDia) {
        Authentication authentication = mock(Authentication.class);
        when(authentication.getName()).thenReturn("USERNAME");
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        when(configHelper.getConfig(any(), any())).thenAnswer(i ->
                horariLaboral != null && "es.caib.pinbal.horari.laboral".equals(i.getArgument(0))
                        ? horariLaboral
                        : i.getArgument(1));
        when(limitConsultaRecobrimentService.findByUsuariCodi("USERNAME")).thenReturn(limitUsuari);
        Map<String, Integer> count = new HashMap<>();
        count.put("minut", consultesMinut);
        count.put("dia", consultesDia);
        when(consultaService.countConsultaRecobrimentFromUser("USERNAME")).thenReturn(count);
    }

    /** Simula la resta de la petició síncrona per als casos en què no se supera cap límit. */
    private void preparaPeticioOk() throws Exception {
        when(consultaService.isOptimitzarTransaccionsNovaConsulta()).thenReturn(false);
        ConsultaDto consultaDto = new ConsultaDto();
        consultaDto.setEstat(ConsultaDto.EstatTipus.Tramitada.name());
        consultaDto.setScspPeticionId("PETICIO_OK");
        when(consultaService.novaConsultaRecobriment(eq("COD_CER"), any())).thenReturn(consultaDto);
        ScspHelper scspHelperMock = mock(ScspHelper.class);
        when(scspHelperMock.recuperarRespuestaScsp("PETICIO_OK")).thenReturn(new Respuesta());
        ReflectionTestUtils.setField(recobrimentHelper, "scspHelper", scspHelperMock);
    }

    /** Executa una petició síncrona amb el rellotge fixat al moment indicat i retorna l'excepció, si n'hi ha. */
    private ScspException peticioSincronaA(LocalDateTime moment) {
        // Només s'intercepta now() sense arguments; la resta de mètodes estàtics són els reals
        try (MockedStatic<LocalDateTime> localDateTime = mockStatic(LocalDateTime.class, nowRetorna(moment));
             MockedStatic<LocalDate> localDate = mockStatic(LocalDate.class, nowRetorna(moment.toLocalDate()))) {
            recobrimentHelper.peticionSincrona(peticio, true);
            return null;
        } catch (ScspException ex) {
            return ex;
        }
    }

    private static Answer<Object> nowRetorna(Object moment) {
        return invocacio -> "now".equals(invocacio.getMethod().getName()) && invocacio.getArguments().length == 0
                ? moment
                : invocacio.callRealMethod();
    }

    private static void assertLimitSuperat(ScspException ex, String detall) {
        assertNotNull(ex, "S'esperava que se superàs el límit " + detall);
        assertEquals(RecobrimentHelper.ERROR_CODE_LIMIT_SUPERAT, ex.getScspCode());
        assertTrue(ex.getMessage().contains(detall), "Missatge inesperat: " + ex.getMessage());
    }

    // Límit per minut: depèn de si el moment actual és dins l'horari laboral

    @ParameterizedTest
    @ValueSource(strings = {"07:00:00", "10:30:15", "15:59:59"})
    public void whenDillunsDinsHorariLaboral_thenAplicaLimitMinutLaboral(String hora) {
        configuraLimits(null, limits(4, 8, 8000, 10000), 4, 0);

        assertLimitSuperat(peticioSincronaA(DILLUNS.atTime(LocalTime.parse(hora))), "per minut (4)");
    }

    @ParameterizedTest
    @ValueSource(strings = {"00:00:00", "06:59:59", "16:00:00", "22:15:30"})
    public void whenDillunsForaHorariLaboral_thenAplicaLimitMinutNoLaboral(String hora) throws Exception {
        configuraLimits(null, limits(4, 8, 8000, 10000), 4, 0);
        preparaPeticioOk();

        assertNull(peticioSincronaA(DILLUNS.atTime(LocalTime.parse(hora))));
    }

    @Test
    public void whenForaHorariLaboralISuperaLimitNoLaboral_thenLlançaExcepcio() {
        configuraLimits(null, limits(4, 8, 8000, 10000), 8, 0);

        assertLimitSuperat(peticioSincronaA(DILLUNS.atTime(16, 0)), "per minut (8)");
    }

    @Test
    public void whenDissabteEnHoraLaboral_thenAplicaLimitMinutNoLaboral() throws Exception {
        configuraLimits(null, limits(4, 8, 8000, 10000), 4, 0);
        preparaPeticioOk();

        assertNull(peticioSincronaA(DISSABTE.atTime(10, 0)));
    }

    // Límit per dia: depèn de si el dia d'avui té alguna hora dins l'horari laboral

    @ParameterizedTest
    @EnumSource(value = DayOfWeek.class, names = {"MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY"})
    public void whenDiaDeDillunsADivendres_thenAplicaLimitDiaLaboral(DayOfWeek diaSetmana) {
        configuraLimits(null, limits(4, 8, 8000, 10000), 0, 8000);

        assertLimitSuperat(peticioSincronaA(DILLUNS.plusDays(diaSetmana.ordinal()).atTime(10, 0)), "per dia (8000)");
    }

    @ParameterizedTest
    @ValueSource(strings = {"00:00:00", "06:59:59", "22:00:00", "23:59:59"})
    public void whenDiaLaborableForaHorari_thenAplicaLimitDiaLaboral(String hora) {
        configuraLimits(null, limits(4, 8, 8000, 10000), 0, 8000);

        assertLimitSuperat(peticioSincronaA(DILLUNS.atTime(LocalTime.parse(hora))), "per dia (8000)");
    }

    @ParameterizedTest
    @EnumSource(value = DayOfWeek.class, names = {"SATURDAY", "SUNDAY"})
    public void whenCapDeSetmanaSotaLimitNoLaboral_thenNoLlançaExcepcio(DayOfWeek diaSetmana) throws Exception {
        configuraLimits(null, limits(4, 8, 8000, 10000), 0, 9999);
        preparaPeticioOk();

        assertNull(peticioSincronaA(DILLUNS.plusDays(diaSetmana.ordinal()).atTime(10, 0)));
    }

    @ParameterizedTest
    @EnumSource(value = DayOfWeek.class, names = {"SATURDAY", "SUNDAY"})
    public void whenCapDeSetmanaSuperaLimitNoLaboral_thenLlançaExcepcio(DayOfWeek diaSetmana) {
        configuraLimits(null, limits(4, 8, 8000, 10000), 0, 10000);

        assertLimitSuperat(peticioSincronaA(DILLUNS.plusDays(diaSetmana.ordinal()).atTime(10, 0)), "per dia (10000)");
    }

    @Test
    public void whenHorariLaboralInclouDissabte_thenDissabteEsLaborableIDiumengeNo() throws Exception {
        String horari = "* * 8-14 * * MON-SAT";
        configuraLimits(horari, limits(4, 8, 8000, 10000), 0, 8000);
        assertLimitSuperat(peticioSincronaA(DISSABTE.atTime(10, 0)), "per dia (8000)");

        preparaPeticioOk();
        assertNull(peticioSincronaA(DIUMENGE.atTime(10, 0)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"* * 0 * * MON-FRI", "* * 23 * * MON-FRI"})
    public void whenHorariLaboralNomesUnaHora_thenTotElDiaEsLaborable(String horari) {
        // El dia és laborable encara que l'hora actual quedi fora de l'horari (inclosa la mitjanit)
        configuraLimits(horari, limits(4, 8, 8000, 10000), 0, 8000);

        assertLimitSuperat(peticioSincronaA(DILLUNS.atTime(12, 0)), "per dia (8000)");
    }

    // Horari laboral invàlid: no és laboral ni l'hora ni el dia

    @Test
    public void whenHorariLaboralInvalid_thenAplicaLimitsNoLaborals() throws Exception {
        configuraLimits("no-es-un-cron", limits(4, 8, 8000, 10000), 4, 8000);
        preparaPeticioOk();

        assertNull(peticioSincronaA(DILLUNS.atTime(10, 0)));
    }

    // Valors per defecte quan l'usuari no té límits configurats

    @Test
    public void whenUsuariSenseLimits_thenDiaLaborableAplicaLimitDiaPerDefecte8000() {
        configuraLimits(null, null, 0, 8000);

        assertLimitSuperat(peticioSincronaA(DILLUNS.atTime(10, 0)), "per dia (8000)");
    }

    @Test
    public void whenUsuariSenseLimits_thenCapDeSetmanaAplicaLimitDiaPerDefecte10000() throws Exception {
        configuraLimits(null, null, 0, 9999);
        preparaPeticioOk();
        assertNull(peticioSincronaA(DIUMENGE.atTime(10, 0)));
    }

    @Test
    public void whenUsuariSenseLimits_thenAplicaLimitsMinutPerDefecte() {
        configuraLimits(null, null, 4, 0);
        assertLimitSuperat(peticioSincronaA(DILLUNS.atTime(10, 0)), "per minut (4)");
    }

    @Test
    public void whenUsuariSenseLimits_thenForaHorariAplicaLimitMinutNoLaboralPerDefecte() {
        configuraLimits(null, null, 8, 0);
        assertLimitSuperat(peticioSincronaA(DILLUNS.atTime(20, 0)), "per minut (8)");
    }

    @Test
    public void whenUsuariAmbLimitsParcials_thenCompletaAmbValorsPerDefecte() {
        // Només té configurat el límit per minut laboral: la resta surten de la configuració
        configuraLimits(null, limits(2, null, null, null), 0, 8000);
        assertLimitSuperat(peticioSincronaA(DILLUNS.atTime(10, 0)), "per dia (8000)");
    }


    // TESTS peticionAsincrona
    // /////////////////////////////////////////////////////////

    @Test
    public void whenPeticionAsincronaOk_thenRetornaConfirmacionPeticion() throws Exception {
        RespostaAtributsDto atributsDto = new RespostaAtributsDto();
        atributsDto.setPeticioId("PETICIO_ASINC_OK");
        atributsDto.setEstatCodi("0000");
        atributsDto.setEstatCodiSecundari("00");
        atributsDto.setEstatTempsEstimatResposta(1);
        atributsDto.setNumElements("1");
        atributsDto.setTimestamp("123456789");

        ConsultaDto consultaDto = new ConsultaDto();
        consultaDto.setRespostaAtributs(atributsDto);
        when(consultaService.novaConsultaRecobrimentMultiple(eq("COD_CER"), any())).thenReturn(consultaDto);

		this.whenCheckLimitConsultesRecobreiment();

        ConfirmacionPeticion resultat = recobrimentHelper.peticionAsincrona(peticio, true);

        assertNotNull(resultat);
        assertEquals("COD_CER", resultat.getAtributos().getCodigoCertificado());
        assertEquals("PETICIO_ASINC_OK", resultat.getAtributos().getIdPeticion());
        assertEquals(1, resultat.getAtributos().getNumElementos());
    }

    @Test
    public void whenPeticionAsincronaAmbError_thenLlençaScspException() throws Exception {
        ConsultaDto consultaDto = new ConsultaDto();
        consultaDto.setError("Error multiple");
        consultaDto.setRespostaEstadoCodigo("0200");
        consultaDto.setRespostaEstadoError("Error SCSP multiple");
        when(consultaService.novaConsultaRecobrimentMultiple(eq("COD_CER"), any())).thenReturn(consultaDto);

		this.whenCheckLimitConsultesRecobreiment();

        ScspException ex = assertThrows(ScspException.class, () -> recobrimentHelper.peticionAsincrona(peticio, true));

        assertEquals("0200", ex.getScspCode());
        assertEquals("Error SCSP multiple", ex.getMessage());
    }

	@Test
	public void whenPeticionAsincronaExcedeixLimit_thenLlançaExcepcio() throws Exception {

		this.whenCheckLimitConsultesRecobreiment();

		Map<String, Integer> map = new HashMap<>(); map.put("minut", 99); map.put("dia", 99);
		when(consultaService.countConsultaRecobrimentFromUser(any())).thenReturn(map);

		ScspException ex = assertThrows(ScspException.class, () -> recobrimentHelper.peticionAsincrona(peticio, true));

		assertEquals(RecobrimentHelper.ERROR_CODE_LIMIT_SUPERAT, ex.getScspCode());
		assertTrue(ex.getMessage().contains("S'ha superat el nombre màxim d'enviaments"));
	}


    // TESTS getRespuesta
    // /////////////////////////////////////////////////////////

    @Test
    public void whenGetRespuestaOk_thenRetornaRespuesta() throws Exception {
        Respuesta respostaEsperada = new Respuesta();
        ScspHelper scspHelperMock = mock(ScspHelper.class);
        when(scspHelperMock.recuperarRespuestaScsp("PETICIO_GET")).thenReturn(respostaEsperada);
        ReflectionTestUtils.setField(recobrimentHelper, "scspHelper", scspHelperMock);

        Respuesta resultat = recobrimentHelper.getRespuesta("PETICIO_GET");

        assertEquals(respostaEsperada, resultat);
    }

    @Test
    public void whenGetRespuestaLlençaExcepcio_thenEmbolicaAScspException() throws Exception {
        ScspHelper scspHelperMock = mock(ScspHelper.class);
        when(scspHelperMock.recuperarRespuestaScsp("PETICIO_GET_ERROR")).thenThrow(new RuntimeException("boom"));
        ReflectionTestUtils.setField(recobrimentHelper, "scspHelper", scspHelperMock);

        ScspException ex = assertThrows(ScspException.class, () -> recobrimentHelper.getRespuesta("PETICIO_GET_ERROR"));

        assertTrue(ex.getMessage().contains("boom"));
    }


    // TESTS getJustificante
    // /////////////////////////////////////////////////////////

    @Test
    public void whenGetJustificanteAmbConsulta_thenUsaConsultaService() throws Exception {
        Consulta consulta = mock(Consulta.class);
        when(consultaRepository.findByScspPeticionIdAndScspSolicitudId("P6", "S1")).thenReturn(consulta);
        JustificantDto justificant = JustificantDto.builder().error(false).build();
        when(consultaService.obtenirJustificant("P6", "S1", true, true)).thenReturn(justificant);

        JustificantDto resultat = recobrimentHelper.getJustificante("P6", "S1", true, true);

        assertEquals(justificant, resultat);
        verifyNoInteractions(historicConsultaService);
    }

    @Test
    public void whenGetJustificanteNomesHistoric_thenUsaHistoricConsultaService() throws Exception {
        when(consultaRepository.findByScspPeticionIdAndScspSolicitudId("P7", "S1")).thenReturn(null);
        HistoricConsulta historic = mock(HistoricConsulta.class);
        when(historicConsultaRepository.findByScspPeticionIdAndScspSolicitudId("P7", "S1")).thenReturn(historic);
        JustificantDto justificant = JustificantDto.builder().error(false).build();
        when(historicConsultaService.obtenirJustificant("P7", "S1", true, true)).thenReturn(justificant);

        JustificantDto resultat = recobrimentHelper.getJustificante("P7", "S1", true, true);

        assertEquals(justificant, resultat);
    }

    @Test
    public void whenGetJustificanteNoTrobat_thenLlençaScspException() {
        when(consultaRepository.findByScspPeticionIdAndScspSolicitudId("P8", "S1")).thenReturn(null);
        when(historicConsultaRepository.findByScspPeticionIdAndScspSolicitudId("P8", "S1")).thenReturn(null);

        ScspException ex = assertThrows(ScspException.class, () -> recobrimentHelper.getJustificante("P8", "S1", true, true));

        assertTrue(ex.getMessage().contains("No s'ha trobat la sol·licitud"));
    }

    @Test
    public void whenGetJustificanteAmbErrorGeneracio_thenLlençaScspException() throws Exception {
        Consulta consulta = mock(Consulta.class);
        when(consultaRepository.findByScspPeticionIdAndScspSolicitudId("P9", "S1")).thenReturn(consulta);
        JustificantDto justificantError = JustificantDto.builder().error(true).errorDescripcio("No es pot generar").build();
        when(consultaService.obtenirJustificant("P9", "S1", true, true)).thenReturn(justificantError);

        ScspException ex = assertThrows(ScspException.class, () -> recobrimentHelper.getJustificante("P9", "S1", true, true));

        assertTrue(ex.getMessage().contains("No es pot generar"));
    }

    // ---- isJustificantGestionatPerAplicacioUsuariActual ----

    @AfterEach
    void netejarContextSeguretat() {
        SecurityContextHolder.clearContext();
    }

    private static void autenticar(String codi) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(codi, "pwd"));
    }

    @Test
    void isJustificantGestionatPerAplicacioUsuariActual_clientConfiguratGestionarJustificant_retornaTrue() {
        autenticar("app_ripea");
        Usuari usuari = Usuari.getBuilderInicialitzat("app_ripea", "Ripea", null).build();
        usuari.updateJustificantGestionatPerAplicacio(true);
        when(usuariRepository.findByCodi("app_ripea")).thenReturn(usuari);

        assertTrue(recobrimentHelper.isJustificantGestionatPerAplicacioUsuariActual());
    }

    @Test
    void isJustificantGestionatPerAplicacioUsuariActual_clientPerDefecte_retornaFalse() {
        autenticar("app_antiga");
        when(usuariRepository.findByCodi("app_antiga")).thenReturn(
                Usuari.getBuilderInicialitzat("app_antiga", "Aplicació antiga", null).build());

        assertFalse(recobrimentHelper.isJustificantGestionatPerAplicacioUsuariActual());
    }

    @Test
    void isJustificantGestionatPerAplicacioUsuariActual_usuariNoExisteix_retornaFalse() {
        autenticar("desconegut");
        when(usuariRepository.findByCodi("desconegut")).thenReturn(null);

        assertFalse(recobrimentHelper.isJustificantGestionatPerAplicacioUsuariActual());
    }

    @Test
    void isJustificantGestionatPerAplicacioUsuariActual_senseAutenticacio_retornaFalse() {
        SecurityContextHolder.clearContext();

        assertFalse(recobrimentHelper.isJustificantGestionatPerAplicacioUsuariActual());
        verifyNoInteractions(usuariRepository);
    }
}
