package com.inno.business.management.activite.infrastructure.adapter.out.persistence;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringActiviteRepository
        extends JpaRepository<ActiviteJpaEntity, UUID> {

    List<ActiviteJpaEntity> findAllBySocieteId(UUID societeId);

    boolean existsByIdAndOwnerId(UUID id, UUID ownerId);
}
