package com.inno.business.management.activite.domain.port.in;

import java.util.UUID;

import com.inno.business.management.activite.domain.model.Activite;

public interface CreateActiviteUseCase {

    record CreateActiviteCommand(
            String ownerEmail,
            UUID societeId,
            String nom) {

    }

    Activite execute(CreateActiviteCommand command);
}
