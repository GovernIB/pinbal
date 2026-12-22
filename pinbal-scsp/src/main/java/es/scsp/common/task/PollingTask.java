/**
 * 
 */
package es.scsp.common.task;

import es.scsp.bean.common.solicitud.Atributos;
import es.scsp.bean.common.solicitud.Solicitante;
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
import es.scsp.common.domain.core.Transmision;
import es.scsp.common.exceptions.ScspException;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.TimerTask;

/**
 * Modificació del PollingTask de les llibreries SCSP per a
 * realitzar les operacions a dins transaccions i evitar els
 * errors "No Hibernate Session bound to thread, and configuration
 * does not allow creation of non-transactional one here".
 * 
 * @author Limit Tecnologies <limit@limit.es>
 */
@Component("pollingTimerTask")
	public class PollingTask extends TimerTask {
	private static final Log log = LogFactory.getLog(PollingTask.class);
    /* MOD PBL */ //	private static final String MSG_POLLING_INIT = "Iniciando servicio de polling.";
    /* MOD PBL */ //	private static final String MSG_POLLING_DISABLED = "El modulo de polling esta desactivado por configuracion. No se realiza el servicio de polling.";
    /* MOD PBL */ //	private static final String MSG_INIT_PROCESS = "Iniciando ciclo de procesamiento de solicitudes pendientes.";
    /* MOD PBL */ //	private static final String MSG_ERROR_GET_PETICIONES_PENDIENTES = "Ha ocurrido un error mientras se recuperaba de base de datos la lista de peticiones asincronas pendientes de ser consultadas.";
    /* MOD PBL */ //	private static final String MSG_NOHAY_PETICIONES_PENDIENTES = "No se han encontrado peticiones en base de datos pendientes de ser consultadas.";
    /* MOD PBL */ //	private static final String MSG_PROCESANDO_IDPETICION = "Iniciando consulta asincrona de la peticion %s.";
    /* MOD PBL */ //	private static final String MSG_FIN_PROCESADO_PETICION = "Finalizada la consulta asincrona de la peticion %s.";
    /* MOD PBL */ //	private static final String MSG_ERR_PROCESANDO_PETICION = "Ha ocurrido en un error durante la consulta asincrona de la peticion %s.";
    /* MOD PBL */ //	private static final String MSG_CREAR_PETICION_ASINCRONA = "Ha ocurrido un error mientras se creaba la peticion pendiente a partir de los datos de base de datos.";
    /* MOD PBL */ //	private static final String MSG_FIN_PROCESAMIENTO = "Finalizado servicio de polling.";
    /* MOD PBL */ //	private static final String MSG_END_CYCLE = "Finalizado ciclo de procesamiento de peticiones.";

	@Autowired
	private PeticionRespuestaDao peticionRespuestaDao;
	@Autowired
	private ServicioDao servicioDao;
	@Autowired
	private ParametroConfiguracionDao parametroConfiguracionDao;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
	@Autowired
	private ClienteUnico clienteUnico;

    @Autowired                                                                                                          /* MOD PBL */
    private TransmisionDao transmisionDao;                                                                              /* MOD PBL */
    @Autowired                                                                                                          /* MOD PBL */
    private ServeiDao serveiDao;                                                                                        /* MOD PBL */

    /* MOD PBL - Inici */
    /** Temps d'espera abans de tornar a consultar una petició que ha fallat per un error no previst. */
    static final long TEMPS_REINTENT_ERROR_MS = 60 * 60 * 1000L;
    /** Mida màxima del missatge d'error desat (la columna és VARCHAR2(4000) en bytes). */
    static final int MIDA_MAXIMA_ERROR = 1000;
    /**
     * Paràmetre (core_parametro_configuracion) amb els dies des de la data de la petició a partir dels quals,
     * si el sondeig falla, la petició passa a error (0502) i no es torna a consultar.
     */
    static final String PARAM_DIES_MAXIM = "task.polling.dies.maxim";
    static final int DIES_MAXIM_PER_DEFECTE = 3;
    static final long DIA_MS = 24 * 60 * 60 * 1000L;
    /* MOD PBL - Fi */

    private final TransactionTemplate transactionTemplate;                                                              /* MOD PBL */
    @Autowired                                                                                                          /* MOD PBL */
    public PollingTask(PlatformTransactionManager transactionManager) {                                                 /* MOD PBL */
     	transactionTemplate = new TransactionTemplate(transactionManager);                                              /* MOD PBL */
    }                                                                                                                   /* MOD PBL */

	public void run() {
		log.debug("Iniciando servicio de polling.");
        if (!this.isEnabled()) {
            log.debug("El modulo de polling esta desactivado por configuracion. No se realiza el servicio de polling.");
        } else {
			while (true) {
				log.debug("Iniciando ciclo de procesamiento de solicitudes pendientes.");
				List<PeticionRespuesta> peticiones;
                final int sizeCiclo = this.sizeCiclo();                                                                 /* MOD PBL */
                final int diesMaxim = this.diesMaxim();                                                                 /* MOD PBL */
                peticiones = transactionTemplate.execute(status -> {                                    /* MOD PBL */
                    try {
                        Date ara = Calendar.getInstance().getTime();                                                    /* MOD PBL */
                        return peticionRespuestaDao.selectToPolling(
                                "0002",
                                ara,
                                sizeCiclo,                                                                              /* MOD PBL */
                                new Date(ara.getTime() - diesMaxim * DIA_MS),                                           /* MOD PBL */
                                missatgeTempsMaximSuperat(diesMaxim, "la consulta s'ha interromput"));                 /* MOD PBL */
                    } catch (ScspException ex) {
                        throw new RuntimeException("Ha ocurrido un error mientras se recuperaba de base de datos la lista de peticiones asincronas pendientes de ser consultadas.", ex);
                    }
                });                                                                                                     /* MOD PBL */

                if (peticiones.isEmpty()) {
                    log.debug("No se han encontrado peticiones en base de datos pendientes de ser consultadas.");
                    break;
                }

                for (final PeticionRespuesta peticionRespuesta: peticiones) {
                    try {                                                                                               /* MOD PBL */
                        processarPeticio(peticionRespuesta, false);                                         /* MOD PBL */
                    } catch (Exception ex) {                                                                            /* MOD PBL */
                        log.error(                                                                                      /* MOD PBL */
                                String.format(                                                                          /* MOD PBL */
                                        "Ha ocurrido en un error durante la consulta asincrona de la peticion %s.",     /* MOD PBL */
                                        peticionRespuesta.getIdPeticion()),                                             /* MOD PBL */
                                ex);                                                                                    /* MOD PBL */
                    }
                }
				log.debug("Finalizado ciclo de procesamiento de peticiones.");
			}
            log.debug("Finalizado servicio de polling.");
		}
	}

    /* MOD PBL - Inici*/
    public void processarPeticio(String idPeticion) throws Exception {
        PeticionRespuesta peticionRespuesta = peticionRespuestaDao.select(idPeticion);
        if (peticionRespuesta == null) {
            throw new ScspException("0234", "No s'ha trobat la petició: " + idPeticion);
        }
        processarPeticio(peticionRespuesta, true);
    }

    private void processarPeticio(
            final PeticionRespuesta peticionRespuesta,
            final boolean propagarErrors) throws Exception {
        final String idPeticion = peticionRespuesta.getIdPeticion();
        log.debug(String.format("Iniciando consulta asincrona de la peticion %s.", idPeticion ));
        marcarSondeig(idPeticion);
        final SolicitudRespuesta solicitud = new SolicitudRespuesta();
        try {
            Servicio servicio = getServicio(peticionRespuesta);
            String codigoCertificado = servicio.getCodCertificado();
            int numTransmissions = peticionRespuesta.getNumeroTransmisiones().intValue();
            solicitud.setAtributos(new Atributos());
            solicitud.getAtributos().setCodigoCertificado(codigoCertificado);
            solicitud.getAtributos().setIdPeticion(peticionRespuesta.getIdPeticion());
            solicitud.getAtributos().setNumElementos(numTransmissions);
            solicitud.getAtributos().setTimeStamp(dateFormat.format(new Date()));

            if (serveiHasToSendSolicitant(codigoCertificado)) {
                Transmision transmision = getTransmision(peticionRespuesta);

                if (transmision != null) {
                    solicitud.getAtributos().setSolicitante(getSolicitante(transmision));
                }
            }

            log.debug(String.format("Finalizada la consulta asincrona de la peticion %s.", idPeticion));
        } catch (Exception e) {
            log.debug(
                    String.format("Ha ocurrido un error mientras se creaba la peticion pendiente %s a partir de los datos de base de datos.",
                            idPeticion));
            handleErrorPeticion(peticionRespuesta, e);
            if (propagarErrors) {
                throw e;
            }
            // Sense la sol·licitud completa no es pot consultar el cedent
            return;
        }
        final Exception[] executionError = new Exception[1];
        try {
           transactionTemplate.execute(status -> {
                    try {
                        clienteUnico.realizaSolicitudRespuesta(solicitud);
                    } catch (Exception ex) {
                        log.error(
                                String.format(
                                        "Ha ocurrido en un error durante la consulta asincrona de la peticion %s.",
                                        idPeticion), ex);
                        executionError[0] = ex;
                        if (propagarErrors) {
                            throw new PollingTaskException(ex);
                        }
                    }
                    return null;
                });
        } catch (PollingTaskException ex) {
            if (ex.getCause() instanceof Exception) {
                throw (Exception) ex.getCause();
            }
            throw ex;
        } catch (RuntimeException ex) {
            // Errors fora de la consulta al cedent (p.ex. en confirmar la transacció): sense desar l'estat
            // d'error, la petició es quedaria en sondeig (0004)
            log.error(String.format("Ha ocurrido un error al finalizar la consulta asincrona de la peticion %s.", idPeticion), ex);
            handleErrorPeticion(peticionRespuesta, ex);
            if (propagarErrors) {
                throw ex;
            }
            return;
        }
        if (executionError[0] != null) {
            handleErrorPeticion(peticionRespuesta, executionError[0]);
        }
    }

    private void marcarSondeig(String idPeticion) {
        try {
            peticionRespuestaDao.updateFechaUltimoSondeo(idPeticion, new Date());
        } catch (Exception ex) {
            log.warn(String.format("No se ha podido actualizar la fecha de ultimo sondeo de la peticion %s.", idPeticion), ex);
        }
    }

    static String limitarError(String error) {
        if (error == null || error.length() <= MIDA_MAXIMA_ERROR) {
            return error;
        }
        return error.substring(0, MIDA_MAXIMA_ERROR);
    }

    private static class PollingTaskException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        private PollingTaskException(Throwable cause) {
            super(cause);
        }
    }

 	private static Solicitante getSolicitante(Transmision transmision) {
 		Solicitante solicitante = new Solicitante();
 		solicitante.setIdentificadorSolicitante(transmision.getIdSolicitante());
 		solicitante.setNombreSolicitante(transmision.getNombreSolicitante());
 		return solicitante;
 	}

 	private Transmision getTransmision(final PeticionRespuesta peticionRespuesta) {
       return transactionTemplate.execute(status -> {
 			List<Transmision> transmisions = null;
 			try {
 				transmisions = transmisionDao.select(peticionRespuesta);
 			} catch (ScspException e) {
 				throw new RuntimeException(e);
 			}
 			return transmisions == null || transmisions.isEmpty() ? null : transmisions.get(0);
 		});
 	}

 	private Servicio getServicio(PeticionRespuesta peticionRespuesta) {
 		final long servicioId = peticionRespuesta.getServicio().getId();
       return transactionTemplate.execute(status -> {
 			return servicioDao.select(
 					servicioId);
 		});
 	}

 	private boolean serveiHasToSendSolicitant(final String codigoCertificado) {
       return Boolean.TRUE.equals(transactionTemplate.execute(status ->
            serveiDao.serveiHasToSendSolicitant(codigoCertificado)
       ));
 	}
    /* MOD PBL - Fi*/

	private boolean isEnabled() {
        ParametroConfiguracion enabled = transactionTemplate.execute(status ->                          /* MOD PBL */
				        parametroConfiguracionDao.select("polling.enabled")
        );                                                                                                              /* MOD PBL */
		if (enabled == null) {
			log.warn("No existe en la tabla de configuracion global el parametro polling.enabled");
			return false;
		}
		return enabled.getValor().equals("true");
	}

    private int sizeCiclo() {
        ParametroConfiguracion size = transactionTemplate.execute(status ->                             /* MOD PBL */
                        parametroConfiguracionDao.select("task.polling.size")
        );                                                                                                              /* MOD PBL */
        if (size == null) {
            log.warn("No existe en la tabla de configuracion global el parametro task.polling.size");
            log.warn("Se utilizará el valor por defecto");
            return Integer.parseInt("50");
        } else {
            try {
                return Integer.parseInt(size.getValor());
            } catch (Exception var3) {
                log.error(String.format("El parametro %s no es un valor correcto %s", "task.polling.size", size.getValor()));
                log.error("Se utiliza el valor por defecto");
                return Integer.parseInt("50");
            }
        }
    }

    /* MOD PBL - Inici */
    int diesMaxim() {
        ParametroConfiguracion param = transactionTemplate.execute(status ->
                parametroConfiguracionDao.select(PARAM_DIES_MAXIM)
        );
        if (param == null || param.getValor() == null || param.getValor().trim().isEmpty()) {
            return DIES_MAXIM_PER_DEFECTE;
        }
        try {
            int dies = Integer.parseInt(param.getValor().trim());
            if (dies > 0) {
                return dies;
            }
        } catch (NumberFormatException ignored) {
            // Es fa servir el valor per defecte
        }
        log.error(String.format("El parametro %s no es un valor correcto %s. Se utiliza el valor por defecto %d",
                PARAM_DIES_MAXIM, param.getValor(), DIES_MAXIM_PER_DEFECTE));
        return DIES_MAXIM_PER_DEFECTE;
    }

    static String missatgeTempsMaximSuperat(int diesMaxim, String darrerError) {
        return limitarError(String.format(
                "Superado el tiempo maximo de sondeo (%d dias desde la peticion). Ultimo error: %s",
                diesMaxim, darrerError));
    }

    /**
     * Si després d'un error la petició s'hauria de tornar a consultar (0002) però ja fa més dies dels
     * configurats que es va fer, passa a error de sistema (0502) i no es torna a consultar més.
     */
    private void aplicarTempsMaxim(PeticionRespuesta peticio, Exception e) {
        if (!"0002".equals(peticio.getEstado()) || peticio.getFechaPeticion() == null) {
            return;
        }
        int diesMaxim = diesMaxim();
        if (peticio.getFechaPeticion().getTime() >= System.currentTimeMillis() - diesMaxim * DIA_MS) {
            return;
        }
        log.warn(String.format("La peticion %s supera el tiempo maximo de sondeo (%d dias). Se marca como erronea.",
                peticio.getIdPeticion(), diesMaxim));
        peticio.setEstado("0502");
        peticio.setError(missatgeTempsMaximSuperat(diesMaxim, String.valueOf(e)));
        peticio.setTer(null);
    }
    /* MOD PBL - Fi */

    private void handleErrorPeticion(PeticionRespuesta peticionRespuesta, Exception e) {
        log.error("=========================================================");
        log.error("Error al procesar la peticion asincrona");
        log.error("IdPeticion: " + peticionRespuesta.getIdPeticion());
        log.error("ID Certificado: " + peticionRespuesta.getServicio().getId());
        log.error("Mensaje: " + e.getMessage());
        log.error("StackTrace", e);
        log.error("=========================================================");

        try {
            PeticionRespuesta peticionRespuestaaux = this.peticionRespuestaDao.select(peticionRespuesta.getIdPeticion());
            if (e instanceof ScspException) {
                ScspException se = (ScspException)e;
                if (se.getScspCode().equals("0002")) {
                    log.warn("La excepción recibida posee estado 0002, implica un error en comunicaciones y reseteo posterior de estado.");
                } else {
                    peticionRespuestaaux.setError(limitarError(se.getMessage()));                               /* MOD PBL */
                }

                peticionRespuestaaux.setEstado(se.getScspCode());
            } else {
                // MOD PBL: abans només es desava "0502" com a error i la petició es quedava en sondeig (0004)
                // per sempre. Ara es torna a posar en procés per tornar-la a consultar d'aquí a una estona.
                peticionRespuestaaux.setError(limitarError("0502 Error de sistema: " + e));                     /* MOD PBL */
                peticionRespuestaaux.setEstado("0002");                                                         /* MOD PBL */
                peticionRespuestaaux.setTer(new Date(System.currentTimeMillis() + TEMPS_REINTENT_ERROR_MS));    /* MOD PBL */
            }
            aplicarTempsMaxim(peticionRespuestaaux, e);                                                         /* MOD PBL */

            this.peticionRespuestaDao.save(peticionRespuestaaux);
        } catch (Exception ex) {                                                                                        /* MOD PBL: abans només ScspException */
            log.error("=========================================================");
            log.error("Error al actualizar en base de datos el estado de error de la peticion: ");
            log.error(ex);
            log.error("=========================================================");
        }

    }

}
