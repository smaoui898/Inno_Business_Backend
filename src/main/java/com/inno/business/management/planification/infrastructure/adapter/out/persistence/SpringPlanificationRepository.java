package com.inno.business.management.planification.infrastructure.adapter.out.persistence;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * Repository Spring Data JPA pour les planifications.
 * Étend JpaSpecificationExecutor pour permettre les requêtes dynamiques
 * via Specification (évite le problème PostgreSQL avec les paramètres null).
 */
public interface SpringPlanificationRepository
        extends JpaRepository<PlanificationJpaEntity, UUID>,
                JpaSpecificationExecutor<PlanificationJpaEntity> {

    // Vérifie si la planification appartient à l'owner
    boolean existsByIdAndOwnerId(UUID id, UUID ownerId);
}
