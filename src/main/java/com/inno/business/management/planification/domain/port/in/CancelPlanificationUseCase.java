package com.inno.business.management.planification.domain.port.in;

import java.util.UUID;

public interface CancelPlanificationUseCase {
    void execute(String ownerEmail, UUID planificationId);
}
