package app.repository;

import app.model.ServiceTimeSlot;

public class ServiceTimeSlotRepository extends JpaRepository<ServiceTimeSlot> {

    public ServiceTimeSlotRepository() {
        super(ServiceTimeSlot.class);
    }
}
