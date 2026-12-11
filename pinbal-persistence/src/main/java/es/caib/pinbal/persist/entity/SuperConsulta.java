package es.caib.pinbal.persist.entity;

import es.caib.pinbal.logic.intf.dto.ConsultaDto;
import es.caib.pinbal.logic.intf.dto.EstatTipus;
import es.caib.pinbal.logic.intf.dto.JustificantEstat;
import es.caib.pinbal.persist.audit.PinbalConsultaAuditable;
import es.caib.pinbal.persist.base.entity.EntityToStringHelper;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import javax.persistence.*;
import java.util.Date;

@Getter
@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
public abstract class SuperConsulta extends PinbalConsultaAuditable<Long> implements IConsulta {

    public static final int ERROR_SCSP_MAX_LENGTH = 4000;
    public static final int ERROR_JUSTIFICANT_MAX_LENGTH = 2000;

    @Column(name = "peticion_id", length = 26, nullable = false)
    protected String scspPeticionId;
    @Column(name = "solicitud_id", length = 64, nullable = false)
    protected String scspSolicitudId;

    @Column(name = "departament", length = 250, nullable = false)
    protected String departamentNom;

    @Column(name = "funcionari_nom", length = 128)
    protected String funcionariNom;
    @Column(name = "funcionari_docnum", length = 16)
    protected String funcionariDocumentNum;
    @Column(name = "titular_doctip", length = 16, nullable = false)
    protected String titularDocumentTipus;
    @Column(name = "titular_docnum", length = 14, nullable = false)
    protected String titularDocumentNum;
    @Column(name = "titular_nom", length = 40)
    protected String titularNom;
    @Column(name = "titular_lling1", length = 40)
    protected String titularLlinatge1;
    @Column(name = "titular_lling2", length = 40)
    protected String titularLlinatge2;
    @Column(name = "titular_nomcomplet", length = 122)
    protected String titularNomComplet;

    @Column(name = "finalitat", length = 250)
    protected String finalitat;
    @Column(name = "consentiment")
    protected ConsultaDto.Consentiment consentiment;
    @Column(name = "expedient_id", length = 25)
    protected String expedientId;
    @Column(name = "dades_especifiques")
    @Lob
    protected String dadesEspecifiques;

    @Column(name = "estat", nullable = false)
    protected EstatTipus estat;

    @Column(name = "error", length = ERROR_SCSP_MAX_LENGTH)
    protected String error;

    @Column(name = "recobriment")
    protected boolean recobriment = false;
    @Column(name = "multiple")
    protected boolean multiple = false;

    @Column(name = "justificant_estat", nullable = false)
    protected JustificantEstat justificantEstat = JustificantEstat.PENDENT;
    @Column(name = "custodiat")
    protected boolean custodiat = false;
    @Column(name = "custodia_id", length = 255)
    protected String custodiaId;
    @Column(name = "custodia_url", length = 255)
    protected String custodiaUrl;
    @Column(name = "justificant_error", length = ERROR_JUSTIFICANT_MAX_LENGTH)
    protected String justificantError;
    @Column(name = "arxiu_expedient_uuid", length = 100)
    protected String arxiuExpedientUuid;
    @Column(name = "arxiu_document_uuid", length = 100)
    protected String arxiuDocumentUuid;
    @Column(name = "arxiu_expedient_tancat")
    protected boolean arxiuExpedientTancat = false;
    @Column(name = "app_guarda_just_arx", nullable = false)
    // Indica que el justificant el gestiona l'aplicació que ha fet la petició
    // a través de recobriment: PINBAL no el desa a l'arxiu, sinó que el genera
    // i el firma sota demanda. Si és false, PINBAL desa el justificant a l'arxiu.
    protected boolean justificantGestionatPerAplicacio = false;

    @Column(name = "der")
    @Temporal(TemporalType.TIMESTAMP)
    protected Date dataEsperadaResposta;

//    @ManyToOne(optional=true, fetch = FetchType.LAZY)
//    @JoinColumn(
//            name = "pare_id",
//            foreignKey = @ForeignKey(name = "pbl_consultah_pare_fk"))
//    private SuperConsulta pare;
//
//    @OneToMany(mappedBy = "pare", cascade = {CascadeType.ALL})
//    @OrderBy("scspSolicitudId asc")
//    private List<SuperConsulta> fills = new ArrayList<>();

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(
            name = "procserv_id",
            foreignKey = @ForeignKey(name = "pbl_procserv_consulta_fk"))
    protected ProcedimentServei procedimentServei;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(
            name = "procediment_id",
            foreignKey = @ForeignKey(name = "pbl_consultah_proced_fk"))
    protected Procediment procediment;

    @Column(name = "servei_codi", length = 64)
    protected String serveiCodi;

    @ManyToOne(optional = true, fetch = FetchType.LAZY)
    @JoinColumn(
            name = "servei_codi",
            referencedColumnName = "CODCERTIFICADO",
            insertable = false, updatable = false,
            foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
    protected Servei serveiScsp;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(
            name = "entitat_id",
            foreignKey = @ForeignKey(name = "pbl_consultah_entitat_fk"))
    protected Entitat entitat;

    @ManyToOne(optional = true, fetch = FetchType.LAZY)
    @JoinColumns(
            value = {
                    @JoinColumn(name = "peticion_id", referencedColumnName = "idpeticion", insertable = false, updatable = false),
                    @JoinColumn(name = "solicitud_id", referencedColumnName = "idsolicitud", insertable = false, updatable = false)
            },
            foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
    protected Transmision transmision;

    public String getTitularNomSencer() {
        if (!StringUtils.isBlank(this.titularNomComplet))
            return this.titularNomComplet;

        String nomSencer = "";
        if (!StringUtils.isBlank(this.titularNom)) {
            nomSencer += this.titularNom;
        }
        if (!StringUtils.isBlank(this.titularLlinatge1)) {
            nomSencer += (nomSencer.length() > 0 ? " " : "") + this.titularLlinatge1;
        }
        if (!StringUtils.isBlank(this.titularLlinatge2)) {
            nomSencer += (nomSencer.length() > 0 ? " " : "") + this.titularLlinatge2;
        }
        return nomSencer;
    }

    @Version
    protected long version = 0;

    /**
     * Codi de l'usuari de creació tal com està desat a la columna, encara que l'usuari ja no
     * existeixi (veure PinbalConsultaAuditable). Només lectura: es gestiona amb createdBy.
     */
    @Column(name = "createdby_codi", insertable = false, updatable = false)
    protected String createdByCodi;

    public Long getProcedimentId() {
        return procediment.getId();
    }
    public String getProcedimentNom() {
        return procediment.getNom();
    }
    public Long getEntitatId() {
        return entitat.getId();
    }
    public String getEntitatNom() {
        return entitat.getNom();
    }
    public String getEntitatCif() {
        return entitat.getCif();
    }
    public String getServeiDescriptio() {
        return serveiScsp.getDescripcio();
    }

    public void updateJustificantEstat(
            JustificantEstat justificantEstat,
            boolean custodiat,
            String custodiaId,
            String custodiaUrl,
            String justificantError,
            String arxiuExpedientUuid,
            String arxiuDocumentUuid) {
        this.justificantEstat = justificantEstat;
        this.custodiat = custodiat;
        this.custodiaId = custodiaId;
        this.custodiaUrl = custodiaUrl;
        if (justificantError != null && justificantError.length() > ERROR_JUSTIFICANT_MAX_LENGTH) {
            String tokenFinal = " [...]";
            this.justificantError = justificantError.substring(0, (ERROR_JUSTIFICANT_MAX_LENGTH - tokenFinal.length() - 2)) + tokenFinal;
        } else {
            this.justificantError = justificantError;
        }
        this.arxiuExpedientUuid = arxiuExpedientUuid;
        this.arxiuDocumentUuid = arxiuDocumentUuid;
    }

    public void updateJustificantGestionatPerAplicacio(boolean justificantGestionatPerAplicacio) {
        this.justificantGestionatPerAplicacio = justificantGestionatPerAplicacio;
    }

    public void updateArxiuExpedientUuid(String arxiuExpedientUuid) {
        this.arxiuExpedientUuid = arxiuExpedientUuid;
    }

    public void updateArxiuDocumentUuid(String arxiuDocumentUuid) {
        this.arxiuDocumentUuid = arxiuDocumentUuid;
    }

    /**
     * Crea el ToStringBuilder amb els atributs comuns de les consultes perquè
     * les subclasses hi afegeixin els seus abans de generar el toString.
     *
     * @return el ToStringBuilder amb els atributs comuns.
     */
    protected ToStringBuilder crearToStringBuilder() {
        return new ToStringBuilder(this, ToStringStyle.SHORT_PREFIX_STYLE)
                .append("id", getId())
                .append("scspPeticionId", scspPeticionId)
                .append("scspSolicitudId", scspSolicitudId)
                .append("departamentNom", departamentNom)
                .append("funcionariNom", funcionariNom)
                .append("funcionariDocumentNum", funcionariDocumentNum)
                .append("titularDocumentTipus", titularDocumentTipus)
                .append("titularDocumentNum", titularDocumentNum)
                .append("titularNom", titularNom)
                .append("titularLlinatge1", titularLlinatge1)
                .append("titularLlinatge2", titularLlinatge2)
                .append("titularNomComplet", titularNomComplet)
                .append("finalitat", finalitat)
                .append("consentiment", consentiment)
                .append("expedientId", expedientId)
                .append("dadesEspecifiques.length", EntityToStringHelper.longitud(dadesEspecifiques))
                .append("estat", estat)
                .append("error", error)
                .append("recobriment", recobriment)
                .append("multiple", multiple)
                .append("justificantEstat", justificantEstat)
                .append("custodiat", custodiat)
                .append("custodiaId", custodiaId)
                .append("custodiaUrl", custodiaUrl)
                .append("justificantError", justificantError)
                .append("arxiuExpedientUuid", arxiuExpedientUuid)
                .append("arxiuDocumentUuid", arxiuDocumentUuid)
                .append("arxiuExpedientTancat", arxiuExpedientTancat)
                .append("justificantGestionatPerAplicacio", justificantGestionatPerAplicacio)
                .append("dataEsperadaResposta", dataEsperadaResposta)
                .append("procedimentServei.id", EntityToStringHelper.identificador(procedimentServei, ProcedimentServei::getId))
                .append("procediment.id", EntityToStringHelper.identificador(procediment, Procediment::getId))
                .append("serveiCodi", serveiCodi)
                .append("entitat.id", EntityToStringHelper.identificador(entitat, Entitat::getId))
                .append("version", version);
    }
}
