package com.inno.business.management.planification.domain.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.inno.business.management.planification.domain.model.Planification;
import com.inno.business.management.planification.domain.port.in.GetPlanificationsUseCase;

public interface PlanificationRepositoryPort {
    List<Planification> findAll(UUID ownerId, GetPlanificationsUseCase.PlanificationFilter filter);
    Optional<Planification> findById(UUID id);
    Planification save(Planification planification);
    void delete(UUID id);
    boolean existsByIdAndOwnerId(UUID id, UUID ownerId);
}
