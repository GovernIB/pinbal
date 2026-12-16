package es.caib.pinbal.scsp;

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
import es.scsp.common.dao.PinbalDao;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Regressió: en canviar la clau de signatura d'un servei (o la de l'entitat,
 * #352), ScspHelper carrega els ServicioOrganismoCesionario existents, els
 * canvia la clau i els desa amb PinbalDao. PinbalDao estén BaseDao en tipus
 * cru: la sobrecàrrega heretada save(T) s'esborra a save(Serializable), que
 * és més específica que PinbalDao.save(Object) per a qualsevol entitat
 * (totes són Serializable). Per tant s'executava BaseDao.save -> session.save
 * i, en lloc d'actualitzar la fila, se n'inseria una còpia amb la clau nova
 * mentre l'original seguia amb la clau antiga. Com que HandlerAliasSelector
 * signa amb la primera clau vàlida de TOTES les files actives de
 * l'organisme i el servei, la clau antiga es continuava fent servir.
 */
public class PinbalDaoSaveOrUpdateTest {

    private String url;
    private SessionFactory sessionFactory;
    private PinbalDao pinbalDao;

    @Before
    public void configurar() throws Exception {
        sessionFactory = buildSessionFactory("pinbaldaosaveorupdate" + System.nanoTime());
        pinbalDao = new PinbalDao();
        pinbalDao.setSessionFactory(sessionFactory);
    }

    @After
    public void tancar() {
        sessionFactory.close();
    }

    @Test
    public void desarUnRegistreCarregatEnUnaAltraSessioActualitzaINoInsereixCapCopia() {
        long clauAntigaId = crearClau("clau-antiga");
        long clauNovaId = crearClau("clau-nova");
        long socId = crearServicioOrganismoCesionario(clauAntigaId);

        // Com a ScspHelper: el registre es carrega amb una DAO (sessió i
        // transacció pròpies, ja tancades) i es desa després amb PinbalDao.
        ServicioOrganismoCesionario soc = carregar(socId);
        soc.setClavePrivada(carregarClau(clauNovaId));
        pinbalDao.saveOrUpdate(soc);

        List<ServicioOrganismoCesionario> files = llistar();
        assertEquals("No s'ha d'inserir cap còpia del registre", 1, files.size());
        assertEquals(socId, files.get(0).getId());
        assertEquals(clauNovaId, files.get(0).getClavePrivada().getId());
    }

    @Test
    public void desarUnRegistreNouLInsereix() {
        long clauId = crearClau("clau");
        ServicioOrganismoCesionario soc = new ServicioOrganismoCesionario();
        soc.setClavePrivada(carregarClau(clauId));
        soc.setFechaAlta(new Date());
        soc.setBloqueado(false);

        pinbalDao.saveOrUpdate(soc);

        assertEquals(1, llistar().size());
    }

    private long crearClau(String alias) {
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try {
            ClavePrivada clave = new ClavePrivada();
            clave.setAlias(alias);
            clave.setNombre(alias);
            clave.setPassword("secret");
            clave.setNumeroSerie("123456");
            clave.setFechaAlta(new Date());
            session.save(clave);
            tx.commit();
            return clave.getId();
        } finally {
            session.close();
        }
    }

    private long crearServicioOrganismoCesionario(long clauId) {
        Session session = sessionFactory.openSession();
        Transaction tx = session.beginTransaction();
        try {
            ServicioOrganismoCesionario soc = new ServicioOrganismoCesionario();
            soc.setClavePrivada(session.load(ClavePrivada.class, clauId));
            soc.setFechaAlta(new Date());
            soc.setBloqueado(false);
            session.save(soc);
            tx.commit();
            return soc.getId();
        } finally {
            session.close();
        }
    }

    private ServicioOrganismoCesionario carregar(long id) {
        Session session = sessionFactory.openSession();
        try {
            // HQL (com ServicioOrganismoCesionarioDao) i no session.get, que faria
            // outer join a taules (core_servicio...) fora de l'esquema mínim.
            return (ServicioOrganismoCesionario) session
                    .createQuery("from ServicioOrganismoCesionario where id = :id")
                    .setParameter("id", id)
                    .uniqueResult();
        } finally {
            session.close();
        }
    }

    private ClavePrivada carregarClau(long id) {
        Session session = sessionFactory.openSession();
        try {
            return (ClavePrivada) session
                    .createQuery("from ClavePrivada where id = :id")
                    .setParameter("id", id)
                    .uniqueResult();
        } finally {
            session.close();
        }
    }

    @SuppressWarnings("unchecked")
    private List<ServicioOrganismoCesionario> llistar() {
        Session session = sessionFactory.openSession();
        try {
            return session.createQuery("from ServicioOrganismoCesionario order by id").list();
        } finally {
            session.close();
        }
    }

    private SessionFactory buildSessionFactory(String dbName) throws Exception {
        Class.forName("org.h2.Driver");
        this.url = "jdbc:h2:mem:" + dbName + ";DB_CLOSE_DELAY=-1;MODE=Oracle";
        Connection jdbcCon = DriverManager.getConnection(url, "sa", "");
        try (Statement st = jdbcCon.createStatement()) {
            // Repica minima de l'esquema real (01_initial_schema_table.yaml),
            // nomes les columnes rellevants per aquest test. Igual que
            // OrganismoCesionarioIdGenerationTest, l'id es genera via una
            // sequencia connectada com a DEFAULT (no AUTO_INCREMENT, no
            // suportat per H2 en MODE=Oracle) perque @GenericGenerator
            // (strategy="native") resol a IDENTITY sota H2Dialect.
            st.execute("CREATE SEQUENCE test_clave_privada_seq START WITH 1");
            st.execute("CREATE SEQUENCE test_req_cesionaris_serv_seq START WITH 1");
            // ClavePrivada.organismo es EAGER: sense la FK, en fer TwoPhaseLoad
            // de la clau (per id, ja sense fila) Hibernate igualment genera
            // l'outer join cap a aquesta taula, així que ha d'existir encara
            // que no s'hi insereixi cap fila.
            st.execute("CREATE TABLE core_organismo_cesionario (" +
                    "id NUMBER(38,0) PRIMARY KEY, " +
                    "bloqueado NUMBER(1,0), " +
                    "cif VARCHAR2(50), " +
                    "codigoUnidadTramitadora VARCHAR2(50), " +
                    "fechaAlta TIMESTAMP, " +
                    "fechabaja TIMESTAMP, " +
                    "logo BLOB, " +
                    "nombre VARCHAR2(50))");
            st.execute("CREATE TABLE core_clave_privada (" +
                    "id NUMBER(38,0) PRIMARY KEY, " +
                    "alias VARCHAR(256) NOT NULL, " +
                    "nombre VARCHAR(256) NOT NULL, " +
                    "password VARCHAR(256) NOT NULL, " +
                    "numeroserie VARCHAR(256) NOT NULL, " +
                    "fechaalta TIMESTAMP NOT NULL, " +
                    "fechabaja TIMESTAMP, " +
                    "organismo BIGINT, " +
                    "interoperabilidad NUMBER(1,0), " +
                    "bloqueado NUMBER(1,0) DEFAULT 0 NOT NULL)");
            st.execute("ALTER TABLE core_clave_privada ALTER COLUMN id SET DEFAULT NEXT VALUE FOR test_clave_privada_seq");
            st.execute("CREATE TABLE core_req_cesionarios_servicios (" +
                    "id NUMBER(38,0) PRIMARY KEY, " +
                    "servicio BIGINT, " +
                    "claveprivada BIGINT, " +
                    "organismo BIGINT, " +
                    "fechaalta TIMESTAMP NOT NULL, " +
                    "fechabaja TIMESTAMP, " +
                    "bloqueado NUMBER(1,0) NOT NULL)");
            st.execute("ALTER TABLE core_req_cesionarios_servicios ALTER COLUMN id SET DEFAULT NEXT VALUE FOR test_req_cesionaris_serv_seq");
            st.execute("ALTER TABLE core_req_cesionarios_servicios " +
                    "ADD CONSTRAINT fk_clave_priv_reqcesionaris " +
                    "FOREIGN KEY (claveprivada) REFERENCES core_clave_privada(id) " +
                    "ON DELETE SET NULL");
        }
        jdbcCon.close();

        StandardServiceRegistry registry = new StandardServiceRegistryBuilder()
                .applySetting("hibernate.connection.url", url)
                .applySetting("hibernate.connection.driver_class", "org.h2.Driver")
                .applySetting("hibernate.connection.username", "sa")
                .applySetting("hibernate.connection.password", "")
                .applySetting("hibernate.dialect", "org.hibernate.dialect.H2Dialect")
                .applySetting("hibernate.hbm2ddl.auto", "none")
                .applySetting("hibernate.connection.autocommit", "false")
                // Mateixa configuració que application-context-scsp.xml
                .applySetting("hibernate.current_session_context_class", "thread")
                .applySetting("hibernate.transaction.coordinator_class", "jdbc")
                .build();
        try {
            MetadataSources sources = new MetadataSources(registry)
                    .addAnnotatedClass(ClavePrivada.class)
                    .addAnnotatedClass(ServicioOrganismoCesionario.class)
                    // La resta del paquet es.scsp.common.domain.core: cal
                    // registrar-lo sencer perque les entitats de domini de
                    // scsp-core estan totes interconnectades per @ManyToOne
                    // (p.ex. Servicio -> ClavePublica/ClavePrivada/Emisor
                    // Certificado) i Hibernate exigeix conèixer el metamodel
                    // de tot objectiu referenciat en fer el binding
                    // d'anotacions, encara que cap taula/fila d'aquestes
                    // altres entitats es creï ni s'usi en aquest test
                    // (hbm2ddl.auto=none, no es valida contra la BD real).
                    .addAnnotatedClass(CacheCertificado.class)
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
                    .addAnnotatedClass(TipoMensaje.class)
                    .addAnnotatedClass(Token.class)
                    .addAnnotatedClass(Transmision.class);
            return sources.buildMetadata().buildSessionFactory();
        } catch (RuntimeException ex) {
            StandardServiceRegistryBuilder.destroy(registry);
            throw ex;
        }
    }
}
