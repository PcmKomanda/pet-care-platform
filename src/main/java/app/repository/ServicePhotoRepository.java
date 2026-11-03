package app.repository;

import app.model.ServicePhoto;

public class ServicePhotoRepository extends JpaRepository<ServicePhoto> {

    public ServicePhotoRepository() {
        super(ServicePhoto.class);
    }
}
