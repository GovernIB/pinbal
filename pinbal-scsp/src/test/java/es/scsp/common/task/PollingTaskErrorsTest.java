package es.scsp.common.task;

import es.scsp.bean.common.solicitud.SolicitudRespuesta;
import es.scsp.client.ClienteUnico;
import es.scsp.common.dao.ParametroConfiguracionDao;
import es.scsp.common.dao.PeticionRespuestaDao;
import es.scsp.common.dao.ServeiDao;
import es.scsp.common.dao.ServicioDao;
import es.scsp.common.dao.TransmisionDao;
import es.scsp.common.domain.core.ParametroConfiguracion;
import es.scsp.common.domain.core.PeticionRespuesta;
import es.scsp.common.domain.core.Servicio;
import es.scsp.common.exceptions.ScspException;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Date;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Errors durant el sondeig d'una petició. La petició es posa en sondeig (0004) en seleccionar-la i, si
 * l'error no deixava cap altre estat, s'hi quedava per sempre i no es tornava a consultar.
 */
public class PollingTaskErrorsTest {

    private static final String ID_PETICIO = "PBL0000000001";

    private PlatformTransactionManager transactionManager;
    private PeticionRespuestaDao peticionRespuestaDao;
    private ServicioDao servicioDao;
    private ClienteUnico clienteUnico;
    private PollingTask pollingTask;
    private PeticionRespuesta peticioDesada;
    private ParametroConfiguracionDao parametroConfiguracionDao;

    @Before
    public void configurar() throws Exception {
        transactionManager = mock(PlatformTransactionManager.class);
        when(transactionManager.getTransaction(any())).thenReturn(mock(TransactionStatus.class));
        peticionRespuestaDao = mock(PeticionRespuestaDao.class);
        servicioDao = mock(ServicioDao.class);
        clienteUnico = mock(ClienteUnico.class);
        parametroConfiguracionDao = mock(ParametroConfiguracionDao.class);
        ParametroConfiguracion enabled = new ParametroConfiguracion();
        enabled.setNombre("polling.enabled");
        enabled.setValor("true");
        when(parametroConfiguracionDao.select("polling.enabled")).thenReturn(enabled);

        pollingTask = new PollingTask(transactionManager);
        assignar("peticionRespuestaDao", peticionRespuestaDao);
        assignar("servicioDao", servicioDao);
        assignar("parametroConfiguracionDao", parametroConfiguracionDao);
        assignar("clienteUnico", clienteUnico);
        assignar("transmisionDao", mock(TransmisionDao.class));
        assignar("serveiDao", mock(ServeiDao.class));

        Servicio servicio = new Servicio();
        servicio.setId(1L);
        servicio.setCodCertificado("SVPROVA");
        when(servicioDao.select(anyLong())).thenReturn(servicio);

        PeticionRespuesta seleccionada = peticio(servicio);
        when(peticionRespuestaDao.selectToPolling(eq("0002"), any(Date.class), anyInt(), any(Date.class), anyString()))
                .thenReturn(Collections.singletonList(seleccionada))
                .thenReturn(Collections.<PeticionRespuesta>emptyList());
        peticioDesada = peticio(servicio);
        when(peticionRespuestaDao.select(ID_PETICIO)).thenReturn(peticioDesada);
    }

    @Test
    public void errorNoPrevist_esTornaAPosarEnProcesIEsReintentaMesTard() throws Exception {
        when(clienteUnico.realizaSolicitudRespuesta(any(SolicitudRespuesta.class)))
                .thenThrow(new IllegalStateException("resposta inesperada"));
        long abans = System.currentTimeMillis();

        pollingTask.run();

        PeticionRespuesta desada = desada();
        assertEquals("0002", desada.getEstado());
        assertTrue(desada.getError().startsWith("0502 Error de sistema: "));
        assertTrue(desada.getError().contains("resposta inesperada"));
        assertTrue(desada.getTer().getTime() >= abans + PollingTask.TEMPS_REINTENT_ERROR_MS);
        verify(peticionRespuestaDao).updateFechaUltimoSondeo(eq(ID_PETICIO), any(Date.class));
    }

    @Test
    public void errorScsp_desaElCodiDeLError() throws Exception {
        when(clienteUnico.realizaSolicitudRespuesta(any(SolicitudRespuesta.class)))
                .thenThrow(new ScspException("Error del cedent", "0227"));

        pollingTask.run();

        assertEquals("0227", desada().getEstado());
    }

    @Test
    public void errorEnPrepararLaSolicitud_noConsultaElCedent() throws Exception {
        when(servicioDao.select(anyLong())).thenThrow(new IllegalStateException("servei no trobat"));

        pollingTask.run();

        verify(clienteUnico, never()).realizaSolicitudRespuesta(any(SolicitudRespuesta.class));
        assertEquals("0002", desada().getEstado());
    }

    @Test
    public void errorEnConfirmarLaTransaccio_noDeixaLaPeticioEnSondeig() throws Exception {
        AtomicBoolean consultat = new AtomicBoolean();
        doAnswer(inv -> {
            consultat.set(true);
            return null;
        }).when(clienteUnico).realizaSolicitudRespuesta(any(SolicitudRespuesta.class));
        doAnswer(inv -> {
            if (consultat.getAndSet(false)) {
                throw new IllegalStateException("error en confirmar");
            }
            return null;
        }).when(transactionManager).commit(any());

        pollingTask.run();

        assertEquals("0002", desada().getEstado());
    }

    @Test
    public void errorDesantLEstatDError_enLaRecuperacioManualEsRetornaLErrorOriginal() throws Exception {
        when(servicioDao.select(anyLong())).thenThrow(new IllegalStateException("servei no trobat"));
        doAnswer(inv -> {
            throw new IllegalStateException("BD no disponible");
        }).when(peticionRespuestaDao).save(any(PeticionRespuesta.class));

        try {
            pollingTask.processarPeticio(ID_PETICIO);
            fail("S'esperava l'error de la consulta");
        } catch (IllegalStateException ex) {
            // La petició es recuperarà quan es consideri abandonada (PeticionRespuestaDao.selectToPolling)
            assertEquals("servei no trobat", ex.getMessage());
        }
    }

    @Test
    public void errorNoPrevistEnUnaPeticioMesAntigaQueElLimit_passaAErrorDefinitiu() throws Exception {
        peticioDesada.setFechaPeticion(new Date(System.currentTimeMillis() - 4 * PollingTask.DIA_MS));
        when(clienteUnico.realizaSolicitudRespuesta(any(SolicitudRespuesta.class)))
                .thenThrow(new IllegalStateException("resposta inesperada"));

        pollingTask.run();

        PeticionRespuesta desada = desada();
        assertEquals("0502", desada.getEstado());
        assertEquals(null, desada.getTer());
        assertTrue(desada.getError().startsWith("Superado el tiempo maximo de sondeo (3 dias"));
        assertTrue(desada.getError().contains("resposta inesperada"));
    }

    @Test
    public void errorDeComunicacionsEnUnaPeticioMesAntigaQueElLimit_passaAErrorDefinitiu() throws Exception {
        peticioDesada.setFechaPeticion(new Date(System.currentTimeMillis() - 4 * PollingTask.DIA_MS));
        when(clienteUnico.realizaSolicitudRespuesta(any(SolicitudRespuesta.class)))
                .thenThrow(new ScspException("Cedent no disponible", "0002"));

        pollingTask.run();

        assertEquals("0502", desada().getEstado());
    }

    @Test
    public void errorDeComunicacionsDinsDelLimit_esTornaAConsultar() throws Exception {
        peticioDesada.setFechaPeticion(new Date(System.currentTimeMillis() - 2 * PollingTask.DIA_MS));
        when(clienteUnico.realizaSolicitudRespuesta(any(SolicitudRespuesta.class)))
                .thenThrow(new ScspException("Cedent no disponible", "0002"));

        pollingTask.run();

        assertEquals("0002", desada().getEstado());
    }

    @Test
    public void elLimitEsConfigurable() throws Exception {
        parametre(PollingTask.PARAM_DIES_MAXIM, "10");
        peticioDesada.setFechaPeticion(new Date(System.currentTimeMillis() - 4 * PollingTask.DIA_MS));
        when(clienteUnico.realizaSolicitudRespuesta(any(SolicitudRespuesta.class)))
                .thenThrow(new IllegalStateException("resposta inesperada"));

        pollingTask.run();

        assertEquals("0002", desada().getEstado());
        // Les peticions abandonades en sondeig fan servir el mateix límit
        ArgumentCaptor<Date> limitPeticio = ArgumentCaptor.forClass(Date.class);
        ArgumentCaptor<Date> ara = ArgumentCaptor.forClass(Date.class);
        verify(peticionRespuestaDao, org.mockito.Mockito.atLeastOnce()).selectToPolling(
                eq("0002"), ara.capture(), anyInt(), limitPeticio.capture(), anyString());
        assertEquals(10 * PollingTask.DIA_MS, ara.getValue().getTime() - limitPeticio.getValue().getTime());
    }

    @Test
    public void diesMaximAmbValorsNoValids_fanServirElValorPerDefecte() {
        assertEquals(3, pollingTask.diesMaxim());
        parametre(PollingTask.PARAM_DIES_MAXIM, " 5 ");
        assertEquals(5, pollingTask.diesMaxim());
        parametre(PollingTask.PARAM_DIES_MAXIM, "abc");
        assertEquals(3, pollingTask.diesMaxim());
        parametre(PollingTask.PARAM_DIES_MAXIM, "0");
        assertEquals(3, pollingTask.diesMaxim());
        parametre(PollingTask.PARAM_DIES_MAXIM, "");
        assertEquals(3, pollingTask.diesMaxim());
    }

    private void parametre(String nom, String valor) {
        ParametroConfiguracion param = new ParametroConfiguracion();
        param.setNombre(nom);
        param.setValor(valor);
        when(parametroConfiguracionDao.select(nom)).thenReturn(param);
    }

    @Test
    public void recuperacioManualDUnaPeticioInexistent_retornaElCodi0234() throws Exception {
        when(peticionRespuestaDao.select("NO_EXISTEIX")).thenReturn(null);

        try {
            pollingTask.processarPeticio("NO_EXISTEIX");
            fail("S'esperava una ScspException");
        } catch (ScspException ex) {
            assertEquals("0234", ex.getScspCode());
            assertEquals("No s'ha trobat la petició: NO_EXISTEIX", ex.getMessage());
        }
        verify(clienteUnico, never()).realizaSolicitudRespuesta(any(SolicitudRespuesta.class));
    }

    @Test
    public void limitaLaMidaDelMissatgeDError() {
        StringBuilder llarg = new StringBuilder();
        for (int i = 0; i < 5000; i++) {
            llarg.append('x');
        }
        assertEquals(PollingTask.MIDA_MAXIMA_ERROR, PollingTask.limitarError(llarg.toString()).length());
        assertEquals("curt", PollingTask.limitarError("curt"));
        assertEquals(null, PollingTask.limitarError(null));
    }

    private PeticionRespuesta desada() throws Exception {
        ArgumentCaptor<PeticionRespuesta> captor = ArgumentCaptor.forClass(PeticionRespuesta.class);
        verify(peticionRespuestaDao).save(captor.capture());
        return captor.getValue();
    }

    private static PeticionRespuesta peticio(Servicio servicio) {
        PeticionRespuesta peticio = new PeticionRespuesta();
        peticio.setIdPeticion(ID_PETICIO);
        peticio.setServicio(servicio);
        peticio.setEstado("0004");
        peticio.setNumeroTransmisiones(1);
        peticio.setFechaPeticion(new Date());
        return peticio;
    }

    private void assignar(String camp, Object valor) throws Exception {
        Field field = PollingTask.class.getDeclaredField(camp);
        field.setAccessible(true);
        field.set(pollingTask, valor);
    }
}
