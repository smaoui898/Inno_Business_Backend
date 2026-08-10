package com.inno.business.management.activite.application;

import java.util.UUID;

import com.inno.business.auth.domain.model.User;
import com.inno.business.auth.domain.port.out.UserRepositoryPort;
import com.inno.business.management.activite.domain.exception.ActiviteNotFoundException;
import com.inno.business.management.activite.domain.port.in.DeleteActiviteUseCase;
import com.inno.business.management.activite.domain.port.out.ActiviteRepositoryPort;
import com.inno.business.management.companie.domain.exception.UnauthorizedAccessException;

public class DeleteActiviteUseCaseImpl implements DeleteActiviteUseCase {

    private final UserRepositoryPort     userRepository;
    private final ActiviteRepositoryPort activiteRepository;

    public DeleteActiviteUseCaseImpl(UserRepositoryPort userRepository,
                                     ActiviteRepositoryPort activiteRepository) {
        this.userRepository    = userRepository;
        this.activiteRepository = activiteRepository;
    }

    @Override
    public void execute(String ownerEmail, UUID activiteId) {
        User user = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        if (!activiteRepository.existsByIdAndOwnerId(activiteId, user.getId()))
            throw new UnauthorizedAccessException();

        activiteRepository.findById(activiteId)
                .orElseThrow(() -> new ActiviteNotFoundException(activiteId.toString()));

        activiteRepository.delete(activiteId);
    }
}