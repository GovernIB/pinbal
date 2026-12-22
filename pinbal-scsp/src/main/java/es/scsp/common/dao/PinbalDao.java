/**
 * 
 */
package es.scsp.common.dao;

import org.hibernate.Session;
import org.hibernate.Transaction;
import org.springframework.stereotype.Component;

/**
 * Dao per a desar i esborrar registres de les taules SCSP.
 *
 * @author Limit Tecnologies <limit@limit.es>
 */
@Component
public class PinbalDao extends BaseDao {

	/**
	 * Insereix el registre si és nou i, si no, l'actualitza.
	 *
	 * <p>No es pot dir {@code save}: aquesta classe estén {@link BaseDao} en tipus cru, i la
	 * sobrecàrrega heretada {@code save(T)} queda com a {@code save(Serializable)}. Per a qualsevol
	 * entitat (totes són {@code Serializable}) és més específica que {@code save(Object)}, així que
	 * {@code pinbalDao.save(entitat)} executava {@code BaseDao.save}, és a dir {@code session.save}.
	 * Amb un registre ja existent això insereix una còpia en lloc d'actualitzar-lo.</p>
	 */
	public void saveOrUpdate(Object o) {
		Session session = getSessionFactory().getCurrentSession();
		Transaction tx = session.beginTransaction();
		session.saveOrUpdate(o);
		tx.commit();
	}

	public void delete(Object o) {
		Session session = getSessionFactory().getCurrentSession();
	    Transaction tx = session.beginTransaction();
	    session.delete(o);
	    tx.commit();
	}

}
