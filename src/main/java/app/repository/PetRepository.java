package app.repository;

import app.model.Pet;
import app.model.User;
import app.util.JpaUtil;
import jakarta.persistence.EntityManager;

import java.util.List;

public class PetRepository extends JpaRepository<Pet> {

    public PetRepository() {
        super(Pet.class);
    }

    public List<Pet> findByOwner(User owner) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery("SELECT p FROM Pet p WHERE p.owner = :owner ORDER BY p.name",
                            Pet.class)
                    .setParameter("owner", owner)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Pet> findByOwnerWithReservations(User owner) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            return em.createQuery("SELECT p FROM Pet p LEFT JOIN FETCH p.reservations "
                            + "WHERE p.owner = :owner ORDER BY p.name", Pet.class)
                    .setParameter("owner", owner)
                    .getResultList();
        } finally {
            em.close();
        }
    }
}
