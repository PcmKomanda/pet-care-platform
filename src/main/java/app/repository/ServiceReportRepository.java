package app.repository;

import app.model.ServiceReport;

public class ServiceReportRepository extends JpaRepository<ServiceReport> {

    public ServiceReportRepository() {
        super(ServiceReport.class);
    }
}
