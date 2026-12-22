package es.scsp.common.dao;

import es.scsp.common.domain.core.ParametroConfiguracion;
import es.scsp.common.domain.core.PeticionRespuesta;
import es.scsp.common.domain.core.Servicio;
import es.scsp.common.domain.core.Transmision;
import es.scsp.common.exceptions.ScspException;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.hibernate.Criteria;
import org.hibernate.LockMode;
import org.hibernate.Query;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.criterion.CriteriaSpecification;
import org.hibernate.criterion.DetachedCriteria;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Projections;
import org.hibernate.criterion.Property;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Component;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Component
public class PeticionRespuestaDao extends BaseDao {
    private static final Log LOG = LogFactory.getLog(PeticionRespuestaDao.class);
    private static final String ID_PETICION = "idPeticion";
    private static final String SERVICIO = "servicio";

    /* MOD PBL - Inici */
    /** Estat en què el PollingTask posa una petició mentre la consulta al cedent. */
    static final String ESTAT_EN_SONDEIG = "0004";
    /** Estat d'una petició en procés, pendent de tornar-la a consultar. */
    static final String ESTAT_EN_PROCES = "0002";
    /** Error de sistema (core_codigo_error). */
    static final String ESTAT_ERROR_SISTEMA = "0502";
    /**
     * Temps a partir del qual una petició en sondeig (0004) es considera abandonada i es torna a posar
     * en procés (0002). Es compta des de fechaUltimoSondeo, que es desa en seleccionar la petició i en
     * començar a consultar-la, de manera que només cal que superi el temps d'una sola consulta.
     */
    static final long TEMPS_MAXIM_SONDEIG_MS = 2 * 60 * 60 * 1000L;
    /* MOD PBL - Fi */

    public PeticionRespuesta select(String idPeticion) throws ScspException {
        Session session = this.getSessionFactory().getCurrentSession();
        Transaction tx = session.beginTransaction();
        Criteria c = session.createCriteria(PeticionRespuesta.class);
        c.add(Restrictions.eq("idPeticion", idPeticion));
        PeticionRespuesta peticionRespuesta = (PeticionRespuesta)c.uniqueResult();
        tx.commit();
        return peticionRespuesta;
    }

    public List<PeticionRespuesta> select(String idpeticion, Servicio servicio) throws ScspException {
        Session session = this.getSessionFactory().getCurrentSession();
        Transaction tx = session.beginTransaction();
        Criteria c = session.createCriteria(PeticionRespuesta.class);
        if (servicio != null) {
            c.add(Restrictions.eq("servicio", servicio));
        }

        if (idpeticion != null && !"".equals(idpeticion)) {
            c.add(Restrictions.eq("idPeticion", idpeticion));
        }

        List<PeticionRespuesta> peticiones = c.list();
        tx.commit();
        return peticiones;
    }

    public List<PeticionRespuesta> selectlike(String idpeticion, Servicio servicio) throws ScspException {
        Session session = this.getSessionFactory().getCurrentSession();
        Transaction tx = session.beginTransaction();
        Criteria c = session.createCriteria(PeticionRespuesta.class);
        if (servicio != null) {
            c.add(Restrictions.like("servicio", servicio));
        }

        if (idpeticion != null && !"".equals(idpeticion)) {
            c.add(Restrictions.like("idPeticion", "%" + idpeticion + "%"));
        }

        c.add(Restrictions.not(Restrictions.eq("estado", "0002")));
        List<PeticionRespuesta> peticiones = c.list();
        tx.commit();
        return peticiones;
    }

    public void save(PeticionRespuesta peticionRespuesta) throws ScspException {
        Session session = this.getSessionFactory().getCurrentSession();
        Transaction tx = session.beginTransaction();
        session.saveOrUpdate(peticionRespuesta);
        session.flush();
        tx.commit();
    }

    public List<PeticionRespuesta> selectByEstado(String estado, Date date) {
        Session session = this.getSessionFactory().getCurrentSession();
        Transaction tx = session.beginTransaction();
        Criteria c = session.createCriteria(PeticionRespuesta.class);
        c.add(Restrictions.like("estado", estado));
        c.add(Restrictions.lt("ter", date));
        c.addOrder(Order.asc("fechaUltimoSondeo"));
        List<PeticionRespuesta> list = c.list();
        tx.commit();
        return list;
    }

    /**
     * MOD PBL: limitPeticio i errorLimit són per a les peticions abandonades en sondeig (0004): si la petició és
     * anterior a limitPeticio passa a error (0502) amb el missatge errorLimit en lloc de tornar-se a consultar.
     * Amb limitPeticio null no s'aplica cap límit.
     */
    public List<PeticionRespuesta> selectToPolling(String estado, Date date, int numeroPeticiones, Date limitPeticio, String errorLimit) throws ScspException {
        LOG.debug("Recuperando peticiones para procesamiento en polling");
        Session session = this.getSessionFactory().getCurrentSession();
        Transaction tx = session.beginTransaction();
        Criteria cmutex = session.createCriteria(ParametroConfiguracion.class);
        cmutex.add(Restrictions.eq("nombre", "task.polling.intervalo"));
        cmutex.setLockMode(LockMode.PESSIMISTIC_WRITE);
        cmutex.list();
        // MOD PBL: les peticions que s'han quedat en sondeig (0004) perquè el procés s'ha aturat a mitges (reinici
        // del servidor, error en desar l'estat d'error, etc.) es tornen a posar en procés per tornar-les a consultar.
        Date limitSondeig = new Date(date.getTime() - TEMPS_MAXIM_SONDEIG_MS);                                  /* MOD PBL */
        if (limitPeticio != null) {                                                                             /* MOD PBL */
            int caducades = session.createQuery(                                                                /* MOD PBL */
                    "update PeticionRespuesta set estado = :error, error = :missatge, ter = null " +            /* MOD PBL */
                    "where estado = :enSondeig and (fechaUltimoSondeo is null or fechaUltimoSondeo < :limit) " + /* MOD PBL */
                    "and fechaPeticion < :limitPeticio")                                                        /* MOD PBL */
                    .setParameter("error", ESTAT_ERROR_SISTEMA)                                                 /* MOD PBL */
                    .setParameter("missatge", errorLimit)                                                       /* MOD PBL */
                    .setParameter("enSondeig", ESTAT_EN_SONDEIG)                                                /* MOD PBL */
                    .setParameter("limit", limitSondeig)                                                        /* MOD PBL */
                    .setParameter("limitPeticio", limitPeticio)                                                 /* MOD PBL */
                    .executeUpdate();                                                                           /* MOD PBL */
            if (caducades > 0) {                                                                                /* MOD PBL */
                LOG.warn("S'han marcat com a erronies " + caducades + " peticions abandonades en sondeig que superen el temps maxim"); /* MOD PBL */
            }                                                                                                   /* MOD PBL */
        }                                                                                                       /* MOD PBL */
        int recuperades = session.createQuery(                                                                  /* MOD PBL */
                "update PeticionRespuesta set estado = :enProces " +                                           /* MOD PBL */
                "where estado = :enSondeig and (fechaUltimoSondeo is null or fechaUltimoSondeo < :limit)")      /* MOD PBL */
                .setParameter("enProces", ESTAT_EN_PROCES)                                                      /* MOD PBL */
                .setParameter("enSondeig", ESTAT_EN_SONDEIG)                                                    /* MOD PBL */
                .setParameter("limit", limitSondeig)                                                            /* MOD PBL */
                .executeUpdate();                                                                               /* MOD PBL */
        if (recuperades > 0) {                                                                                  /* MOD PBL */
            LOG.warn("S'han tornat a posar en procés " + recuperades + " peticions que s'havien quedat en sondeig"); /* MOD PBL */
        }                                                                                                       /* MOD PBL */
        Criteria c = session.createCriteria(PeticionRespuesta.class);
        c.add(Restrictions.like("estado", estado));
        // MOD PBL: també les peticions sense TER. Abans de corregir AlmacenarMensajeAbstract, una resposta
        // "en procés" sense TER el deixava a null i la petició no es tornava a consultar mai.
        c.add(Restrictions.or(Restrictions.lt("ter", date), Restrictions.isNull("ter")));          /* MOD PBL */
        c.addOrder(Order.asc("fechaUltimoSondeo"));
        c.addOrder(Order.asc("fechaPeticion"));
        c.setMaxResults(numeroPeticiones);
        List<PeticionRespuesta> list = c.list();

        for(PeticionRespuesta pet : list) {
            pet.setEstado(ESTAT_EN_SONDEIG);                                                                   /* MOD PBL */
            pet.setFechaUltimoSondeo(date);                                                                     /* MOD PBL */
            session.save(pet);
        }

        tx.commit();
        return list;
    }

    /* MOD PBL - Inici */
    /** Desa la data del darrer sondeig, perquè la petició no es consideri abandonada mentre es consulta. */
    public void updateFechaUltimoSondeo(String idPeticion, Date data) {
        Session session = this.getSessionFactory().getCurrentSession();
        Transaction tx = session.beginTransaction();
        session.createQuery("update PeticionRespuesta set fechaUltimoSondeo = :data where idPeticion = :idPeticion")
                .setParameter("data", data)
                .setParameter("idPeticion", idPeticion)
                .executeUpdate();
        tx.commit();
    }
    /* MOD PBL - Fi */

    public List<PeticionRespuesta> selectByEstado(String estado, Date date, Servicio servicio) {
        Session session = this.getSessionFactory().getCurrentSession();
        Transaction tx = session.beginTransaction();
        Criteria c = session.createCriteria(PeticionRespuesta.class);
        c.add(Restrictions.eq("estado", estado));
        c.add(Restrictions.eq("servicio", servicio));
        c.add(Restrictions.lt("ter", date));
        c.addOrder(Order.asc("fechaUltimoSondeo"));
        List<PeticionRespuesta> list = c.list();
        tx.commit();
        return list;
    }

    public Long count(Servicio servicio) {
        Session session = this.getSessionFactory().getCurrentSession();
        Transaction tx = session.beginTransaction();
        /* MOD PBL */ String hql = String.format("select count(*) as n from PeticionRespuesta pr where servicio.id = '%s'", servicio.getId());
        Query query = session.createQuery(hql);
        Long count = (Long)query.uniqueResult();
        tx.commit();
        return count;
    }

    public int delete(Servicio servicio) {
        Session session = this.getSessionFactory().getCurrentSession();
        Transaction tx = session.beginTransaction();
        /* MOD PBL */ String hql = String.format("delete from PeticionRespuesta where servicio.id = '%s'", servicio.getId());
        Query query = session.createQuery(hql);
        int count = query.executeUpdate();
        tx.commit();
        return count;
    }

    public List<PeticionRespuesta> select(Servicio servicio, String docFuncionacio, String from, String to, String codigoProcedimiento, int primerRegistro, int numResultados) throws ScspException {
        Session session = this.getSessionFactory().getCurrentSession();
        Transaction tx = session.beginTransaction();
        Criteria criteria = this.getCriteriaParams(session, servicio, docFuncionacio, from, to, codigoProcedimiento);
        if (numResultados != 0) {
            criteria.setFirstResult(primerRegistro);
            criteria.setMaxResults(numResultados);
        }

        List<PeticionRespuesta> peticiones = criteria.list();
        tx.commit();
        return peticiones;
    }

    public long count(Servicio servicio, String docFuncionacio, String from, String to, String codigoProcedimiento) throws ScspException {
        Session session = this.getSessionFactory().getCurrentSession();
        Transaction tx = session.beginTransaction();
        Criteria criteria = this.getCriteriaParams(session, servicio, docFuncionacio, from, to, codigoProcedimiento);
        long numbers = (Long)criteria.setProjection(Projections.rowCount()).uniqueResult();
        tx.commit();
        return numbers;
    }

    private Criteria getCriteriaParams(Session session, Servicio servicio, String docFuncionacio, String from, String to, String codigoProcedimiento) throws ScspException {
        DetachedCriteria criteriaTrans = DetachedCriteria.forClass(Transmision.class).setProjection(Property.forName("peticion"));
        if (codigoProcedimiento != null && !"".equals(codigoProcedimiento)) {
            criteriaTrans.add(Restrictions.eq("codigoProcedimiento", codigoProcedimiento));
        }

        if (docFuncionacio != null && !"".equals(docFuncionacio)) {
            criteriaTrans.add(Restrictions.eq("docFuncionario", docFuncionacio));
        }

        DetachedCriteria criteriaServicio = DetachedCriteria.forClass(Servicio.class).setProjection(Property.forName("certificado"));
        if (servicio != null) {
            criteriaServicio.add(Restrictions.eq("codCertificado", servicio.getCodCertificado()));
        }

        Criteria criteria = session.createCriteria(PeticionRespuesta.class).add(Property.forName("idPeticion").in(criteriaTrans)).add(Property.forName("servicio").in(criteriaServicio));
        criteria.setResultTransformer(CriteriaSpecification.DISTINCT_ROOT_ENTITY);

        try {
            if (from != null && !"".equals(from)) {
                DateFormat format = new SimpleDateFormat("dd/MM/yyyy");
                Date fromDate = format.parse(from);
                criteria.add(Restrictions.ge("fechaGeneracion", fromDate));
            }

            if (to != null && !"".equals(to)) {
                DateFormat format = new SimpleDateFormat("dd/MM/yyyy");
                Date toDate = format.parse(to);
                criteria.add(Restrictions.le("fechaGeneracion", toDate));
            }

            return criteria;
        } catch (Exception e) {
            LOG.error(e.getMessage());
            throw new ScspException("Error en el formato de las fechas establecidas para la consulta :" + e.getMessage(), "0342");
        }
    }
}
