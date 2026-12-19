package app.repository;

import app.model.ServiceReport;

public class ServiceReportRepository extends JpaRepository<ServiceReport> {

    public ServiceReportRepository() {
        super(ServiceReport.class);
    }

    public ServiceReport findByReservationId(int reservationId) {
        return first("SELECT r FROM ServiceReport r WHERE r.reservation.id = :id",
                "id", reservationId);
    }
}
