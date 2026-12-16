package es.caib.pinbal.logic.intf.service;

import es.caib.pinbal.logic.intf.dto.IntegracioDiagnosticDto;
import es.caib.pinbal.logic.intf.dto.UsuariDto;
import org.springframework.security.access.prepost.PreAuthorize;

public interface DiagnosticService {

	@PreAuthorize("hasRole('PBL_ADMIN')")
	public IntegracioDiagnosticDto diagnostic(String codiIntegracio, UsuariDto usuari);
}
