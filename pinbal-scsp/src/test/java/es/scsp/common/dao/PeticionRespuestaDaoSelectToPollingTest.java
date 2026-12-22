package es.scsp.common.dao;

import es.scsp.common.domain.core.CacheCertificado;
import es.scsp.common.domain.core.ClavePrivada;
import es.scsp.common.domain.core.ClavePrivadaExterna;
import es.scsp.common.domain.core.ClavePublica;
import es.scsp.common.domain.core.CodigoError;
import es.scsp.common.domain.core.EmisorCertificado;
import es.scsp.common.domain.core.EstadoPeticion;
import es.scsp.common.domain.core.Modulo;
import es.scsp.common.domain.core.ModuloConfiguracion;
import es.scsp.common.domain.core.ModuloPdf;
import es.scsp.common.domain.core.ModuloPdfCesionario;
import es.scsp.common.domain.core.Organismo;
import es.scsp.common.domain.core.OrganismoCesionario;
import es.scsp.common.domain.core.ParametroConfiguracion;
import es.scsp.common.domain.core.PeticionRespuesta;
import es.scsp.common.domain.core.Servicio;
import es.scsp.common.domain.core.TipoMensaje;
import es.scsp.common.domain.core.Token;
import es.scsp.common.domain.core.Transmision;
import es.scsp.common.domain.req.ServicioOrganismoCesionario;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.Assert.assertEquals;

/**
 * Peticions que el PollingTask torna a consultar. Una petició en procés (0002) sense TER no es tornava
 * a consultar mai, perquè la consulta només seleccionava les que tenien ter &lt; ara.
 */
public class PeticionRespuestaDaoSelectToPollingTest {

    private static final long HORA = 3600000L;

    private SessionFactory sessionFactory;
    private PeticionRespuestaDao dao;
    private Servicio servei;

    @Before
    public void configurar() {
        StandardServiceRegistry registry = new StandardServiceRegistryBuilder()
                .applySetting("hibernate.connection.url", "jdbc:h2:mem:polling" + System.nanoTime() + ";DB_CLOSE_DELAY=-1")
                .applySetting("hibernate.connection.driver_class", "org.h2.Driver")
                .applySetting("hibernate.connection.username", "sa")
                .applySetting("hibernate.connection.password", "")
                .applySetting("hibernate.dialect", "org.hibernate.dialect.H2Dialect")
                .applySetting("hibernate.hbm2ddl.auto", "create-drop")
                .applySetting("hibernate.connection.autocommit", "false")
                .applySetting("hibernate.current_session_context_class", "thread")
                .applySetting("hibernate.transaction.coordinator_class", "jdbc")
                .build();
        sessionFactory = new MetadataSources(registry)
                .addAnnotatedClass(CacheCertificado.class)
                .addAnnotatedClass(ClavePrivada.class)
                .addAnnotatedClass(ClavePrivadaExterna.class)
                .addAnnotatedClass(ClavePublica.class)
                .addAnnotatedClass(CodigoError.class)
                .addAnnotatedClass(EmisorCertificado.class)
                .addAnnotatedClass(EstadoPeticion.class)
                .addAnnotatedClass(Modulo.class)
                .addAnnotatedClass(ModuloConfiguracion.class)
                .addAnnotatedClass(ModuloPdf.class)
                .addAnnotatedClass(ModuloPdfCesionario.class)
                .addAnnotatedClass(Organismo.class)
                .addAnnotatedClass(OrganismoCesionario.class)
                .addAnnotatedClass(ParametroConfiguracion.class)
                .addAnnotatedClass(PeticionRespuesta.class)
                .addAnnotatedClass(Servicio.class)
                .addAnnotatedClass(ServicioOrganismoCesionario.class)
                .addAnnotatedClass(TipoMensaje.class)
                .addAnnotatedClass(Token.class)
                .addAnnotatedClass(Transmision.class)
                .buildMetadata()
                .buildSessionFactory();
        dao = new PeticionRespuestaDao();
        dao.setSessionFactory(sessionFactory);
        servei = crearServei();
    }

    private Servicio crearServei() {
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try {
            EmisorCertificado emisor = new EmisorCertificado();
            emisor.setNombre("Emissor de prova");
            emisor.setCif("Q0000000J");
            emisor.setFechaAlta(new Date());
            session.save(emisor);
            Servicio servicio = new Servicio();
            servicio.setEmisor(emisor);
            servicio.setCodCertificado("SVPROVA");
            servicio.setDescripcion("Servei de prova");
            servicio.setFechaAlta(new Date());
            servicio.setUrlSincrona("http://localhost/sincrona");
            servicio.setUrlAsincrona("http://localhost/asincrona");
            servicio.setActionSincrona("sincrona");
            servicio.setActionAsincrona("asincrona");
            servicio.setActionSolicitud("solicitud");
            servicio.setVersionEsquema("V3");
            servicio.setTipoSeguridad("XMLSignature");
            servicio.setPrefijoPeticion("PRV");
            servicio.setPrefijoIdTransmision("PRV");
            servicio.setEsquemas("esquemas");
            servicio.setValidacionFirma("emisor");
            servicio.setNumeroMaximoReenvios(1);
            servicio.setMaxSolicitudesPeticion(1);
            servicio.setTimeout(60);
            servicio.setCaducidad(0);
            session.save(servicio);
            tx.commit();
            return servicio;
        } finally {
            session.close();
        }
    }

    @After
    public void tancar() {
        sessionFactory.close();
    }

    @Test
    public void seleccionaLesPendentsAmbTerVencutISenseTer() throws Exception {
        long ara = System.currentTimeMillis();
        crearPeticio("VENCUDA", "0002", new Date(ara - HORA), new Date(ara - 2 * HORA));
        crearPeticio("SENSE_TER", "0002", null, new Date(ara - 3 * HORA));
        crearPeticio("FUTURA", "0002", new Date(ara + HORA), new Date(ara - 4 * HORA));
        crearPeticio("TRAMITADA", "0003", null, new Date(ara - 5 * HORA));

        List<PeticionRespuesta> seleccionades = dao.selectToPolling("0002", new Date(ara), 10);

        assertEquals(
                java.util.Arrays.asList("SENSE_TER", "VENCUDA"),
                seleccionades.stream().map(PeticionRespuesta::getIdPeticion).sorted().collect(Collectors.toList()));
        // Les seleccionades es marquen com a "en procés de consulta" (0004) perquè un altre cicle no les agafi
        assertEquals("0004", estat("SENSE_TER"));
        assertEquals("0004", estat("VENCUDA"));
        assertEquals("0002", estat("FUTURA"));
        assertEquals("0003", estat("TRAMITADA"));
    }

    private void crearPeticio(String idPeticion, String estat, Date ter, Date dataPeticio) {
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try {
            PeticionRespuesta peticio = new PeticionRespuesta();
            peticio.setIdPeticion(idPeticion);
            peticio.setServicio(servei);
            peticio.setEstado(estat);
            peticio.setTer(ter);
            peticio.setFechaPeticion(dataPeticio);
            peticio.setNumeroEnvios(1);
            peticio.setNumeroTransmisiones(1);
            peticio.setTransmisionSincrona(0);
            session.save(peticio);
            tx.commit();
        } finally {
            session.close();
        }
    }

    private String estat(String idPeticion) {
        Session session = sessionFactory.openSession();
        try {
            return session.get(PeticionRespuesta.class, idPeticion).getEstado();
        } finally {
            session.close();
        }
    }
}
