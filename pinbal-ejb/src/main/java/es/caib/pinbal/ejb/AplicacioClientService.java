package es.caib.pinbal.ejb;

import es.caib.pinbal.logic.intf.dto.AplicacioClientApiEnumDto;
import es.caib.pinbal.logic.intf.dto.AplicacioClientDto;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import javax.annotation.security.RolesAllowed;
import javax.ejb.Stateless;
import javax.ejb.TransactionAttribute;
import javax.ejb.TransactionAttributeType;

/**
 * EJB que implementa AplicacioClientService. Accedeix a la funcionalitat del service Spring amb una clase delegada.
 *
 * @author Límit Tecnologies
 */
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
@Primary
@Stateless
public class AplicacioClientService extends AbstractService<es.caib.pinbal.logic.intf.service.AplicacioClientService> implements es.caib.pinbal.logic.intf.service.AplicacioClientService {

	@Override
	@RolesAllowed("PBL_WS")
	public void registrarPeticio(
			AplicacioClientApiEnumDto api,
			String client,
			String ip,
			boolean error) {
		getDelegateService().registrarPeticio(api, client, ip, error);
	}

	@Override
	@RolesAllowed("PBL_ADMIN")
	public Page<AplicacioClientDto> findAmbFiltrePaginat(
			String text,
			AplicacioClientApiEnumDto api,
			Pageable pageable) {
		return getDelegateService().findAmbFiltrePaginat(text, api, pageable);
	}

}
