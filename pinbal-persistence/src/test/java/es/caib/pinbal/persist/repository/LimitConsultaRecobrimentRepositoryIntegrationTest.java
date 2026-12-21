package es.caib.pinbal.persist.repository;

import es.caib.pinbal.persist.config.PersistenceTestConfig;
import es.caib.pinbal.persist.entity.LimitConsultaRecobriment;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * #378: el canvi de codi d'usuari traspassa el límit de consultes de recobriment al codi nou.
 */
@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = PersistenceTestConfig.class)
@Transactional
public class LimitConsultaRecobrimentRepositoryIntegrationTest {

	@PersistenceContext
	private EntityManager entityManager;
	@Autowired
	private LimitConsultaRecobrimentRepository repository;

	private void crearLimit(String usuariCodi, int limitDiaLaboral) {
		repository.saveAndFlush(LimitConsultaRecobriment.getBuilder(
				usuariCodi, "Límit " + usuariCodi, 4, 4, limitDiaLaboral, limitDiaLaboral).build());
	}

	private int canviaCodi(String codiAntic, String codiNou) {
		int registres = repository.deleteUsuariCodiSiDuplicat(codiAntic, codiNou);
		registres += repository.updateUsuariCodi(codiAntic, codiNou);
		entityManager.clear();
		return registres;
	}

	@Test
	public void canviCodi_usuariNouSenseLimit_elLimitPassaAlCodiNou() {
		crearLimit("antic", 11);
		crearLimit("altre", 99);

		assertEquals(1, canviaCodi("antic", "nou"));

		assertNull(repository.findByUsuariCodi("antic"));
		LimitConsultaRecobriment limit = repository.findByUsuariCodi("nou");
		assertNotNull(limit);
		assertEquals(Integer.valueOf(11), limit.getLimitDiaLaboral());
		assertNotNull(repository.findByUsuariCodi("altre"));
	}

	@Test
	public void canviCodi_fusioAmbUsuariAmbLimit_esMantéElDeLUsuariNou() {
		crearLimit("antic", 11);
		crearLimit("nou", 22);

		assertEquals(1, canviaCodi("antic", "nou"));

		assertNull(repository.findByUsuariCodi("antic"));
		assertEquals(Integer.valueOf(22), repository.findByUsuariCodi("nou").getLimitDiaLaboral());
		assertEquals(1, repository.count());
	}

	@Test
	public void canviCodi_usuariAnticSenseLimit_noModificaRes() {
		crearLimit("nou", 22);

		assertEquals(0, canviaCodi("antic", "nou"));

		assertEquals(Integer.valueOf(22), repository.findByUsuariCodi("nou").getLimitDiaLaboral());
		assertEquals(1, repository.count());
	}
}
