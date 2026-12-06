package org.example.veportal.repository;

import java.util.List;
import org.example.veportal.entity.PortalResource;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PortalResourceRepository extends JpaRepository<PortalResource, Long> {
    List<PortalResource> findAllByOrderByCategoryAscCreatedAtDescIdDesc();
}
