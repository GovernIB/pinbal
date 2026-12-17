package es.caib.pinbal.back.controller;

import es.caib.pinbal.back.command.LimitConsultaRecobrimentCommand;
import es.caib.pinbal.back.datatables.ServerSideRequest;
import es.caib.pinbal.back.datatables.ServerSideResponse;
import es.caib.pinbal.back.helper.AlertHelper;
import es.caib.pinbal.back.helper.RolHelper;
import es.caib.pinbal.logic.intf.dto.LimitConsultaRecobrimentDto;
import es.caib.pinbal.logic.intf.service.LimitConsultaRecobrimentService;
import es.caib.pinbal.logic.intf.service.PropertyService;
import es.caib.pinbal.logic.intf.service.exception.EntitatNotFoundException;
import es.caib.pinbal.logic.intf.service.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.naming.NamingException;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.lang.reflect.InvocationTargetException;
import java.sql.SQLException;

@Slf4j
@Controller
@RequestMapping("/limitConRec")
@RequiredArgsConstructor
public class LimitConsultaRecobrimentController extends BaseController {

	private final PropertyService propertyService;
	private final LimitConsultaRecobrimentService limitConsultaRecobrimentService;

	@GetMapping
	public String get(HttpServletRequest request, Model model) throws Exception {
		if (!RolHelper.isRolActualAdministrador(request))
			return "representantNoAutoritzat";
		return "limitConsultaRecobrimentList";
	}

	@GetMapping(value = "/datatable", produces="application/json")
	@ResponseBody
	public ServerSideResponse<LimitConsultaRecobrimentDto, Long> datatable(HttpServletRequest request, Model model)
		throws IllegalAccessException, InvocationTargetException, NoSuchMethodException, NamingException,
		SQLException, EntitatNotFoundException {
		ServerSideRequest serverSideRequest = new ServerSideRequest(request);

		Page<LimitConsultaRecobrimentDto> page = limitConsultaRecobrimentService.findAllPaged(
			serverSideRequest.toPageable());

		return new ServerSideResponse<LimitConsultaRecobrimentDto, Long>(serverSideRequest, page);
	}

	private void formModel(Model model) {
		model.addAttribute("placeholderLimitMinutLaboral", propertyService.get("es.caib.pinbal.limit.minut.laboral", "4"));
		model.addAttribute("placeholderLimitMinutNoLaboral", propertyService.get("es.caib.pinbal.limit.minut.no.laboral", "8"));
		model.addAttribute("placeholderLimitDiaLaboral", propertyService.get("es.caib.pinbal.limit.dia.laboral", "8000"));
		model.addAttribute("placeholderLimitDiaNoLaboral", propertyService.get("es.caib.pinbal.limit.dia.no.laboral", "10000"));
	}

	@GetMapping("/new")
	public String create(
		HttpServletRequest request,
		Model model) throws EntitatNotFoundException {
		return update(request, (Long)null, model);
	}
	@GetMapping("/{limitId}")
	public String update(
		HttpServletRequest request,
		@PathVariable Long limitId,
		Model model) throws EntitatNotFoundException {
		if (!RolHelper.isRolActualAdministrador(request))
			return "representantNoAutoritzat";
		LimitConsultaRecobrimentDto limit = null;
		if (limitId != null) {
			limit = limitConsultaRecobrimentService.findById(limitId);
		};
		LimitConsultaRecobrimentCommand command;
		if (limit != null) {
			command = LimitConsultaRecobrimentCommand.asCommand(limit);
		} else {
			command = new LimitConsultaRecobrimentCommand();
		}
		model.addAttribute(command);
		formModel(model);
		return "limitConsultaRecobrimentForm";
	}

	@PostMapping("/save")
	public String save(
		HttpServletRequest request,
		@Valid LimitConsultaRecobrimentCommand command,
		BindingResult bindingResult,
		Model model) throws EntitatNotFoundException, NotFoundException {
		if (!RolHelper.isRolActualAdministrador(request))
			return "representantNoAutoritzat";

		if (bindingResult.hasErrors()) {
			formModel(model);
			return "limitConsultaRecobrimentForm";
		}

		LimitConsultaRecobrimentDto limit = command.asDto();

		try {
			if (command.getId() != null) {
				limitConsultaRecobrimentService.update(limit);
				return getModalControllerReturnValueSuccess(
					request,
					"redirect:../limitConRec",
					"limit.consulta.recobriment.controller.modificat.ok");
			} else {
				limitConsultaRecobrimentService.create(limit);
				return getModalControllerReturnValueSuccess(
					request,
					"redirect:../limitConRec",
					"limit.consulta.recobriment.controller.creat.ok");
			}
		} catch (Exception e) {
			AlertHelper.error(
				request,
				"Error : " + e.getClass() + " " + e.getMessage());
			return "limitCanviEstatForm";
		}
	}

	@GetMapping("/{limitId}/delete")
	public String delete(
		HttpServletRequest request,
		@PathVariable Long limitId) throws NotFoundException {
		if (!RolHelper.isRolActualAdministrador(request))
			return "representantNoAutoritzat";
		try {
			limitConsultaRecobrimentService.delete(limitId);
			AlertHelper.success(
				request,
				getMessage(
					request,
					"limit.consulta.recobriment.controller.esborrat.ok"));
		} catch (Exception e) {
			AlertHelper.error(
				request,
				getMessage(
					request,
					"limit.consulta.recobriment.controller.esborrat.error",
					new Object[] {e.getMessage()}));
		}
		return "redirect:../../limitConRec";
	}

}
