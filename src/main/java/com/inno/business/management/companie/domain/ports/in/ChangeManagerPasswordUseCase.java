package com.inno.business.management.companie.domain.ports.in;

import java.util.UUID;

public interface ChangeManagerPasswordUseCase {
    record ChangeManagerPasswordCommand(String ownerEmail, UUID managerId, String newPassword) {}
    void execute(ChangeManagerPasswordCommand command);
}