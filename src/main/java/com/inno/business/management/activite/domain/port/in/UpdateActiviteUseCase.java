package com.inno.business.management.activite.domain.port.in;

import java.util.UUID;

import com.inno.business.management.activite.domain.model.Activite;

public interface UpdateActiviteUseCase {

    record UpdateActiviteCommand(
            String ownerEmail,
            UUID activiteId,
            String nom
            ) {

    }

    Activite execute(UpdateActiviteCommand command);
}
