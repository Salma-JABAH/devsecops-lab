// LABORATOIRE SEULEMENT : code volontairement vulnérable. Ne jamais fusionner dans main.
package ma.enset.tasks.service;
import jakarta.persistence.EntityManager;
class SearchLab {
    Object search(EntityManager em, String title) {
        return em.createNativeQuery("SELECT * FROM task WHERE title = :title").setParameter("title", title).getResultList();
    }
}
