package es.caib.pinbal.persist.repository;

import es.caib.pinbal.logic.intf.dto.IntegracioAccioEstatEnumDto;
import es.caib.pinbal.logic.intf.dto.IntegracioAccioTipusEnumDto;
import es.caib.pinbal.persist.config.PersistenceTestConfig;
import es.caib.pinbal.persist.entity.IntegracioAccioEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * #378: el canvi de codi d'usuari actualitza l'usuari de les accions del monitor d'integracions.
 */
@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = PersistenceTestConfig.class)
@Transactional
public class IntegracioAccioRepositoryIntegrationTest {

	@PersistenceContext
	private EntityManager entityManager;
	@Autowired
	private IntegracioAccioRepository repository;

	private Long crearAccio(String codi, String codiUsuari) {
		IntegracioAccioEntity accio = IntegracioAccioEntity.getBuilder(
				codi, "PET-" + codi, new Date(), "Acció " + codi, IntegracioAccioTipusEnumDto.ENVIAMENT,
				10L, IntegracioAccioEstatEnumDto.OK, null, null, null)
				.codiUsuari(codiUsuari)
				.build();
		return repository.saveAndFlush(accio).getId();
	}

	@Test
	public void updateCodiUsuari_nomesCanviaLesAccionsDeLUsuariAntic() {
		Long accioAntic1 = crearAccio("A1", "antic");
		Long accioAntic2 = crearAccio("A2", "antic");
		Long accioAltre = crearAccio("A3", "altre");

		int registres = repository.updateCodiUsuari("antic", "nou");
		entityManager.clear();

		assertEquals(2, registres);
		assertEquals("nou", repository.findById(accioAntic1).get().getCodiUsuari());
		assertEquals("nou", repository.findById(accioAntic2).get().getCodiUsuari());
		assertEquals("altre", repository.findById(accioAltre).get().getCodiUsuari());
	}
}
