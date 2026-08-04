package com.inno.business.management.companie.application;

import com.inno.business.auth.domain.model.User;
import com.inno.business.auth.domain.port.out.PasswordEncoderPort;
import com.inno.business.auth.domain.port.out.UserRepositoryPort;
import com.inno.business.auth.domain.valueobject.Email;
import com.inno.business.management.companie.domain.exception.UnauthorizedAccessException;
import com.inno.business.management.companie.domain.ports.in.ChangeManagerPasswordUseCase;
import com.inno.business.management.companie.domain.ports.out.ManagerRepositoryPort;

public class ChangeManagerPasswordUseCaseImpl implements ChangeManagerPasswordUseCase {

    private final UserRepositoryPort userRepository;
    private final ManagerRepositoryPort managerRepository;
    private final PasswordEncoderPort passwordEncoder;

    public ChangeManagerPasswordUseCaseImpl(UserRepositoryPort userRepository,
                                            ManagerRepositoryPort managerRepository,
                                            PasswordEncoderPort passwordEncoder) {
        this.userRepository = userRepository;
        this.managerRepository = managerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void execute(ChangeManagerPasswordCommand cmd) {
        User owner = userRepository.findByEmail(cmd.ownerEmail())
                .orElseThrow(() -> new RuntimeException("Owner non trouvé"));

        User manager = managerRepository.findById(cmd.managerId())
                .orElseThrow(() -> new RuntimeException("Manager non trouvé"));

        if (!owner.getId().equals(manager.getCreatedByUserId())) {
            throw new UnauthorizedAccessException();
        }

        managerRepository.updatePassword(manager.getId(), passwordEncoder.encode(cmd.newPassword()));
    }
}