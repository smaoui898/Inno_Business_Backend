package com.inno.business.management.activite.domain.port.in;

import java.util.UUID;

public interface DeleteActiviteUseCase {

    void execute(String ownerEmail, UUID activiteId);
}
