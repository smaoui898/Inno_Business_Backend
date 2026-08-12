package com.inno.business.management.planification.domain.port.in;
// on obtenue la planification avec filtration

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.inno.business.management.planification.domain.model.Planification;

public interface GetPlanificationsUseCase {

    record PlanificationFilter(
        LocalDate dateDebut,
        LocalDate dateFin,
        UUID      shiftId,
        UUID      siteId,
        String    statut     
    ) {}

    List<Planification> execute(String ownerEmail, PlanificationFilter filter);
}
