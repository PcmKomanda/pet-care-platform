package app.repository;

import app.model.ServiceReport;
import app.util.JpaUtil;
import jakarta.persistence.EntityManager;

import java.util.List;

public class ServiceReportRepository extends JpaRepository<ServiceReport> {

    public ServiceReportRepository() {
        super(ServiceReport.class);
    }

    public ServiceReport findByReservationId(int reservationId) {
        EntityManager em = JpaUtil.createEntityManager();
        try {
            List<ServiceReport> reports = em.createQuery(
                            "SELECT r FROM ServiceReport r WHERE r.reservation.id = :id",
                            ServiceReport.class)
                    .setParameter("id", reservationId)
                    .setMaxResults(1)
                    .getResultList();
            return reports.isEmpty() ? null : reports.get(0);
        } finally {
            em.close();
        }
    }
}
