package com.inno.business.management.companie.domain.ports.in;

import java.util.UUID;

public interface AssignManagerUseCase {

    void execute(AssignManagerCommand command);

    record AssignManagerCommand(String ownerEmail, UUID societeId, java.util.List<UUID> managerIds) {}
}
