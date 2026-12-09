package es.caib.pinbal.ejb;

import es.caib.pinbal.logic.intf.dto.IntegracioDiagnosticDto;
import es.caib.pinbal.logic.intf.dto.UsuariDto;
import org.springframework.context.annotation.Primary;
import org.springframework.security.access.prepost.PreAuthorize;

import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;

@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
@Primary
@Stateless
public class DiagnosticService extends AbstractService<es.caib.pinbal.logic.intf.service.DiagnosticService> implements es.caib.pinbal.logic.intf.service.DiagnosticService {

	@Override
	@PreAuthorize("hasRole('PBL_ADMIN')")
	public IntegracioDiagnosticDto diagnostic(String codiIntegracio, UsuariDto usuari) {
		return getDelegateService().diagnostic(codiIntegracio, usuari);
	}
}
