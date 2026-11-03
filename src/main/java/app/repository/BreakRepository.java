package app.repository;

import app.model.Break;

public class BreakRepository extends JpaRepository<Break> {

    public BreakRepository() {
        super(Break.class);
    }
}
