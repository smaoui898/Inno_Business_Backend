package com.inno.business.management.planification.domain.port.in;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.inno.business.management.planification.domain.model.Direction;
import com.inno.business.management.planification.domain.model.Planification;

public interface CreatePlanificationUseCase {

    record CreatePlanificationCommand(
        String          ownerEmail,
        List<LocalDate> dates,
        UUID            shiftId,      //null si on va faire manuellement
        String          heureManuelle, 
        Direction       direction,
        UUID            siteId,
        List<UUID>      beneficiaireIds
    ) {}
//on encapsule tout les parametre dans command  donc record et idéale pour ca
    Planification execute(CreatePlanificationCommand command);
}
