/**
 *
 */
package es.caib.pinbal.logic.service;

import es.caib.pinbal.client.procediments.ProcedimentBasic;
import es.caib.pinbal.client.recobriment.model.ScspAtributos;
import es.caib.pinbal.client.recobriment.model.ScspConfirmacionPeticion;
import es.caib.pinbal.client.recobriment.model.ScspDatosGenericos;
import es.caib.pinbal.client.recobriment.model.ScspEmisor;
import es.caib.pinbal.client.recobriment.model.ScspEstado;
import es.caib.pinbal.client.recobriment.model.ScspFuncionario;
import es.caib.pinbal.client.recobriment.model.ScspJustificante;
import es.caib.pinbal.client.recobriment.model.ScspPeticion;
import es.caib.pinbal.client.recobriment.model.ScspProcedimiento;
import es.caib.pinbal.client.recobriment.model.ScspRespuesta;
import es.caib.pinbal.client.recobriment.model.ScspSolicitante;
import es.caib.pinbal.client.recobriment.model.ScspSolicitante.ScspConsentimiento;
import es.caib.pinbal.client.recobriment.model.ScspSolicitud;
import es.caib.pinbal.client.recobriment.model.ScspTitular;
import es.caib.pinbal.client.recobriment.model.ScspTitular.ScspTipoDocumentacion;
import es.caib.pinbal.client.recobriment.model.ScspTransmision;
import es.caib.pinbal.client.recobriment.model.ScspTransmisionDatos;
import es.caib.pinbal.client.recobriment.v2.DadaEspecifica;
import es.caib.pinbal.client.recobriment.v2.DadaEspecificaBasic;
import es.caib.pinbal.client.recobriment.v2.DadaTipusEnum;
import es.caib.pinbal.client.recobriment.v2.EstatEnum;
import es.caib.pinbal.client.recobriment.v2.GrupDadesEspecifiques;
import es.caib.pinbal.client.recobriment.v2.PeticioAsincrona;
import es.caib.pinbal.client.recobriment.v2.PeticioConfirmacioAsincrona;
import es.caib.pinbal.client.recobriment.v2.PeticioRespostaAsincrona;
import es.caib.pinbal.client.recobriment.v2.PeticioRespostaSincrona;
import es.caib.pinbal.client.recobriment.v2.PeticioSincrona;
import es.caib.pinbal.client.recobriment.v2.Regla;
import es.caib.pinbal.client.recobriment.v2.Validacio;
import es.caib.pinbal.client.recobriment.v2.ValorEnum;
import es.caib.pinbal.client.serveis.ServeiBasic;
import es.caib.pinbal.logic.helper.PluginHelper;
import es.caib.pinbal.logic.helper.RecobrimentHelper;
import es.caib.pinbal.logic.helper.RecobrimentV2Helper;
import es.caib.pinbal.logic.helper.ServeiHelper;
import es.caib.pinbal.logic.intf.dto.ArbreDto;
import es.caib.pinbal.logic.intf.dto.DadaEspecificaDto;
import es.caib.pinbal.logic.intf.dto.EstatTipus;
import es.caib.pinbal.logic.intf.dto.IdiomaEnumDto;
import es.caib.pinbal.logic.intf.dto.JustificantDto;
import es.caib.pinbal.logic.intf.dto.NodeDto;
import es.caib.pinbal.logic.intf.dto.ServeiCampDto;
import es.caib.pinbal.logic.intf.dto.regles.ModificatEnum;
import es.caib.pinbal.logic.intf.service.DadesExternesService;
import es.caib.pinbal.logic.intf.service.RecobrimentService;
import es.caib.pinbal.logic.intf.service.ServeiService;
import es.caib.pinbal.logic.intf.service.exception.AccessDenegatException;
import es.caib.pinbal.logic.intf.service.exception.ConsultaNotFoundException;
import es.caib.pinbal.logic.intf.service.exception.EntitatNotFoundException;
import es.caib.pinbal.logic.intf.service.exception.JustificantGeneracioException;
import es.caib.pinbal.logic.intf.service.exception.ProcedimentNotFoundException;
import es.caib.pinbal.logic.intf.service.exception.RecobrimentScspException;
import es.caib.pinbal.logic.intf.service.exception.RecobrimentLimitSuperatException;
import es.caib.pinbal.logic.intf.service.exception.RecobrimentScspValidationException;
import es.caib.pinbal.logic.intf.service.exception.ServeiCampNotFoundException;
import es.caib.pinbal.logic.intf.service.exception.ServeiNotFoundException;
import es.caib.pinbal.logic.intf.service.exception.ServeiRespostaNotFoundException;
import es.caib.pinbal.persist.entity.Entitat;
import es.caib.pinbal.persist.entity.Procediment;
import es.caib.pinbal.persist.entity.ServeiCamp;
import es.caib.pinbal.persist.entity.ServeiCamp.ServeiCampTipus;
import es.caib.pinbal.persist.entity.ServeiCampGrup;
import es.caib.pinbal.persist.entity.ServeiConfig;
import es.caib.pinbal.persist.entity.Servei;
import es.caib.pinbal.persist.entity.ServeiRegla;
import es.caib.pinbal.persist.entity.SuperConsulta;
import es.caib.pinbal.persist.repository.ConsultaRepository;
import es.caib.pinbal.persist.repository.EntitatRepository;
import es.caib.pinbal.persist.repository.HistoricConsultaRepository;
import es.caib.pinbal.persist.repository.ProcedimentRepository;
import es.caib.pinbal.persist.repository.ServeiCampGrupRepository;
import es.caib.pinbal.persist.repository.ServeiCampRepository;
import es.caib.pinbal.persist.repository.ServeiConfigRepository;
import es.caib.pinbal.persist.repository.ServeiReglaRepository;
import es.caib.pinbal.persist.repository.ServeiRepository;
import es.caib.pinbal.plugin.dadescomuns.Municipi;
import es.caib.pinbal.plugin.dadescomuns.Pais;
import es.caib.pinbal.plugin.dadescomuns.Provincia;
import es.caib.pinbal.scsp.ScspHelper;
import es.caib.pinbal.scsp.XmlHelper;
import es.caib.pinbal.scsp.tree.Tree;
import es.scsp.bean.common.confirmacion.ConfirmacionPeticion;
import es.scsp.bean.common.peticion.Atributos;
import es.scsp.bean.common.peticion.Consentimiento;
import es.scsp.bean.common.peticion.DatosGenericos;
import es.scsp.bean.common.peticion.Emisor;
import es.scsp.bean.common.peticion.Estado;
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
import es.scsp.bean.common.respuesta.TransmisionDatos;
import es.scsp.common.exceptions.ScspException;
import es.scsp.common.utils.DateUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.MessageSource;
import org.springframework.context.MessageSourceAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Implementació dels mètodes per a fer peticions al recobriment SCSP.
 *
 * @author Limit Tecnologies <limit@limit.es>
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class RecobrimentServiceImpl implements RecobrimentService, ApplicationContextAware, MessageSourceAware {

    private final ConsultaRepository consultaRepository;
    private final EntitatRepository entitatRepository;
    private final HistoricConsultaRepository historicConsultaRepository;
    private final ProcedimentRepository procedimentRepository;
    private final ServeiCampRepository serveiCampRepository;
    private final ServeiCampGrupRepository serveiCampGrupRepository;
    private final ServeiConfigRepository serveiConfigRepository;
    private final ServeiReglaRepository serveiReglaRepository;
    private final ServeiRepository serveiRepository;

    private final PluginHelper pluginHelper;
    private final RecobrimentHelper recobrimentHelper;
    private final RecobrimentV2Helper recobrimentV2Helper;
    private final ServeiHelper serveiHelper;

    private final DadesExternesService dadesExternesService;
    private final ServeiService serveiService;

    private ApplicationContext applicationContext;
    private MessageSource messageSource;
    private ScspHelper scspHelper;

    @Override
	public void setApplicationContext(
			ApplicationContext applicationContext) throws BeansException {
		this.applicationContext = applicationContext;
	}

	@Override
	public void setMessageSource(MessageSource messageSource) {
		this.messageSource = messageSource;
	}


    @Override
    public ScspRespuesta peticionSincrona(
            ScspPeticion peticion) throws RecobrimentScspException {
        try {
            return toScspRespuesta(
                    recobrimentHelper.peticionSincrona(
                            toPeticion(peticion, false),
                            recobrimentHelper.isJustificantGestionatPerAplicacioUsuariActual()));
        } catch (ScspException ex) {
            if (RecobrimentHelper.ERROR_CODE_LIMIT_SUPERAT.equals(ex.getScspCode())) {
                throw new RecobrimentLimitSuperatException(
                        ex.getMessage(),
                        ex);
            } else if (RecobrimentHelper.ERROR_CODE_SCSP_VALIDATION.equals(ex.getScspCode())) {
                throw new RecobrimentScspValidationException(
                        ex.getMessage(),
                        ex);
            } else {
                throw new RecobrimentScspException(
                        ex.getMessage(),
                        ex);
            }
        } catch (TransformerException ex) {
            throw new RecobrimentScspException(
                    ex.getMessage(),
                    ex);
        } catch (ParserConfigurationException ex) {
            throw new RecobrimentScspException(
                    ex.getMessage(),
                    ex);
        } catch (SAXException ex) {
            throw new RecobrimentScspException(
                    ex.getMessage(),
                    ex);
        } catch (IOException ex) {
            throw new RecobrimentScspException(
                    ex.getMessage(),
                    ex);
        }
    }

    @Override
    public ScspConfirmacionPeticion peticionAsincrona(
            ScspPeticion peticion) throws RecobrimentScspException {
        try {
            return toScspConfirmacionPeticion(
                    recobrimentHelper.peticionAsincrona(
                            toPeticion(peticion, true),
                            recobrimentHelper.isJustificantGestionatPerAplicacioUsuariActual()));
        } catch (ScspException ex) {
            if (RecobrimentHelper.ERROR_CODE_LIMIT_SUPERAT.equals(ex.getScspCode())) {
                throw new RecobrimentLimitSuperatException(
                        ex.getMessage(),
                        ex);
            }
            throw new RecobrimentScspException(
                    ex.getMessage(),
                    ex);
        } catch (ParserConfigurationException ex) {
            throw new RecobrimentScspException(
                    ex.getMessage(),
                    ex);
        } catch (SAXException ex) {
            throw new RecobrimentScspException(
                    ex.getMessage(),
                    ex);
        } catch (IOException ex) {
            throw new RecobrimentScspException(
                    ex.getMessage(),
                    ex);
        }
    }

    @Override
    public ScspRespuesta getRespuesta(
            String idPeticion) throws RecobrimentScspException {
        try {
            return toScspRespuesta(
                    recobrimentHelper.getRespuesta(idPeticion));
        } catch (TransformerException ex) {
            throw new RecobrimentScspException(
                    ex.getMessage(),
                    ex);
        } catch (ScspException ex) {
            throw new RecobrimentScspException(
                    ex.getMessage(),
                    ex);
        }
    }

    @Override
    public ScspJustificante getJustificante(
            String idPeticion,
            String idSolicitud) throws RecobrimentScspException {
        try {
            JustificantDto justificant = recobrimentHelper.getJustificante(idPeticion, idSolicitud, false, true);
            ScspJustificante justificante = new ScspJustificante();
            justificante.setNom(justificant.getNom());
            justificante.setContentType(justificant.getContentType());
            justificante.setContingut(justificant.getContingut());
            return justificante;
        } catch (ScspException ex) {
            throw new RecobrimentScspException(
                    ex.getMessage(),
                    ex);
        }
    }

    @Override
    public ScspJustificante getJustificanteImprimible(String idPeticion, String idSolicitud) throws RecobrimentScspException {
        try {
            JustificantDto justificant = recobrimentHelper.getJustificante(idPeticion, idSolicitud, true, true);
            ScspJustificante justificante = new ScspJustificante();
            justificante.setNom(justificant.getNom());
            justificante.setContentType(justificant.getContentType());
            justificante.setContingut(justificant.getContingut());
            return justificante;
        } catch (ScspException ex) {
            throw new RecobrimentScspException(
                    ex.getMessage(),
                    ex);
        }
    }

    @Override
    public String getJustificanteCsv(String idPeticion, String idSolicitud) throws RecobrimentScspException {
        try {
            JustificantDto justificant = recobrimentHelper.getJustificante(idPeticion, idSolicitud, true, false);
            return justificant.getArxiuCsv();
        } catch (ScspException ex) {
            throw new RecobrimentScspException(
                    ex.getMessage(),
                    ex);
        }
    }

    @Override
    public String getJustificanteUuid(String idPeticion, String idSolicitud) throws RecobrimentScspException {
        try {
            JustificantDto justificant = recobrimentHelper.getJustificante(idPeticion, idSolicitud, false, false);
            return justificant.getArxiuUuid();
        } catch (ScspException ex) {
            throw new RecobrimentScspException(
                    ex.getMessage(),
                    ex);
        }
    }

    private static boolean isLimitSuperat(Exception ex) {
        return ex instanceof ScspException
                && RecobrimentHelper.ERROR_CODE_LIMIT_SUPERAT.equals(((ScspException) ex).getScspCode());
    }

    /**
     * Amb SCSP 4 (PINBAL 1.4.x) el camp numElementos era un String i s'acceptava null. Amb SCSP 5 és
     * un int: si el client no l'envia (o l'envia buit) s'agafa el nombre de sol·licituds, igual que
     * fa pinbal-client, per mantenir la compatibilitat amb clients que no l'informen.
     */
    static int getNumElementos(ScspPeticion scspPeticion) {
        String numElementos = scspPeticion.getAtributos() != null ? scspPeticion.getAtributos().getNumElementos() : null;
        int numSolicitudes = scspPeticion.getSolicitudes() != null ? scspPeticion.getSolicitudes().size() : 0;
        return RecobrimentHelper.parseNumElements(numElementos, numSolicitudes);
    }

    private Peticion toPeticion(ScspPeticion scspPeticion, boolean multiple) throws ParserConfigurationException, SAXException, IOException {
        if (scspPeticion != null) {
            Peticion peticion = new Peticion();
            if (scspPeticion.getAtributos() != null) {
                Atributos atributos = new Atributos();
                atributos.setIdPeticion(scspPeticion.getAtributos().getIdPeticion());
                atributos.setNumElementos(getNumElementos(scspPeticion));
                atributos.setTimeStamp(scspPeticion.getAtributos().getTimeStamp());
                atributos.setCodigoCertificado(scspPeticion.getAtributos().getCodigoCertificado());
                if (scspPeticion.getAtributos().getEstado() != null) {
                    Estado estado = new Estado();
                    estado.setCodigoEstado(scspPeticion.getAtributos().getEstado().getCodigoEstado());
                    estado.setLiteralError(scspPeticion.getAtributos().getEstado().getLiteralError());
                    estado.setCodigoEstadoSecundario(scspPeticion.getAtributos().getEstado().getCodigoEstadoSecundario());
                    estado.setTiempoEstimadoRespuesta(scspPeticion.getAtributos().getEstado().getTiempoEstimadoRespuesta());
                    atributos.setEstado(estado);
                }
                peticion.setAtributos(atributos);
            }
            if (scspPeticion.getSolicitudes() != null) {
                Solicitudes solicitudes = new Solicitudes();
                ArrayList<SolicitudTransmision> solicitudesTransmision = new ArrayList<SolicitudTransmision>();
                int index = 1;
                String timeStamp = DateUtils.parseISO8601(new Date());
                for (ScspSolicitud solicitud : scspPeticion.getSolicitudes()) {
                    SolicitudTransmision solicitudTransmision = new SolicitudTransmision();
                    if (solicitud.getDatosGenericos() != null) {
                        DatosGenericos datosGenericos = new DatosGenericos();
                        if (solicitud.getDatosGenericos().getEmisor() != null) {
                            Emisor emisor = new Emisor();
                            emisor.setNifEmisor(solicitud.getDatosGenericos().getEmisor().getNifEmisor());
                            emisor.setNombreEmisor(solicitud.getDatosGenericos().getEmisor().getNombreEmisor());
                            datosGenericos.setEmisor(emisor);
                        }
                        if (solicitud.getDatosGenericos().getSolicitante() != null) {
                            Solicitante solicitante = new Solicitante();
                            if (solicitud.getDatosGenericos().getSolicitante().getProcedimiento() != null) {
                                Procedimiento procedimiento = new Procedimiento();
                                procedimiento.setCodProcedimiento(
                                        solicitud.getDatosGenericos().getSolicitante().getProcedimiento().getCodProcedimiento());
                                procedimiento.setNombreProcedimiento(
                                        solicitud.getDatosGenericos().getSolicitante().getProcedimiento().getNombreProcedimiento());
                                solicitante.setProcedimiento(procedimiento);
                            }
                            if (solicitud.getDatosGenericos().getSolicitante().getFuncionario() != null) {
                                Funcionario funcionario = new Funcionario();
                                funcionario.setNombreCompletoFuncionario(
                                        solicitud.getDatosGenericos().getSolicitante().getFuncionario().getNombreCompletoFuncionario());
                                funcionario.setNifFuncionario(
                                        solicitud.getDatosGenericos().getSolicitante().getFuncionario().getNifFuncionario());
                                solicitante.setFuncionario(funcionario);
                            }
                            solicitante.setUnidadTramitadora(
                                    solicitud.getDatosGenericos().getSolicitante().getUnidadTramitadora());
                            solicitante.setCodigoUnidadTramitadora(
                                    solicitud.getDatosGenericos().getSolicitante().getCodigoUnidadTramitadora());
                            solicitante.setIdentificadorSolicitante(
                                    solicitud.getDatosGenericos().getSolicitante().getIdentificadorSolicitante());
                            solicitante.setNombreSolicitante(
                                    solicitud.getDatosGenericos().getSolicitante().getNombreSolicitante());
                            solicitante.setIdExpediente(
                                    solicitud.getDatosGenericos().getSolicitante().getIdExpediente());
                            solicitante.setFinalidad(
                                    solicitud.getDatosGenericos().getSolicitante().getFinalidad());
                            if (ScspConsentimiento.Si.equals(solicitud.getDatosGenericos().getSolicitante().getConsentimiento())) {
                                solicitante.setConsentimiento(Consentimiento.SI);
                            }
                            if (ScspConsentimiento.Ley.equals(solicitud.getDatosGenericos().getSolicitante().getConsentimiento())) {
                                solicitante.setConsentimiento(Consentimiento.LEY);
                            }
                            datosGenericos.setSolicitante(solicitante);
                        }
                        if (solicitud.getDatosGenericos().getTitular() != null) {
                            Titular titular = new Titular();
                            if (ScspTipoDocumentacion.CIF.equals(solicitud.getDatosGenericos().getTitular().getTipoDocumentacion())) {
                                titular.setTipoDocumentacion(TipoDocumentacion.CIF);
                            }
                            if (ScspTipoDocumentacion.CSV.equals(solicitud.getDatosGenericos().getTitular().getTipoDocumentacion())) {
                                titular.setTipoDocumentacion(TipoDocumentacion.CSV);
                            }
                            if (ScspTipoDocumentacion.DNI.equals(solicitud.getDatosGenericos().getTitular().getTipoDocumentacion())) {
                                titular.setTipoDocumentacion(TipoDocumentacion.DNI);
                            }
                            if (ScspTipoDocumentacion.NIE.equals(solicitud.getDatosGenericos().getTitular().getTipoDocumentacion())) {
                                titular.setTipoDocumentacion(TipoDocumentacion.NIE);
                            }
                            if (ScspTipoDocumentacion.NIF.equals(solicitud.getDatosGenericos().getTitular().getTipoDocumentacion())) {
                                titular.setTipoDocumentacion(TipoDocumentacion.NIF);
                            }
                            if (ScspTipoDocumentacion.Pasaporte.equals(solicitud.getDatosGenericos().getTitular().getTipoDocumentacion())) {
                                titular.setTipoDocumentacion(TipoDocumentacion.PASAPORTE);
                            }
                            if (ScspTipoDocumentacion.NumeroIdentificacion.equals(solicitud.getDatosGenericos().getTitular().getTipoDocumentacion())) {
                                titular.setTipoDocumentacion(TipoDocumentacion.NUMERO_IDENTIFICACION);
                            }
                            if (ScspTipoDocumentacion.Otros.equals(solicitud.getDatosGenericos().getTitular().getTipoDocumentacion())) {
                                titular.setTipoDocumentacion(TipoDocumentacion.OTROS);
                            }
                            titular.setDocumentacion(solicitud.getDatosGenericos().getTitular().getDocumentacion());
                            titular.setNombreCompleto(solicitud.getDatosGenericos().getTitular().getNombreCompleto());
                            titular.setNombre(solicitud.getDatosGenericos().getTitular().getNombre());
                            titular.setApellido1(solicitud.getDatosGenericos().getTitular().getApellido1());
                            titular.setApellido2(solicitud.getDatosGenericos().getTitular().getApellido2());
                            datosGenericos.setTitular(titular);
                        }
                        if (solicitud.getDatosGenericos().getTransmision() != null) {
                            Transmision transmision = new Transmision();
                            transmision.setCodigoCertificado(solicitud.getDatosGenericos().getTransmision().getCodigoCertificado());
                            transmision.setIdSolicitud(solicitud.getDatosGenericos().getTransmision().getIdSolicitud());
                            transmision.setIdTransmision(solicitud.getDatosGenericos().getTransmision().getIdTransmision());
                            transmision.setFechaGeneracion(solicitud.getDatosGenericos().getTransmision().getFechaGeneracion());
                            datosGenericos.setTransmision(transmision);
                        } else if (multiple) {
                            Transmision transmision = new Transmision();
                            transmision.setCodigoCertificado(scspPeticion.getAtributos().getCodigoCertificado());
                            transmision.setIdSolicitud(String.format("%06d", index));
//							transmision.setIdTransmision(solicitud.getDatosGenericos().getTransmision().getIdTransmision());
                            transmision.setFechaGeneracion(timeStamp);
                            datosGenericos.setTransmision(transmision);
                        }
                        solicitudTransmision.setDatosGenericos(datosGenericos);
                    }
                    if (solicitud.getDatosEspecificos() != null) {
                        solicitudTransmision.setDatosEspecificos(
                                stringToElement(solicitud.getDatosEspecificos()));
                    }
                    solicitudesTransmision.add(solicitudTransmision);
                    index++;
                }
                solicitudes.getSolicitudTransmision().addAll(solicitudesTransmision);
                peticion.setSolicitudes(solicitudes);
            }
            return peticion;
        } else {
            return null;
        }
    }

    private ScspRespuesta toScspRespuesta(Respuesta respuesta) throws TransformerException {
        if (respuesta != null) {
            ScspRespuesta scspRespuesta = new ScspRespuesta();
            if (respuesta.getAtributos() != null) {
                ScspAtributos atributos = new ScspAtributos();
                atributos.setIdPeticion(respuesta.getAtributos().getIdPeticion());
                atributos.setNumElementos(String.valueOf(respuesta.getAtributos().getNumElementos()));
                atributos.setTimeStamp(respuesta.getAtributos().getTimeStamp());
                atributos.setCodigoCertificado(respuesta.getAtributos().getCodigoCertificado());
                if (respuesta.getAtributos().getEstado() != null) {
                    ScspEstado estado = new ScspEstado();
                    estado.setCodigoEstado(respuesta.getAtributos().getEstado().getCodigoEstado());
                    estado.setLiteralError(respuesta.getAtributos().getEstado().getLiteralError());
                    estado.setLiteralErrorSec(respuesta.getAtributos().getEstado().getLiteralErrorSecundario());
                    estado.setTiempoEstimadoRespuesta(respuesta.getAtributos().getEstado().getTiempoEstimadoRespuesta());
                    atributos.setEstado(estado);
                }
                scspRespuesta.setAtributos(atributos);
            }
            if (respuesta.getTransmisiones() != null && respuesta.getTransmisiones().getTransmisionDatos() != null) {
                List<ScspTransmisionDatos> transmisiones = new ArrayList<ScspTransmisionDatos>();
                for (TransmisionDatos transmisionDatos : respuesta.getTransmisiones().getTransmisionDatos()) {
                    ScspTransmisionDatos scspTransmisionDatos = new ScspTransmisionDatos();
                    if (transmisionDatos.getDatosGenericos() != null) {
                        ScspDatosGenericos datosGenericos = new ScspDatosGenericos();
                        if (transmisionDatos.getDatosGenericos().getEmisor() != null) {
                            ScspEmisor emisor = new ScspEmisor();
                            emisor.setNifEmisor(transmisionDatos.getDatosGenericos().getEmisor().getNifEmisor());
                            emisor.setNombreEmisor(transmisionDatos.getDatosGenericos().getEmisor().getNombreEmisor());
                            datosGenericos.setEmisor(emisor);
                        }
                        if (transmisionDatos.getDatosGenericos().getSolicitante() != null) {
                            ScspSolicitante solicitante = new ScspSolicitante();
                            if (transmisionDatos.getDatosGenericos().getSolicitante().getProcedimiento() != null) {
                                ScspProcedimiento procedimiento = new ScspProcedimiento();
                                procedimiento.setCodProcedimiento(
                                        transmisionDatos.getDatosGenericos().getSolicitante().getProcedimiento().getCodProcedimiento());
                                procedimiento.setNombreProcedimiento(
                                        transmisionDatos.getDatosGenericos().getSolicitante().getProcedimiento().getNombreProcedimiento());
                                solicitante.setProcedimiento(procedimiento);
                            }
                            if (transmisionDatos.getDatosGenericos().getSolicitante().getFuncionario() != null) {
                                ScspFuncionario funcionario = new ScspFuncionario();
                                funcionario.setNombreCompletoFuncionario(
                                        transmisionDatos.getDatosGenericos().getSolicitante().getFuncionario().getNombreCompletoFuncionario());
                                funcionario.setNifFuncionario(
                                        transmisionDatos.getDatosGenericos().getSolicitante().getFuncionario().getNifFuncionario());
                                solicitante.setFuncionario(funcionario);
                            }
                            solicitante.setUnidadTramitadora(
                                    transmisionDatos.getDatosGenericos().getSolicitante().getUnidadTramitadora());
                            solicitante.setCodigoUnidadTramitadora(
                                    transmisionDatos.getDatosGenericos().getSolicitante().getCodigoUnidadTramitadora());
                            solicitante.setIdentificadorSolicitante(
                                    transmisionDatos.getDatosGenericos().getSolicitante().getIdentificadorSolicitante());
                            solicitante.setNombreSolicitante(
                                    transmisionDatos.getDatosGenericos().getSolicitante().getNombreSolicitante());
                            solicitante.setIdExpediente(
                                    transmisionDatos.getDatosGenericos().getSolicitante().getIdExpediente());
                            solicitante.setFinalidad(
                                    transmisionDatos.getDatosGenericos().getSolicitante().getFinalidad());
                            if (Consentimiento.SI.equals(transmisionDatos.getDatosGenericos().getSolicitante().getConsentimiento())) {
                                solicitante.setConsentimiento(ScspConsentimiento.Si);
                            }
                            if (Consentimiento.LEY.equals(transmisionDatos.getDatosGenericos().getSolicitante().getConsentimiento())) {
                                solicitante.setConsentimiento(ScspConsentimiento.Ley);
                            }
                            datosGenericos.setSolicitante(solicitante);
                        }
                        if (transmisionDatos.getDatosGenericos().getTitular() != null) {
                            ScspTitular titular = new ScspTitular();
                            if (TipoDocumentacion.CIF.equals(transmisionDatos.getDatosGenericos().getTitular().getTipoDocumentacion())) {
                                titular.setTipoDocumentacion(ScspTipoDocumentacion.CIF);
                            }
                            if (TipoDocumentacion.CSV.equals(transmisionDatos.getDatosGenericos().getTitular().getTipoDocumentacion())) {
                                titular.setTipoDocumentacion(ScspTipoDocumentacion.CSV);
                            }
                            if (TipoDocumentacion.DNI.equals(transmisionDatos.getDatosGenericos().getTitular().getTipoDocumentacion())) {
                                titular.setTipoDocumentacion(ScspTipoDocumentacion.DNI);
                            }
                            if (TipoDocumentacion.NIE.equals(transmisionDatos.getDatosGenericos().getTitular().getTipoDocumentacion())) {
                                titular.setTipoDocumentacion(ScspTipoDocumentacion.NIE);
                            }
                            if (TipoDocumentacion.NIF.equals(transmisionDatos.getDatosGenericos().getTitular().getTipoDocumentacion())) {
                                titular.setTipoDocumentacion(ScspTipoDocumentacion.NIF);
                            }
                            if (TipoDocumentacion.PASAPORTE.equals(transmisionDatos.getDatosGenericos().getTitular().getTipoDocumentacion())) {
                                titular.setTipoDocumentacion(ScspTipoDocumentacion.Pasaporte);
                            }
                            if (TipoDocumentacion.NIF.equals(transmisionDatos.getDatosGenericos().getTitular().getTipoDocumentacion())) {
                                titular.setTipoDocumentacion(ScspTipoDocumentacion.NumeroIdentificacion);
                            }
                            if (TipoDocumentacion.NIF.equals(transmisionDatos.getDatosGenericos().getTitular().getTipoDocumentacion())) {
                                titular.setTipoDocumentacion(ScspTipoDocumentacion.Otros);
                            }
                            titular.setDocumentacion(
                                    transmisionDatos.getDatosGenericos().getTitular().getDocumentacion());
                            titular.setNombreCompleto(
                                    transmisionDatos.getDatosGenericos().getTitular().getNombreCompleto());
                            titular.setNombre(
                                    transmisionDatos.getDatosGenericos().getTitular().getNombre());
                            titular.setApellido1(
                                    transmisionDatos.getDatosGenericos().getTitular().getApellido1());
                            titular.setApellido2(
                                    transmisionDatos.getDatosGenericos().getTitular().getApellido2());
                            datosGenericos.setTitular(titular);
                        }
                        if (transmisionDatos.getDatosGenericos().getTransmision() != null) {
                            ScspTransmision transmision = new ScspTransmision();
                            transmision.setCodigoCertificado(
                                    transmisionDatos.getDatosGenericos().getTransmision().getCodigoCertificado());
                            transmision.setIdSolicitud(
                                    transmisionDatos.getDatosGenericos().getTransmision().getIdSolicitud());
                            transmision.setIdTransmision(
                                    transmisionDatos.getDatosGenericos().getTransmision().getIdTransmision());
                            transmision.setFechaGeneracion(
                                    transmisionDatos.getDatosGenericos().getTransmision().getFechaGeneracion());
                            datosGenericos.setTransmision(transmision);
                        }
                        scspTransmisionDatos.setDatosGenericos(datosGenericos);
                    }
                    if (transmisionDatos.getDatosEspecificos() != null) {
                        if (transmisionDatos.getDatosEspecificos() instanceof Node) {
                            scspTransmisionDatos.setDatosEspecificos(
                                    nodeToString((Node) transmisionDatos.getDatosEspecificos()));
                        }
                    }
                    transmisiones.add(scspTransmisionDatos);
                }
                scspRespuesta.setTransmisiones(transmisiones);
            }
            return scspRespuesta;
        } else {
            return null;
        }
    }

    private ScspConfirmacionPeticion toScspConfirmacionPeticion(ConfirmacionPeticion confirmacionPeticion) {
        if (confirmacionPeticion != null) {
            ScspConfirmacionPeticion scspConfirmacionPeticion = new ScspConfirmacionPeticion();
            if (confirmacionPeticion.getAtributos() != null) {
                ScspAtributos atributos = new ScspAtributos();
                atributos.setIdPeticion(confirmacionPeticion.getAtributos().getIdPeticion());
                atributos.setNumElementos(String.valueOf(confirmacionPeticion.getAtributos().getNumElementos()));
                atributos.setTimeStamp(confirmacionPeticion.getAtributos().getTimeStamp());
                atributos.setCodigoCertificado(confirmacionPeticion.getAtributos().getCodigoCertificado());
                if (confirmacionPeticion.getAtributos().getEstado() != null) {
                    ScspEstado estado = new ScspEstado();
                    estado.setCodigoEstado(confirmacionPeticion.getAtributos().getEstado().getCodigoEstado());
                    estado.setLiteralError(confirmacionPeticion.getAtributos().getEstado().getLiteralError());
                    estado.setLiteralErrorSec(confirmacionPeticion.getAtributos().getEstado().getCodigoEstadoSecundario());
                    estado.setTiempoEstimadoRespuesta(confirmacionPeticion.getAtributos().getEstado().getTiempoEstimadoRespuesta());
                    atributos.setEstado(estado);
                }
                scspConfirmacionPeticion.setAtributos(atributos);
            }
            return scspConfirmacionPeticion;
        } else {
            return null;
        }
    }

    private String nodeToString(Node node) throws TransformerException {
        if (node == null)
            return null;
        StringWriter writer = new StringWriter();
        Transformer transformer = TransformerFactory.newInstance().newTransformer();
        transformer.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
        transformer.transform(new DOMSource(node), new StreamResult(writer));
        return writer.toString();
    }

    private Element stringToElement(String xml) throws ParserConfigurationException, SAXException, IOException {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document document = builder.parse(new ByteArrayInputStream(xml.getBytes()));
        return document.getDocumentElement();
    }


    // V2
    // /////////////////////////////////////////////////////////////

    @Override
    @Transactional(readOnly = true)
    public List<es.caib.pinbal.client.recobriment.v2.Entitat> getEntitats() {
        log.debug("Cercant entitats");

        List<Entitat> entitats = entitatRepository.findActivesPerUsuari(SecurityContextHolder.getContext().getAuthentication().getName());
        return toEntitats(entitats);
    }

    @Override
    @Cacheable(value = "procediments", key = "#entitatCodi")
    @Transactional(readOnly = true)
    public List<ProcedimentBasic> getProcediments(String entitatCodi) throws EntitatNotFoundException {
        log.debug("Cercant els procediments de l'entitat (codi=" + entitatCodi + ")");
        Entitat entitat = entitatRepository.findByCodi(entitatCodi);
        if (entitat == null)
            throw new EntitatNotFoundException();

        List<Procediment> procediments = procedimentRepository.findByEntitatOrderByNomAsc(entitat);
        return procediments != null ? toProcediments(procediments) : null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServeiBasic> getServeis(boolean ambPermisos) {
        log.debug("Cercant tots els serveis (ambPermisos=" + ambPermisos + ")");

        return toServeisResposta(
                serveiHelper.findServeisClient(),
                ambPermisos ? findServeisPermesosTotesEntitats() : null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServeiBasic> getServeisByEntitat(String entitatCodi, boolean ambPermisos) throws EntitatNotFoundException {
        log.debug("Cercant els serveis per a l'entitat (codi=" + entitatCodi + ", ambPermisos=" + ambPermisos + ")");
        Entitat entitat = entitatRepository.findByCodi(entitatCodi);
        if (entitat == null)
            throw new EntitatNotFoundException();

        List<ServeiBasic> serveisEntitat = serveiHelper.findServeisClientPerEntitat(entitatCodi);
        if (!ambPermisos)
            return toServeisResposta(serveisEntitat, null);

        // Una sola comprovació de permisos: les claus del mapa són els serveis permesos
        Map<String, List<String>> codisSiaPerServei = findCodisSiaPermesosPerServei(entitat);
        List<ServeiBasic> serveis = toServeisResposta(serveisEntitat, codisSiaPerServei.keySet());
        if (serveis != null) {
            for (ServeiBasic servei : serveis) {
                List<String> codisSia = codisSiaPerServei.get(servei.getCodi());
                servei.setProcedimentsCodiSia(codisSia != null ? codisSia : new ArrayList<>());
            }
        }
        return serveis;
    }

    /**
     * @return per a cada servei sobre el que l'usuari autenticat té permís a
     *         l'entitat, els codis SIA dels procediments amb els que el pot
     *         consultar.
     */
    private Map<String, List<String>> findCodisSiaPermesosPerServei(Entitat entitat) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null)
            return Collections.emptyMap();

        return serveiHelper.findCodisSiaPermesosPerServei(entitat.getId(), auth);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServeiBasic> getServeisByProcediment(String entitatCodi, String procedimentCodi, boolean ambPermisos) throws ProcedimentNotFoundException {
        log.debug("Cercant els serveis actius per entitat i procediment (codi=" + procedimentCodi + ", entitat=" + entitatCodi + ", ambPermisos=" + ambPermisos + ")");
        Procediment procediment = procedimentRepository.findByEntitatCodiAndCodi(entitatCodi, procedimentCodi);
        if (procediment == null)
            throw new ProcedimentNotFoundException();

        return toServeisResposta(
                serveiHelper.findServeisClientPerProcediment(entitatCodi, procedimentCodi),
                ambPermisos ? findServeisPermesos(procediment.getEntitat(), procedimentCodi) : null);
    }

    /**
     * Retorna una còpia dels serveis, amb la informació de permisos emplenada
     * només si el client l'ha demanada.
     * <p>
     * Es treballa sobre còpies perquè les llistes de serveis provenen de la
     * cache (compartida entre usuaris) i el permís depèn de qui fa la petició.
     * Quan no es demana la informació de permisos, els camps 'permis' i
     * 'documentsTipusPermesos' queden a null i, per la seva configuració
     * @JsonInclude, no s'inclouen a la resposta: així es manté idèntica a la de
     * les versions anteriors de l'API.
     *
     * @param serveis
     *            serveis obtinguts de la cache.
     * @param serveisPermesos
     *            codis dels serveis sobre els que l'usuari té permís, o null si
     *            no s'ha demanat la informació de permisos.
     * @return la llista de serveis a retornar al client.
     */
    private List<ServeiBasic> toServeisResposta(List<ServeiBasic> serveis, Set<String> serveisPermesos) {
        if (serveis == null)
            return null;

        List<ServeiBasic> resposta = new ArrayList<>(serveis.size());
        for (ServeiBasic servei : serveis) {
            ServeiBasic.ServeiBasicBuilder builder = servei.toBuilder();
            if (serveisPermesos != null) {
                builder.permis(serveisPermesos.contains(servei.getCodi()));
            } else {
                builder.permis(null).documentsTipusPermesos(null);
            }
            resposta.add(builder.build());
        }
        return resposta;
    }

    /**
     * @param entitat
     *            entitat sobre la que s'han de comprovar els permisos.
     * @param procedimentCodi
     *            codi del procediment a comprovar, o null per a comprovar-los
     *            sobre tots els procediments de l'entitat.
     * @return els codis dels serveis sobre els que l'usuari autenticat té
     *         permís dins l'entitat indicada.
     */
    private Set<String> findServeisPermesos(Entitat entitat, String procedimentCodi) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (entitat == null || auth == null)
            return Collections.emptySet();

        return new HashSet<>(serveiHelper.findServeisPermesosPerUsuari(entitat.getId(), procedimentCodi, auth));
    }

    /**
     * @return els codis dels serveis sobre els que l'usuari autenticat té
     *         permís en alguna de les entitats actives a les que està vinculat.
     */
    private Set<String> findServeisPermesosTotesEntitats() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null)
            return Collections.emptySet();

        Set<String> serveisPermesos = new HashSet<>();
        for (Entitat entitat : entitatRepository.findActivesPerUsuari(auth.getName())) {
            serveisPermesos.addAll(serveiHelper.findServeisPermesosPerUsuari(entitat.getId(), null, auth));
        }
        return serveisPermesos;
    }

    @Override
    @Cacheable(value = "dadesEspecifiques", key = "#serveiCodi")
    @Transactional(readOnly = true)
    public List<DadaEspecifica> getDadesEspecifiquesByServei(String serveiCodi) throws ServeiNotFoundException {
        log.debug("Cercant les dades especifiques del servei (codi=" + serveiCodi + ")");
        ServeiConfig serveiConfig = serveiConfigRepository.findByServei(serveiCodi);
        if (serveiConfig == null)
            throw new ServeiNotFoundException(serveiCodi);

        List<ServeiCamp> serveiCamps = serveiCampRepository.findByServeiOrderByGrupOrdreAsc(serveiCodi);
        return toDadesEspecifiques(serveiCamps);
    }

    @Override
    @Transactional(readOnly = true)
    public List<GrupDadesEspecifiques> getGrupsByServei(String serveiCodi) throws ServeiNotFoundException {
        log.debug("Cercant els grups de dades especifiques del servei (codi=" + serveiCodi + ")");
        ServeiConfig serveiConfig = serveiConfigRepository.findByServei(serveiCodi);
        if (serveiConfig == null)
            throw new ServeiNotFoundException(serveiCodi);

        List<ServeiCampGrup> grups = serveiCampGrupRepository.findByServeiAndPareIsNullOrderByOrdreAsc(serveiCodi);
        return toGrups(grups);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Regla> getReglesByServei(String serveiCodi) throws ServeiNotFoundException {
        log.debug("Cercant les regles del servei (codi=" + serveiCodi + ")");
        List<Servei> serveis = serveiRepository.findByCode(serveiCodi);
        if (serveis == null || serveis.isEmpty())
            throw new ServeiNotFoundException(serveiCodi);

        List<ServeiRegla> regles = serveiReglaRepository.findByServeiOrderByOrdreAsc(serveis.get(0));
        if (regles == null || regles.isEmpty())
            return new ArrayList<>();

        // Les regles de grups referencien els grups pel nom: es tradueixen al codi del grup
        Map<String, String> codisGrups = new HashMap<>();
        for (ServeiCampGrup grup : serveiCampGrupRepository.findByServei(serveiCodi)) {
            codisGrups.put(grup.getNom(), obtenirNomGrup(grup));
        }
        List<Regla> resposta = new ArrayList<>();
        for (ServeiRegla regla : regles) {
            resposta.add(toRegla(regla, codisGrups));
        }
        return resposta;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DadaEspecificaBasic> getDadesEspecifiquesByServeiResposta(String serveiCodi) throws Exception {
        log.debug("Cercant les dades especifiques de la resposta del servei (codi=" + serveiCodi + ")");
        ServeiConfig serveiConfig = serveiConfigRepository.findByServei(serveiCodi);
        if (serveiConfig == null)
            throw new ServeiNotFoundException(serveiCodi);
        if (serveiConfig.getArrelRespostaPath() == null || serveiConfig.getArrelRespostaPath().isEmpty()) {
            throw new ServeiRespostaNotFoundException(serveiCodi);
        }

        ArbreDto<DadaEspecificaDto> arbreDadesEspecifiques = serveiService.generarArbreDadesEspecifiques(serveiCodi);
        NodeDto<DadaEspecificaDto> nodeResposta = findNodeByPath(arbreDadesEspecifiques.getArrel(), serveiConfig.getArrelRespostaPath());

        if (nodeResposta == null) {
            throw new ServeiRespostaNotFoundException(serveiCodi);
        }
        
        return toDadesEspecifiquesBasiques(nodeResposta);
    }

    private NodeDto<DadaEspecificaDto> findNodeByPath(NodeDto<DadaEspecificaDto> arbre, String path) {
        if (arbre == null || path == null || path.isEmpty()) {
            return null;
        }

        // Si el path coincideix amb el node actual
        if (path.equals(arbre.getDades().getPathAmbSeparadorDefault())) {
            return arbre;
        }

        // Cerca recursiva en els fills
        if (arbre.getFills() != null) {
            for (NodeDto<DadaEspecificaDto> fill : arbre.getFills()) {
                NodeDto<DadaEspecificaDto> trobat = findNodeByPath(fill, path);
                if (trobat != null) {
                    return trobat;
                }
            }
        }

        return null;
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "enumerats", key = "#serveiCodi + ':' + #campPath + ':' + (#enumCodi == null ? 'null' : #enumCodi) + ':' + (#filtre == null ? 'null' : #filtre)")
    public List<ValorEnum> getValorsEnumByServei(String serveiCodi, String campPath, String enumCodi, String filtre) throws Exception {
        log.debug("Cercant els valors de l'enumerat (serveicodi={}, codi={}, filtre={})", serveiCodi, enumCodi, filtre);

        ServeiConfig serveiConfig = serveiConfigRepository.findByServei(serveiCodi);
        if (serveiConfig == null)
            throw new ServeiNotFoundException(serveiCodi);

        ServeiCamp serveiCamp = serveiCampRepository.findByServeiAndPath(serveiCodi, campPath);
        if (serveiCamp == null)
            throw new ServeiCampNotFoundException(campPath);

        IdiomaEnumDto idioma = IdiomaEnumDto.CA;
        List<ValorEnum> enumerat = new ArrayList<>();
        switch (enumCodi) {
            case "PAIS":
                idioma = getIdioma(filtre);
                enumerat.addAll(obtenirPaisos(idioma));
                break;
            case "PROVINCIA":
                idioma = getIdioma(filtre);
                enumerat.addAll(obtenirProvincies(idioma));
                break;
            case "MUNICIPI_3":
            case "MUNICIPI_5":
                enumerat.addAll(obtenirMunicipis(filtre, enumCodi));
                break;
            default:
                enumerat.addAll(obtenirEnumerat(
                        serveiCodi,
                        campPath,
                        filtre,
                        serveiConfig,
                        serveiCamp));
        }

        return enumerat;
    }

    private static IdiomaEnumDto getIdioma(String filtre) {
        IdiomaEnumDto idioma = IdiomaEnumDto.CA;
        if (filtre != null && "ES".equalsIgnoreCase(filtre))
            idioma = IdiomaEnumDto.ES;
        return idioma;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, List<String>> validatePeticio(String serveiCodi, PeticioSincrona peticio) {

        BindException errors = new BindException(peticio, "peticio");
        recobrimentV2Helper.validateDadesComunes(peticio.getDadesComunes(), serveiCodi, errors);
        recobrimentV2Helper.validateDadesSolicitud(peticio.getSolicitud(), serveiCodi, errors, serveiService);

        Map<String, List<String>> errorsCamps = errorsToMap(errors);

        return errorsCamps;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, List<String>> validatePeticio(String serveiCodi, PeticioAsincrona peticio) {

        BindException errors = new BindException(peticio, "peticio");
        recobrimentV2Helper.validateDadesComunes(peticio.getDadesComunes(), serveiCodi, errors);

        Map<String, List<String>> errorsSolicituds = recobrimentV2Helper.validateDadesSolicituds(peticio.getSolicituds(), serveiCodi, serveiService);
        Map<String, List<String>> errorsDadesComunes = errorsToMap(errors);
        errorsDadesComunes.putAll(errorsSolicituds);

        return errorsDadesComunes;
    }

    private static Map<String, List<String>> errorsToMap(BindException errors) {
        Map<String, List<String>> errorsDadesComunes = new HashMap<>();
        for (FieldError fieldError : errors.getFieldErrors()) {
            String campNom = fieldError.getField(); // Nom del camp
            String campErrorMsg = fieldError.getDefaultMessage(); // Missatge d'error

            // Si el camp no existeix al mapa, inicialitzar una nova llista
            if (!errorsDadesComunes.containsKey(campNom)) {
                errorsDadesComunes.put(campNom, new ArrayList<String>());
            }

            // Afegir el missatge d'error a la llista del camp
            errorsDadesComunes.get(campNom).add(campErrorMsg);
        }
        return errorsDadesComunes;
    }

    @Override
//    @Transactional
    public PeticioRespostaSincrona peticionSincrona(PeticioSincrona peticio) throws RecobrimentLimitSuperatException {
        PeticioRespostaSincrona resposta = null;
        try {
            Peticion peticion = recobrimentV2Helper.toPeticion(peticio);
            Respuesta scspRespuesta = recobrimentHelper.peticionSincrona(
                    peticion,
                    recobrimentHelper.isJustificantGestionatPerAplicacioUsuariActual());
            resposta = recobrimentV2Helper.toRespostaSincrona(scspRespuesta);
        } catch (Exception e) {
            if (isLimitSuperat(e)) {
                throw new RecobrimentLimitSuperatException(e.getMessage(), e);
            }
            log.error("Error al realitzar petició sincrona al servei= " +
                    (peticio != null && peticio.getDadesComunes() != null ? peticio.getDadesComunes().getServeiCodi() : ""), e);
            resposta = PeticioRespostaSincrona.builder()
                    .error(true)
                    .missatge(e.getMessage())
                    .estat(EstatEnum.ERROR)
                    .build();
        }
        return resposta;
    }

    @Override
//    @Transactional
    public PeticioConfirmacioAsincrona peticionAsincrona(PeticioAsincrona peticio) throws RecobrimentLimitSuperatException {
        PeticioConfirmacioAsincrona resposta = null;
        try {
            Peticion peticion = recobrimentV2Helper.toPeticion(peticio);
            ConfirmacionPeticion respuesta = recobrimentHelper.peticionAsincrona(
                    peticion,
                    recobrimentHelper.isJustificantGestionatPerAplicacioUsuariActual());
            resposta = recobrimentV2Helper.toConfirmacio(respuesta);
        } catch (Exception e) {
            if (isLimitSuperat(e)) {
                throw new RecobrimentLimitSuperatException(e.getMessage(), e);
            }
            log.error("Error al realitzar la petició asincrona al servei= " +
                    (peticio != null && peticio.getDadesComunes() != null ? peticio.getDadesComunes().getServeiCodi() : ""), e);
            resposta = PeticioConfirmacioAsincrona.builder()
                    .error(true)
                    .missatge(e.getMessage())
                    .estat(EstatEnum.ERROR)
                    .build();
        }
        return resposta;
    }

    private List<ValorEnum> obtenirPaisos(IdiomaEnumDto idioma) {
        List<Pais> paisos = dadesExternesService.findPaisos(idioma);
        if (paisos == null)
            return new ArrayList<>();

        List<ValorEnum> paisosCodiValor = new ArrayList<>();
        for (Pais pais : paisos) {
            paisosCodiValor.add(ValorEnum.builder()
                    .codi(pais.getCodi_numeric())
                    .valor(pais.getNom())
                    .build());
        }
        return paisosCodiValor;
    }

    private List<ValorEnum> obtenirProvincies(IdiomaEnumDto idioma) {
        List<Provincia> provincias = dadesExternesService.findProvincies(idioma);
        if (provincias == null)
            return new ArrayList<>();

        List<ValorEnum> provinciasCodiValor = new ArrayList<>();
        for (Provincia provincia : provincias) {
            provinciasCodiValor.add(ValorEnum.builder()
                    .codi(provincia.getCodi())
                    .valor(provincia.getNom())
                    .build());
        }
        return provinciasCodiValor;
    }

    private List<ValorEnum> obtenirMunicipis(String filtre, String enumCodi) {
        if (filtre == null || filtre.isEmpty())
            throw new RuntimeException("No s'ha informat el codi de la província en el camp filte.");
        if (!filtre.matches("\\d+") || Integer.parseInt(filtre) >= 52) {
            throw new RuntimeException("El valor del codi de la província informada al camp filtre ha de ser un valor enter inferior a 52.");
        }
        filtre = String.format("%02d", Integer.parseInt(filtre));
        List<Municipi> municipis = dadesExternesService.findMunicipisPerProvincia(filtre);
        if (municipis == null)
            return new ArrayList<>();

        List<ValorEnum> municipisCodiValor = new ArrayList<>();
        for (Municipi municipi : municipis) {
            municipisCodiValor.add(ValorEnum.builder()
                    .codi("MUNICIPI_5".equals(enumCodi) ? municipi.getCodi() : municipi.getCodi() != null ? municipi.getCodi().substring(2) : null)
                    .valor(municipi.getNom())
                    .build());
        }
        return municipisCodiValor;
    }

    private List<ValorEnum> obtenirEnumerat(String serveiCodi, String campPath, String filtre, ServeiConfig serveiConfig, ServeiCamp serveiCamp) throws Exception {
        Tree<XmlHelper.DadesEspecifiquesNode> arbreDdadesEspecifiques = getScspHelper().generarArbreDadesEspecifiques(
                serveiCodi,
                serveiConfig.isActivaGestioXsd());
        XmlHelper.DadesEspecifiquesNode nodeEnum = trobarNodeAmbPath(
                arbreDdadesEspecifiques.getRootElement(),
//                enumCodi,
                campPath,
                new ArrayList<String>());
        if (nodeEnum == null)
            throw new RuntimeException("El camp " + campPath + "no s'ha torbat en l'XSD del servei " + serveiCodi);
        if (!nodeEnum.isEnum())
            throw new RuntimeException("El camp " + campPath + "no és un camp de tipus enumerat");

        List<String> enumValues = nodeEnum.getEnumValues();
        String[] enumDescripcions = serveiCamp.getEnumDescripcions();

        List<ValorEnum> enumerat = new ArrayList<>();
        boolean filtrar = filtre != null && !filtre.isEmpty();
        if (filtrar)
            filtre = filtre.toLowerCase();
        int index = 0;
        for (String enumVal: enumValues) {
            if (!filtrar || enumDescripcions[index].toLowerCase().contains(filtre)) {
                enumerat.add(ValorEnum.builder()
                        .codi(enumVal)
                        .valor(enumDescripcions[index])
                        .build());
            }
            index++;
        }
        return enumerat;
    }

    private XmlHelper.DadesEspecifiquesNode trobarNodeAmbPath(
            es.caib.pinbal.scsp.tree.Node<XmlHelper.DadesEspecifiquesNode> source,
            String pathToFind,
            List<String> currentPath) {
        if (source.getData() != null) {
            DadaEspecificaDto dada = new DadaEspecificaDto();
            dada.setPath(currentPath.toArray(new String[currentPath.size()]));
            dada.setNom(source.getData().getNom());
            if (dada.getPathAmbSeparadorDefault().equals(pathToFind))
                return source.getData();
        }
        if (source.getNumberOfChildren() > 0) {
            for (es.caib.pinbal.scsp.tree.Node<XmlHelper.DadesEspecifiquesNode> child: source.getChildren()) {
                currentPath.add(source.getData().getNom());
                XmlHelper.DadesEspecifiquesNode trobat = trobarNodeAmbPath(child, pathToFind, currentPath);
                if (trobat != null)
                    return trobat;
                currentPath.remove(currentPath.size() - 1);
            }
        }
        return null;
    }


    @Transactional(readOnly = true)
    @Override
    public PeticioRespostaAsincrona getResposta(String idPeticion) throws RecobrimentScspException, ConsultaNotFoundException {
        try {
            SuperConsulta consulta = recobrimentV2Helper.getConsultaBypeticioId(idPeticion);
            if (consulta == null) {
                throw new ConsultaNotFoundException();
            }

            if (EstatTipus.Processant.equals(consulta.getEstat()) && consulta.isMultiple()) {
                return recobrimentV2Helper.toRespostaAsincrona(consulta);
            }

            if (EstatTipus.Error.equals(consulta.getEstat())) {
                try {
                    Respuesta resposta = recobrimentHelper.getRespuesta(idPeticion);
                    return recobrimentV2Helper.toRespostaAsincrona(resposta); // Si la recuperació és correcta
                } catch (Exception ex) {
                    return recobrimentV2Helper.toRespostaAsincrona(consulta); // Si també falla
                }
            }

            return recobrimentV2Helper.toRespostaAsincrona(recobrimentHelper.getRespuesta(idPeticion));
        } catch (ConsultaNotFoundException cnfe) {
            throw cnfe; // Torna a llançar l'excepció específica
        } catch (Exception ex) {
            throw new RecobrimentScspException(ex.getMessage(), ex);
        }
    }

    @Override
    public ScspJustificante getJustificant(
            String idPeticion,
            String idSolicitud) throws RecobrimentScspException, ConsultaNotFoundException, AccessDenegatException {
        try {
            SuperConsulta consulta = getConsulta(idPeticion, idSolicitud, true);
            JustificantDto justificant = recobrimentHelper.getJustificante(idPeticion, idSolicitud, false, true);
            ScspJustificante justificante = new ScspJustificante();
            justificante.setNom(justificant.getNom());
            justificante.setContentType(justificant.getContentType());
            justificante.setContingut(justificant.getContingut());
            return justificante;
        } catch (ConsultaNotFoundException cnfe) {
            throw cnfe; // Torna a llançar l'excepció específica
        } catch (ScspException ex) {
            throw new RecobrimentScspException(
                    ex.getMessage(),
                    ex);
        }
    }

    @Override
    public ScspJustificante getJustificantImprimible(String idPeticion, String idSolicitud) throws RecobrimentScspException, ConsultaNotFoundException, AccessDenegatException {
        try {
            SuperConsulta consulta = getConsulta(idPeticion, idSolicitud, true);
            JustificantDto justificant = recobrimentHelper.getJustificante(idPeticion, idSolicitud, true, true);
            ScspJustificante justificante = new ScspJustificante();
            justificante.setNom(justificant.getNom());
            justificante.setContentType(justificant.getContentType());
            justificante.setContingut(justificant.getContingut());
            return justificante;
        } catch (ConsultaNotFoundException cnfe) {
            throw cnfe; // Torna a llançar l'excepció específica
        } catch (ScspException ex) {
            throw new RecobrimentScspException(
                    ex.getMessage(),
                    ex);
        }
    }

    @Override
    public String getJustificantCsv(String idPeticion, String idSolicitud) throws RecobrimentScspException, ConsultaNotFoundException, AccessDenegatException {
        try {
            SuperConsulta consulta = getConsulta(idPeticion, idSolicitud, false);
            if (consulta.getArxiuDocumentUuid() != null && !consulta.getArxiuDocumentUuid().isEmpty()) {
                try {
                    es.caib.pluginsib.arxiu.api.Document documentArxiu = pluginHelper.arxiuDocumentConsultar(
                            idPeticion,
                            consulta.getArxiuDocumentUuid(),
                            null,
                            false,
                            false);
                    if (documentArxiu != null && documentArxiu.getMetadades() != null && documentArxiu.getMetadades().getCsv() != null) {
                        return documentArxiu.getMetadades().getCsv();
                    } else {
                        return null;
                    }
                } catch (Exception ex) {
                    log.error("No ha estat possible obtenir el justificant de l'arxiu.", ex);
                    throw new JustificantGeneracioException("No ha estat possible recuperar la informació del justificant a l'arxiu.");
                }
            }
            if (consulta.isJustificantGestionatPerAplicacio()) {
                // El justificant no es desa a l'arxiu: no té CSV
                return null;
            }
            // Encara no té justificant
            JustificantDto justificant = recobrimentHelper.getJustificante(idPeticion, idSolicitud, true, false);
            return justificant.getArxiuCsv();
        } catch (ConsultaNotFoundException cnfe) {
            throw cnfe; // Torna a llançar l'excepció específica
        } catch (JustificantGeneracioException | ScspException ex) {
            throw new RecobrimentScspException(
                    ex.getMessage(),
                    ex);
        }
    }

    @Override
    public String getJustificantUuid(String idPeticion, String idSolicitud) throws RecobrimentScspException, ConsultaNotFoundException, AccessDenegatException {
        try {
            SuperConsulta consulta = getConsulta(idPeticion, idSolicitud, false);
            if (consulta.getArxiuDocumentUuid() != null && !consulta.getArxiuDocumentUuid().isEmpty()) {
                return consulta.getArxiuDocumentUuid();
            }
            if (consulta.isJustificantGestionatPerAplicacio()) {
                // El justificant no es desa a l'arxiu: no té UUID
                return null;
            }
            // Encara no té justificant
            JustificantDto justificant = recobrimentHelper.getJustificante(idPeticion, idSolicitud, true, false);
            return justificant.getArxiuUuid();
        } catch (ConsultaNotFoundException cnfe) {
            throw cnfe; // Torna a llançar l'excepció específica
        } catch (ScspException ex) {
            throw new RecobrimentScspException(
                    ex.getMessage(),
                    ex);
        }
    }

    private SuperConsulta getConsulta(String idPeticion, String idSolicitud, boolean validateCreator) throws ConsultaNotFoundException, AccessDenegatException {
        SuperConsulta consulta = consultaRepository.findByScspPeticionIdAndScspSolicitudId(idPeticion, idSolicitud);
        if (consulta == null) {
            consulta = historicConsultaRepository.findByScspPeticionIdAndScspSolicitudId(idPeticion, idSolicitud);
        }
        if (consulta == null) {
            throw new ConsultaNotFoundException();
        }
        if (validateCreator) {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (!auth.getName().equals(consulta.getCreatedBy().orElseThrow().getCodi())) {
                log.error("La consulta (idpeticion=" + idPeticion + ", idsolicitud=" + idSolicitud + ") no pertany a aquest usuari");
                throw new AccessDenegatException("Només pot accedir al justificant l'usuari que ha realitzat la consulta");
            }
        }
        return consulta;
    }

    // Conversors
    // ////////////////////////////////////////////////////

    private es.caib.pinbal.client.recobriment.v2.Entitat toEntitat(Entitat entitatEntity) {
        if (entitatEntity == null) return null;

        return es.caib.pinbal.client.recobriment.v2.Entitat.builder()
                .codi(entitatEntity.getCodi())
                .nom(entitatEntity.getNom())
                .cif(entitatEntity.getCif())
                .build();
    }

    private List<es.caib.pinbal.client.recobriment.v2.Entitat> toEntitats(List<Entitat> entitatEntities) {
        if (entitatEntities == null) return new ArrayList<>();

        List<es.caib.pinbal.client.recobriment.v2.Entitat> entitatList = new ArrayList<>();
        for (Entitat entity : entitatEntities) {
            entitatList.add(toEntitat(entity));
        }

        return entitatList;
    }

    private ProcedimentBasic toProcediment(Procediment procedimentEntity) {
        if (procedimentEntity == null) return null;

        return ProcedimentBasic.builder()
                .codi(procedimentEntity.getCodi())
                .nom(procedimentEntity.getNom())
                .organGestorDir3(procedimentEntity.getOrganGestor() != null ? procedimentEntity.getOrganGestor().getCodi() : null)
                .codiSia(procedimentEntity.getCodiSia())
                .actiu(procedimentEntity.isActiu())
                .build();
    }

    private List<ProcedimentBasic> toProcediments(List<Procediment> procedimentEntities) {
        if (procedimentEntities == null) return new ArrayList<>();

        List<ProcedimentBasic> procedimentsList = new ArrayList<>();
        for (Procediment entity : procedimentEntities) {
            procedimentsList.add(toProcediment(entity));
        }

        return procedimentsList;
    }

    private DadaEspecifica toDadaEspecifica(ServeiCamp serveiCamp) {
        if (serveiCamp == null) return null;

        return DadaEspecifica.builder()
                .codi(serveiCamp.getPath())
                .nom(obtenirUltimaPartDelPath(serveiCamp.getPath()))
                .tipus(toTipus(serveiCamp.getTipus()))
                .format(toFormat(serveiCamp))
                .etiqueta(serveiCamp.getEtiqueta())
                .comentari(serveiCamp.getComentari())
                .valorDefecte(serveiCamp.getValorPerDefecte())
                .obligatori(serveiCamp.isObligatori())
                .modificable(serveiCamp.isModificable())
                .campCondicionant(serveiCamp.getCampPare() != null ? serveiCamp.getCampPare().getPath() : null)
                .valorCondicionant(serveiCamp.getValorPare())
                .validacio(obtenirValidacio(serveiCamp))
                .grup(obtenirNomGrup(serveiCamp.getGrup()))
                .enumTipus(toEnumTipus(serveiCamp.getTipus()))
                .visible(serveiCamp.isVisible())
                .ordre(serveiCamp.getOrdre())
                .build();
    }

    /**
     * Pels camps de tipus FILE indica quin tipus de fitxer s'espera (els dos s'envien en base64):
     * BINARI (s'insereix el base64 com a text) o XML (s'insereix com a nodes XML).
     * Per la resta de camps és el format de data configurat.
     */
    private String toFormat(ServeiCamp serveiCamp) {
        if (ServeiCampTipus.ADJUNT_BINARI.equals(serveiCamp.getTipus())) {
            return DadaEspecificaBasic.FORMAT_FILE_BINARI;
        }
        if (ServeiCampTipus.ADJUNT_XML.equals(serveiCamp.getTipus())) {
            return DadaEspecificaBasic.FORMAT_FILE_XML;
        }
        return serveiCamp.getDataFormat();
    }

    private DadaEspecifica.EnumTipus toEnumTipus(ServeiCampTipus tipus) {
        if (!ServeiCampTipus.isEnumOLloc(tipus)) return null;

        return DadaEspecifica.EnumTipus.valueOf(tipus.name());
    }

    private List<GrupDadesEspecifiques> toGrups(List<ServeiCampGrup> grups) {
        if (grups == null) return new ArrayList<>();

        List<GrupDadesEspecifiques> resposta = new ArrayList<>();
        for (ServeiCampGrup grup : grups) {
            resposta.add(GrupDadesEspecifiques.builder()
                    .codi(obtenirNomGrup(grup))
                    .nom(grup.getNom())
                    .ordre(grup.getOrdre())
                    .ajuda(grup.getAjuda())
                    .subgrups(toGrups(grup.getFills()))
                    .build());
        }
        return resposta;
    }

    private Regla toRegla(ServeiRegla regla, Map<String, String> codisGrups) {
        boolean reglaCamps = ModificatEnum.CAMPS.equals(regla.getModificat()) || ModificatEnum.ALGUN_CAMP.equals(regla.getModificat());
        return Regla.builder()
                .nom(regla.getNom())
                .ordre(regla.getOrdre())
                .modificat(regla.getModificat() != null ? Regla.ReglaModificat.valueOf(regla.getModificat().name()) : null)
                .modificatValors(toReglaValors(regla.getModificatValor(), reglaCamps, codisGrups))
                .accio(regla.getAccio() != null ? Regla.ReglaAccio.valueOf(regla.getAccio().name()) : null)
                .afectatValors(toReglaValors(regla.getAfectatValor(), reglaCamps, codisGrups))
                .build();
    }

    /**
     * Els valors de les regles de camps es guarden com a "id | path"; es
     * retorna només el path, que és el codi de la dada específica. Els de les
     * regles de grups són el nom del grup; es retorna el codi del grup.
     */
    private List<String> toReglaValors(Set<String> valors, boolean reglaCamps, Map<String, String> codisGrups) {
        List<String> resposta = new ArrayList<>();
        if (valors == null) return resposta;

        for (String valor : valors) {
            if (reglaCamps) {
                resposta.add(valor.contains(" | ") ? valor.split(" \\| ")[1] : valor);
            } else {
                resposta.add(codisGrups.containsKey(valor) ? codisGrups.get(valor) : valor);
            }
        }
        return resposta;
    }

    private List<DadaEspecifica> toDadesEspecifiques(List<ServeiCamp> serveiCamps) {
        if (serveiCamps == null) return new ArrayList<>();

        List<DadaEspecifica> dadesEspecifiques = new ArrayList<>();
        for (ServeiCamp serveiCamp : serveiCamps) {
            dadesEspecifiques.add(toDadaEspecifica(serveiCamp));
        }

        return dadesEspecifiques;
    }

    private List<DadaEspecificaBasic> toDadesEspecifiquesBasiques(NodeDto<DadaEspecificaDto> node) {
        if (node == null) return new ArrayList<>();

        List<DadaEspecificaBasic> dades = new ArrayList<>();

        // Convert current node
        if (node.getDades() != null) {
            TypeFormat tf = extractTypeAndFormat(node.getDades().getTipus());
            DadaEspecificaBasic dada = DadaEspecificaBasic.builder()
                    .codi(node.getDades().getPathAmbSeparadorDefault())
                    .nom(node.getDades().getNom())
                    .tipus(tf.tipus)
                    .format(tf.format)
                    .build();
            dades.add(dada);
        }

        // Recursively process children
        if (node.getFills() != null) {
            for (NodeDto<DadaEspecificaDto> fill : node.getFills()) {
                dades.addAll(toDadesEspecifiquesBasiques(fill));
            }
        }

        return dades;
    }

    private TypeFormat extractTypeAndFormat(String tipusAmbFormat) {
        if (tipusAmbFormat == null) {
            return new TypeFormat(DadaTipusEnum.TEXT, null);
        }

        String tipus = null;
        String format = null;
        int openParenIndex = tipusAmbFormat.indexOf('(');
        int closeParenIndex = tipusAmbFormat.indexOf(')');

        if (openParenIndex > 0 && closeParenIndex > openParenIndex) {
            format = tipusAmbFormat.substring(openParenIndex + 1, closeParenIndex);
            tipus = tipusAmbFormat.substring(0, openParenIndex).trim();
        }

        DadaTipusEnum tipusEnum;
        switch (tipus) {
            case "Double":
                tipusEnum = DadaTipusEnum.NUMERIC;
                format = "Decimal";
                break;
            case "Long":
                tipusEnum = DadaTipusEnum.NUMERIC;
                format = "Integer";
                break;
            case "Date":
                tipusEnum = DadaTipusEnum.DATE;
                break;
            case "Boolean":
                tipusEnum = DadaTipusEnum.BOOLEAN;
                break;
            case "DocIdentitat":
                tipusEnum = DadaTipusEnum.DOC_IDENTITAT;
                break;
            case "File":
                tipusEnum = DadaTipusEnum.FILE;
                break;
            case "Enum":
                tipusEnum = DadaTipusEnum.ENUM;
                if (format != null) {
                    format = "[" + format + "]";
                }
                break;
            case "Complex":
                tipusEnum = DadaTipusEnum.COMPLEX;
                break;
            default:
                tipusEnum = DadaTipusEnum.TEXT;
                if (format != null) {
                    format = "MaxSize(" + format + ")";
                }
        }

        return new TypeFormat(tipusEnum, format);
    }

    private static class TypeFormat {
        final DadaTipusEnum tipus;
        final String format;

        TypeFormat(DadaTipusEnum tipus, String format) {
            this.tipus = tipus;
            this.format = format;
        }
    }


    private DadaTipusEnum toTipus(ServeiCampTipus tipus) {
        if (tipus == null) return null;

        switch (tipus) {
            case TEXT:
                return DadaTipusEnum.TEXT;
            case NUMERIC:
                return DadaTipusEnum.NUMERIC;
            case DATA:
                return DadaTipusEnum.DATE;
            case BOOLEA:
                return DadaTipusEnum.BOOLEAN;
            case DOC_IDENT:
                return DadaTipusEnum.DOC_IDENTITAT;
            case ADJUNT_BINARI:
            case ADJUNT_XML:
                return DadaTipusEnum.FILE;
            default:
                return DadaTipusEnum.ENUM;
        }
    }

    private String obtenirUltimaPartDelPath(String path) {
        if (path == null || path.isEmpty()) {
            return ""; // Retornem una cadena buida en cas d'entrada nul·la o buida
        }
        int lastSeparatorIndex = path.lastIndexOf('/');
        return lastSeparatorIndex == -1 ? path : path.substring(lastSeparatorIndex + 1);
    }

    public String obtenirNomGrup(ServeiCampGrup grup) {
        if (grup == null) return null;

        if (grup.getPare() == null) {
            return grup.getNom(); // Si no té pare, simplement retornem el nom del grup actual
        }
        return obtenirNomGrup(grup.getPare()) + "/" + grup.getNom(); // Recursivament afegim el nom del pare
    }

    private Validacio obtenirValidacio(ServeiCamp serveiCamp) {
        if (serveiCamp == null) return null;

        ServeiCampTipus tipus = serveiCamp.getTipus();

        if (ServeiCampTipus.TEXT.equals(tipus)) {
            return obtenirValidacioText(serveiCamp);
        }
        if (ServeiCampTipus.NUMERIC.equals(tipus)) {
            return obtenirValidacioNumeric(serveiCamp);
        }
        if (ServeiCampTipus.DATA.equals(tipus)) {
            return obtenirValidacioData(serveiCamp);
        }

        return null;
    }

    private Validacio obtenirValidacioText(ServeiCamp serveiCamp) {
        String validacioRegexp = serveiCamp.getValidacioRegexp();
        if (validacioRegexp != null && !validacioRegexp.isEmpty()) {
            return Validacio.builder()
                    .tipus(Validacio.ValidacioTipus.EXPRESSIO_REGULAR)
                    .regexp(validacioRegexp)
                    .build();
        }
        return null;
    }

    private Validacio obtenirValidacioNumeric(ServeiCamp serveiCamp) {
        if (serveiCamp.getValidacioMin() != null && serveiCamp.getValidacioMax() != null) {
            return Validacio.builder()
                    .tipus(Validacio.ValidacioTipus.NUM_RANG)
                    .min(serveiCamp.getValidacioMin())
                    .max(serveiCamp.getValidacioMax())
                    .build();
        }
        if (serveiCamp.getValidacioMin() != null) {
            return Validacio.builder()
                    .tipus(Validacio.ValidacioTipus.NUM_MINIM)
                    .min(serveiCamp.getValidacioMin())
                    .build();
        }
        if (serveiCamp.getValidacioMax() != null) {
            return Validacio.builder()
                    .tipus(Validacio.ValidacioTipus.NUM_MAXIM)
                    .max(serveiCamp.getValidacioMax())
                    .build();
        }
        return null;
    }

    private Validacio obtenirValidacioData(ServeiCamp serveiCamp) {
        if (serveiCamp.getValidacioDataCmpCamp2() != null && serveiCamp.getValidacioDataCmpOperacio() != null) {
            String diferencia = serveiCamp.getValidacioDataCmpNombre() != null
                    ? serveiCamp.getValidacioDataCmpNombre() + " " +
                    (serveiCamp.getValidacioDataCmpTipus() != null
                            ? serveiCamp.getValidacioDataCmpTipus().name()
                            : ServeiCampDto.ServeiCampDtoValidacioDataTipus.DIES.name())
                    : null;

            return Validacio.builder()
                    .tipus(diferencia != null ? Validacio.ValidacioTipus.DATA_DIFERENCIA : Validacio.ValidacioTipus.DATA_COMPARACIO)
                    .campComparacio(serveiCamp.getValidacioDataCmpCamp2().getPath())
                    .operacio(Validacio.ValidacioOperacio.valueOf(serveiCamp.getValidacioDataCmpOperacio().name()))
                    .diferencia(diferencia)
                    .build();
        }
        return null;
    }


	private ScspHelper getScspHelper() {
		if (scspHelper == null) {
			scspHelper = new ScspHelper(applicationContext, messageSource);
		}
		return scspHelper;
	}

}
