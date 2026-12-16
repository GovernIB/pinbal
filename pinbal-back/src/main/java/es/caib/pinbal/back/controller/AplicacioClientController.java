package es.caib.pinbal.back.controller;

import es.caib.pinbal.back.command.AplicacioClientFiltreCommand;
import es.caib.pinbal.back.datatables.ServerSideRequest;
import es.caib.pinbal.back.datatables.ServerSideResponse;
import es.caib.pinbal.back.helper.RequestSessionHelper;
import es.caib.pinbal.back.helper.RolHelper;
import es.caib.pinbal.logic.intf.dto.AplicacioClientApiEnumDto;
import es.caib.pinbal.logic.intf.dto.AplicacioClientDto;
import es.caib.pinbal.logic.intf.service.AplicacioClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Consulta de les aplicacions client que es connecten al recobriment (#368).
 *
 * @author Límit Tecnologies
 */
@Slf4j
@Controller
@RequestMapping("/aplicacioClient")
@RequiredArgsConstructor
public class AplicacioClientController extends BaseController {

	static final String SESSION_ATTRIBUTE_FILTRE = "AplicacioClientController.session.filtre";

	private final AplicacioClientService aplicacioClientService;

	@GetMapping
	public String get(HttpServletRequest request, Model model) {
		if (!RolHelper.isRolActualAdministrador(request))
			return "representantNoAutoritzat";
		model.addAttribute("aplicacioClientFiltreCommand", getFiltreCommand(request));
		model.addAttribute("apis", getOpcionsApi());
		return "aplicacioClientList";
	}

	@PostMapping
	public String post(
			HttpServletRequest request,
			AplicacioClientFiltreCommand filtreCommand,
			@RequestParam(value = "accio", required = false) String accio) {
		if (!RolHelper.isRolActualAdministrador(request))
			return "representantNoAutoritzat";
		if ("netejar".equals(accio)) {
			RequestSessionHelper.esborrarObjecteSessio(request, SESSION_ATTRIBUTE_FILTRE);
		} else {
			RequestSessionHelper.actualitzarObjecteSessio(request, SESSION_ATTRIBUTE_FILTRE, filtreCommand);
		}
		return "redirect:/aplicacioClient";
	}

	@GetMapping(value = "/datatable", produces = "application/json")
	@ResponseBody
	public ServerSideResponse<AplicacioClientDto, Long> datatable(
			HttpServletRequest request) throws ReflectiveOperationException {
		ServerSideRequest serverSideRequest = new ServerSideRequest(request);
		AplicacioClientFiltreCommand filtre = getFiltreCommand(request);
		Page<AplicacioClientDto> page = aplicacioClientService.findAmbFiltrePaginat(
				filtre.getText(),
				filtre.getApi(),
				serverSideRequest.toPageable());
		return new ServerSideResponse<AplicacioClientDto, Long>(serverSideRequest, page);
	}

	static AplicacioClientFiltreCommand getFiltreCommand(HttpServletRequest request) {
		Object filtre = RequestSessionHelper.obtenirObjecteSessio(request, SESSION_ATTRIBUTE_FILTRE);
		if (filtre instanceof AplicacioClientFiltreCommand) {
			return (AplicacioClientFiltreCommand) filtre;
		}
		return new AplicacioClientFiltreCommand();
	}

	/** Opcions del select2 d'API: valor de l'enum i clau del text traduït. */
	static List<Map<String, String>> getOpcionsApi() {
		List<Map<String, String>> opcions = new ArrayList<>();
		for (AplicacioClientApiEnumDto api : AplicacioClientApiEnumDto.values()) {
			Map<String, String> opcio = new HashMap<>();
			opcio.put("valor", api.name());
			opcio.put("textKey", "aplicacio.client.api." + api.name());
			opcions.add(opcio);
		}
		return opcions;
	}

}
