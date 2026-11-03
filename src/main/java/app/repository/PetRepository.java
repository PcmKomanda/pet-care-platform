package app.repository;

import app.model.Pet;

public class PetRepository extends JpaRepository<Pet> {

    public PetRepository() {
        super(Pet.class);
    }
}
