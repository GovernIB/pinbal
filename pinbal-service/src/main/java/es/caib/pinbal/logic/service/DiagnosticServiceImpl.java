package es.caib.pinbal.logic.service;

import es.caib.pinbal.logic.helper.IntegracioHelper;
import es.caib.pinbal.logic.helper.PluginHelper;
import es.caib.pinbal.logic.intf.dto.*;
import es.caib.pinbal.logic.intf.service.ConsultaService;
import es.caib.pinbal.logic.intf.service.DadesExternesService;
import es.caib.pinbal.logic.intf.service.DiagnosticService;
import es.caib.pinbal.persist.entity.Consulta;
import es.caib.pinbal.plugin.firmaservidor.FirmaServidorPlugin;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.exception.ExceptionUtils;
import org.springframework.stereotype.Service;
import es.caib.pinbal.persist.repository.ConsultaRepository;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.List;

@Slf4j
@RequiredArgsConstructor
@Service
public class DiagnosticServiceImpl implements DiagnosticService {

	private final PluginHelper pluginHelper;
	private final DadesExternesService dadesExternesService;
	private final ConsultaService consultaService;
	private final ConsultaRepository consultaRepository;

	@Override
	public IntegracioDiagnosticDto diagnostic(String codiIntegracio, UsuariDto usuari) {
		IntegracioDiagnosticDto diagnostic = new IntegracioDiagnosticDto();
		String accioDescripcio;
		String codiDir3 = "A04003003";
		try {
			switch (codiIntegracio) {
				case IntegracioHelper.INTCODI_USUARIS:
					pluginHelper.dadesUsuariConsultarAmbUsuariCodi(usuari.getCodi());
					accioDescripcio = "Consulta d'usuari amb codi";
					break;

				case IntegracioHelper.INTCODI_ARXIU:
					String interessatDocumentNum = "PBL_diagnostic_interessatDocumentNum_" + new Date().getTime();

					String codContingu = pluginHelper.arxiuExpedientCrear("Expedient de diagnostic", interessatDocumentNum, codiDir3,"LIM", null, null);
					pluginHelper.arxiuExpedientEsborrar(codContingu, interessatDocumentNum);

					accioDescripcio = "Creació i eliminació d'un expedient";
					break;

				case IntegracioHelper.INTCODI_SERVEIS_SCSP:
					List<Consulta> consultes = consultaRepository.findByEstatAndMultipleOrderByIdAsc(EstatTipus.Pendent, false);
					if (consultes.isEmpty())
						throw new Exception("No s'ha trobat cap consulta pendent");
					consultaService.novaConsultaEstat(consultes.get(0).getId());
					accioDescripcio = "Executant consulta del servei";
					break;

				case IntegracioHelper.INTCODI_FIRMASERV:
					pluginHelper.firmaServidorFirmar(
						new FitxerDto(
							"test_firmat.pdf",
							"application/pdf",
							imputAByte(this.getClass().getResourceAsStream("/diagnostic/test_firma.pdf"))
						),
						FirmaServidorPlugin.TipusFirma.PADES,
						"Prova diagnostic",
						"ca",
						String.valueOf( new Date().getTime())
					);
					accioDescripcio = "Firma en servidor d'un fitxer";
					break;

				case IntegracioHelper.INTCODI_ORGANS:
					pluginHelper.getOrganigramaOrganGestor(codiDir3);
					accioDescripcio = "Consulta de l'arbre d'òrgans gestors per entitat";
					break;

				case IntegracioHelper.INTCODI_EXPLOTACIO:
					consultaService.generarDadesExplotacio();
					accioDescripcio = "Recupera dades per taules d'explotació";
					break;

				case IntegracioHelper.INTCODI_DADES_COMUNS:
					dadesExternesService.findPaisos(IdiomaEnumDto.ES);
					accioDescripcio = "Consulta de paisos";
					break;

				default:
					throw new Exception("Prova de plugin no trobada");
			}

			diagnostic.setProva(accioDescripcio);
			diagnostic.setCorrecte(true);
		} catch (Exception e) {
			StringBuilder err = new StringBuilder();
			err.append("Error amb la integració ").append(codiIntegracio).append(". Excepció: ").append(e.getMessage());
			diagnostic.setCorrecte(false);
			diagnostic.setErrMsg(err.toString());
			diagnostic.setExcepcioStacktrace(ExceptionUtils.getStackTrace(e));
		}
		return diagnostic;
	}

	private static byte[] imputAByte(InputStream input) throws IOException {
		byte[] buffer = new byte[8192];
		int bytesRead;
		ByteArrayOutputStream output = new ByteArrayOutputStream();
		while ((bytesRead = input.read(buffer)) != -1)
		{
			output.write(buffer, 0, bytesRead);
		}
		return output.toByteArray();
	}
}
