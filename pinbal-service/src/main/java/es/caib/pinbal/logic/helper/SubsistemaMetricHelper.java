package es.caib.pinbal.logic.helper;

import com.codahale.metrics.Counter;
import com.codahale.metrics.MetricRegistry;
import com.codahale.metrics.Timer;
import es.caib.comanda.model.server.monitoring.*;
import es.caib.pinbal.plugin.CalculEstatSalut;
import es.caib.pinbal.plugin.LastRequestsFifo;
import lombok.Builder;
import lombok.Getter;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.concurrent.TimeUnit;

//@Component
//@RequiredArgsConstructor
public class SubsistemaMetricHelper {


    private static final MetricRegistry registry = new MetricRegistry();
    private static MetricRegistry localRegistry = new MetricRegistry();

    private static final Map<String, Metrics> subsistemes = new HashMap<>();
    private static final Map<String, Metrics> servei = new HashMap<>();
    private static final Map<String, Metrics> backoffice = new HashMap<>();
    // Darreres peticions de cada integració agregada (tots els serveis SCSP / totes les aplicacions client)
    private static LastRequestsFifo darreresPeticionsServeis = CalculEstatSalut.novaFinestraDarreresPeticions();
    private static LastRequestsFifo darreresPeticionsBackoffice = CalculEstatSalut.novaFinestraDarreresPeticions();
    static {
        for (SubsistemesEnum s : SubsistemesEnum.values()) {
            getSubsistema(s.name());
        }
    }


    @Getter
    public enum SubsistemesEnum {
        CWS("Consulta web síncrona", true, false),
        CRS("Consulta REST síncrona", true, true),
        CWA("Consulta web asíncrona", false, false),
        CRA("Consulta REST asíncrona", false, true),
        JUS("Generar justificant", false, false);

        private final String nom;
        private final boolean sistemaCritic;
        // Entrades de les API de recobriment (REST v1, REST v2 i SOAP): són les úniques que fan les
        // aplicacions client. Les consultes web i els justificants no les compten com a "Aplicacions client".
        private final boolean entradaAplicacioClient;

        SubsistemesEnum(String nom, boolean sistemaCritic, boolean entradaAplicacioClient) {
            this.nom = nom;
            this.sistemaCritic = sistemaCritic;
            this.entradaAplicacioClient = entradaAplicacioClient;
        }

        static boolean isEntradaAplicacioClient(String codi) {
            SubsistemesEnum subsistema = valueOfCodi(codi);
            return subsistema != null && subsistema.entradaAplicacioClient;
        }

        public static SubsistemesEnum valueOfCodi(String codi) {
            for (SubsistemesEnum subsistema : SubsistemesEnum.values()) {
                if (subsistema.name().equals(codi)) {
                    return subsistema;
                }
            }
            return null;
        }
    }

    @Getter
    private static class Metrics {
        private String nom;
        private Timer timerOkGlobal;
        private Counter counterErrorGlobal;
        private Timer timerOkLocal;
        private Counter counterErrorLocal;
        // FIFO de les darreres CalculEstatSalut.MIN_PETICIONS peticions
        private final LastRequestsFifo lastRequestsFifo = CalculEstatSalut.novaFinestraDarreresPeticions();

        public Metrics(String nom) {
            this.nom = nom;
            // Globals al registry principal (si disponible)
            this.timerOkGlobal = registry.timer("subsistema." + nom);
            this.counterErrorGlobal = registry.counter("subsistema." + nom + ".errors");

            // Locals per a salut
            this.timerOkLocal = localRegistry.timer("subsistema." + nom + ".local");
            this.counterErrorLocal = localRegistry.counter("subsistema." + nom + ".local.errors");
        }

        // Registra el resultat d'una petició al FIFO de les darreres peticions
        private void recordOutcome(boolean ok) {
            this.lastRequestsFifo.add(ok);
        }

        public void addSuccess(Long duracio) {
            this.timerOkGlobal.update(duracio, TimeUnit.MILLISECONDS);
            this.timerOkLocal.update(duracio, TimeUnit.MILLISECONDS);
            recordOutcome(true);
        }

        public void addError() {
            this.counterErrorGlobal.inc();
            this.counterErrorLocal.inc();
            recordOutcome(false);
        }

        public void resetLocalTimers() {
            // Reinicia els comptadors locals del període
            localRegistry.remove("subsistema." + nom + ".local");
            localRegistry.remove("subsistema." + nom + ".local.errors");
            this.timerOkLocal = localRegistry.timer("subsistema." + nom + ".local");
            this.counterErrorLocal = localRegistry.counter("subsistema." + nom + ".local.errors");
        }

        public EstatSalutEnum getEstatPeriode() {
            return CalculEstatSalut.calculaEstat(nom, getPeriodeSuccess(), getPeriodeError(), lastRequestsFifo);
        }

        public int getPeriodeMean() {
            return (int) this.timerOkLocal.getMeanRate();
        }

        public long getPeriodeSuccess() {
            return this.timerOkLocal.getCount();
        }

        public long getPeriodeError() {
            return this.counterErrorLocal.getCount();
        }

        public int getTotalMean() {
            return (int) this.timerOkGlobal.getMeanRate();
        }

        public long getTotalSuccess() {
            return this.timerOkGlobal.getCount();
        }

        public long getTotalError() {
            return this.counterErrorGlobal.getCount();
        }

    }


    @PostConstruct
    public void init() {
        for (SubsistemesEnum s : SubsistemesEnum.values()) {
			getSubsistema(s.name());
        }
    }

	protected static Metrics getSubsistema(String subsistema) {
		return getMetrica(subsistemes, subsistema);
	}
	protected static Metrics getServei(String subsistema) {
		return getMetrica(servei, subsistema);
	}
	protected static Metrics getBackoffice(String subsistema) {
		return getMetrica(backoffice, subsistema);
	}

	private static Metrics getMetrica(Map<String, Metrics> map, String subsistema) {
        Metrics metrica = map.get(subsistema);
        if (metrica == null) {
            metrica = new Metrics(subsistema);
            map.put(subsistema, metrica);
        }

        return metrica;
    }

    /** Elimina totes les mètriques i torna a l'estat inicial. Només per a les proves. */
    static synchronized void reiniciaMetriques() {
        registry.removeMatching(com.codahale.metrics.MetricFilter.ALL);
        localRegistry.removeMatching(com.codahale.metrics.MetricFilter.ALL);
        subsistemes.clear();
        servei.clear();
        backoffice.clear();
        darreresPeticionsServeis = CalculEstatSalut.novaFinestraDarreresPeticions();
        darreresPeticionsBackoffice = CalculEstatSalut.novaFinestraDarreresPeticions();
        for (SubsistemesEnum s : SubsistemesEnum.values()) {
            getSubsistema(s.name());
        }
    }

    private static void resetLocalTimers(boolean sub) {
		Map<String, Metrics> METRICS = new HashMap<>();
		if (sub) {
			METRICS.putAll(subsistemes);
		} else {
			METRICS.putAll(servei);
			METRICS.putAll(backoffice);
		}

        for (Map.Entry<String, Metrics> metricaEntry : METRICS.entrySet()) {
			metricaEntry.getValue().resetLocalTimers();
        }
    }

    /**
     * Usuari que fa la petició, per registrar-lo com a aplicació client (CLI). Retorna null si no hi ha
     * usuari autenticat (per exemple, a les tasques programades), i llavors no es registra cap client.
     */
    private static String getUsuariAutenticat() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication instanceof AnonymousAuthenticationToken) {
            return null;
        }
        return authentication.getName();
    }

    public static void addSuccessOperation(String subsistema, long duracio) {
        addSuccessOperation(subsistema, null, duracio);
    }

    public static void addSuccessOperation(String subsistema, String servei, long duracio) {
		getSubsistema(subsistema).addSuccess(duracio);
        if (servei != null && !servei.trim().isEmpty()) {
            getServei(servei).addSuccess(duracio);
            darreresPeticionsServeis.add(true);
        }

		String user = SubsistemesEnum.isEntradaAplicacioClient(subsistema) ? getUsuariAutenticat() : null;
		if (user != null && !user.trim().isEmpty()) {
			getBackoffice(user).addSuccess(duracio);
			darreresPeticionsBackoffice.add(true);
		}
    }

    public static void addErrorOperation(String subsistema) {
		addErrorOperation(subsistema, null);
    }

    public static void addErrorOperation(String subsistema, String servei) {
		getSubsistema(subsistema).addError();
        if (servei != null && !servei.trim().isEmpty()) {
            getServei(servei).addError();
            darreresPeticionsServeis.add(false);
        }

		String user = SubsistemesEnum.isEntradaAplicacioClient(subsistema) ? getUsuariAutenticat() : null;
		if (user != null && !user.trim().isEmpty()) {
			getBackoffice(user).addError();
			darreresPeticionsBackoffice.add(false);
		}
    }


    // Obtenció de la informació de salut
    // ///////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////

    public static SubsistemesInfo getSubsistemesInfo() {
        final List<SubsistemaSalut> subsistemasSalut = getSubsistemesSalut();
        final EstatSalutEnum estatGlobal = calculateGlobalHealth(subsistemasSalut);
        return SubsistemesInfo.builder().subsistemesSalut(subsistemasSalut).estatGlobal(estatGlobal).build();
    }

    private static List<SubsistemaSalut> getSubsistemesSalut() {
        List<SubsistemaSalut> subsistemasSalut = new ArrayList<>();

        for (Map.Entry<String, Metrics> metricaEntry : subsistemes.entrySet()) {

            String subsistema = metricaEntry.getKey();
            Metrics metrica = metricaEntry.getValue();

            subsistemasSalut.add(new SubsistemaSalut()
                    .codi(subsistema)
                    .latencia(metrica.getPeriodeMean())
                    .estat(metrica.getEstatPeriode())
                    .totalOk(metrica.getTotalSuccess())
                    .totalError(metrica.getTotalError())
                    .totalTempsMig(metrica.getTotalMean())
                    .peticionsOkUltimPeriode(metrica.getPeriodeSuccess())
                    .peticionsErrorUltimPeriode(metrica.getPeriodeError())
                    .tempsMigUltimPeriode(metrica.getPeriodeMean()));
        }

        resetLocalTimers(true);
        return subsistemasSalut;
    }

    private static EstatSalutEnum calculateGlobalHealth(List<SubsistemaSalut> subsistemes) {

        // Ordre de severitat: DOWN > ERROR > DEGRADED > WARN > UP > UNKNOWN
        EstatSalutEnum estatSubsistemes = EstatSalutEnum.UNKNOWN;
        boolean anyDown = false;
        boolean anyError = false;
        boolean anyDegraded = false;
        boolean anyWarn = false;
        boolean anyUp = false;
//        boolean allCriticalDown = true;

        for (SubsistemaSalut s : subsistemes) {
            SubsistemesEnum subsistemaEnum = SubsistemesEnum.valueOfCodi(s.getCodi());
            boolean critic = subsistemaEnum != null && subsistemaEnum.isSistemaCritic();

            switch (s.getEstat()) {
                case UP:
                    anyUp = true;
//                    if (critic) allCriticalDown = false;
                    break;
                case WARN:
                    anyWarn = true;
//                    if (critic) allCriticalDown = false;
                    break;
                case DEGRADED:
                    if (critic) {
//                        allCriticalDown = false;
                        anyDegraded = true;
                    } else {
                        anyWarn = true;
                    }
                    break;
                case ERROR:
                    anyError = true;
//                    if (critic) allCriticalDown = false;
                    break;
                case DOWN:
                    if (critic) {
                        anyDown = true;
                    } else {
                        anyWarn = true;
                    }
                    break;
                default:
                    // UNKNOWN o altres
            }
        }

//        if (allCriticalDown) {
//            estatSubsistemes = EstatSalutEnum.DOWN;
//        } else
        if (anyDown || anyError) {
            estatSubsistemes = EstatSalutEnum.ERROR;
        } else if(anyDegraded) {
            estatSubsistemes =EstatSalutEnum.DEGRADED;
        } else if (anyWarn) {
            estatSubsistemes = EstatSalutEnum.WARN;
        } else if (anyUp) {
            estatSubsistemes = EstatSalutEnum.UP;
        } else {
            estatSubsistemes = EstatSalutEnum.UNKNOWN;
        }

        return estatSubsistemes;
    }

	public static Map<String, IntegracioInfo> getIntegracions() {
		Map<String, IntegracioInfo> integracions = new LinkedHashMap<>();

		integracions.put("SCSP", new IntegracioInfo("SCSP", "Serveis SCSP"));
		integracions.put("CLI", new IntegracioInfo("CLI", "Aplicacions client"));
		return integracions;
	}

    public static List<IntegracioSalut> getIntegracionsSalut() {
        List<IntegracioSalut> integracionsSalut = new ArrayList<>();

		// Els comptadors del període es reinicien al final, quan ja s'han llegit les dues integracions
		IntegracioSalut integracioServei = getIntegracionSalut("SCSP", servei, darreresPeticionsServeis);
		if (integracioServei != null) {
			integracionsSalut.add(integracioServei);
		}

		IntegracioSalut integracioBackoffice = getIntegracionSalut("CLI", backoffice, darreresPeticionsBackoffice);
		if (integracioBackoffice != null) {
			integracionsSalut.add(integracioBackoffice);
		}

        resetLocalTimers(false);
        return integracionsSalut;
    }
    private static IntegracioSalut getIntegracionSalut(String codi, Map<String, Metrics> map, LastRequestsFifo darreresPeticions) {
        IntegracioSalut integracioSalut = null;
		Map<String, IntegracioPeticions> peticionsMap = new HashMap<>();
		var totalOk = 0L;
		var totalError = 0L;
		var peticionsOkUltimPeriode = 0L;
		var peticionsErrorUltimPeriode = 0L;
		var totalTempsMig = 0;
		var tempsMigUltimPeriode = 0;

        for (Map.Entry<String, Metrics> metricaEntry : map.entrySet()) {
            String integracio = metricaEntry.getKey();
            Metrics metrica = metricaEntry.getValue();

            IntegracioPeticions integracioPeticions = new IntegracioPeticions()
                    .totalOk(metrica.getTotalSuccess())
                    .totalError(metrica.getTotalError())
                    .totalTempsMig(metrica.getTotalMean())
                    .peticionsOkUltimPeriode(metrica.getPeriodeSuccess())
                    .peticionsErrorUltimPeriode(metrica.getPeriodeError())
                    .tempsMigUltimPeriode(metrica.getPeriodeMean());

			peticionsMap.put(integracio, integracioPeticions);
			totalOk += integracioPeticions.getTotalOk();
			totalError += integracioPeticions.getTotalError();
			peticionsOkUltimPeriode += integracioPeticions.getPeticionsOkUltimPeriode();
			peticionsErrorUltimPeriode += integracioPeticions.getPeticionsErrorUltimPeriode();
			totalTempsMig += integracioPeticions.getTotalTempsMig();
			tempsMigUltimPeriode += integracioPeticions.getTempsMigUltimPeriode();
        }

		if (!peticionsMap.isEmpty()) {
			var peticions = new IntegracioPeticions()
				.totalOk(totalOk)
				.totalError(totalError)
				.peticionsOkUltimPeriode(peticionsOkUltimPeriode)
				.totalTempsMig(totalTempsMig)
				.peticionsErrorUltimPeriode(peticionsErrorUltimPeriode)
				.peticionsPerEntorn(peticionsMap)
				.tempsMigUltimPeriode(tempsMigUltimPeriode);

			EstatSalutEnum estat = CalculEstatSalut.calculaEstat(codi, peticionsOkUltimPeriode, peticionsErrorUltimPeriode, darreresPeticions);

			integracioSalut = new IntegracioSalut()
				.codi(codi)
				.estat(estat)
				.peticions(peticions);
		}

        return integracioSalut;
    }

    private static boolean isSubsistema(String codi) {
        return SubsistemesEnum.valueOfCodi(codi) != null;
    }

    @Getter
    @Builder
    public static class SubsistemesInfo {
        private final List<SubsistemaSalut> subsistemesSalut;
        private final EstatSalutEnum estatGlobal;
    }

}
