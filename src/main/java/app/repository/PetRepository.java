package app.repository;

import app.model.Pet;
import app.model.User;

import java.util.List;

public class PetRepository extends JpaRepository<Pet> {

    public PetRepository() {
        super(Pet.class);
    }

    public List<Pet> findByOwner(User owner) {
        return many("SELECT p FROM Pet p WHERE p.owner = :owner ORDER BY p.name",
                "owner", owner);
    }

    public List<Pet> findByOwnerWithReservations(User owner) {
        return many("SELECT p FROM Pet p LEFT JOIN FETCH p.reservations "
                        + "WHERE p.owner = :owner ORDER BY p.name",
                "owner", owner);
    }
}
