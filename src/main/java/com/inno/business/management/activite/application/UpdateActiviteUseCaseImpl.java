package com.inno.business.management.activite.application;

import com.inno.business.auth.domain.model.User;
import com.inno.business.auth.domain.port.out.UserRepositoryPort;
import com.inno.business.management.activite.domain.exception.ActiviteNotFoundException;
import com.inno.business.management.activite.domain.model.Activite;
import com.inno.business.management.activite.domain.port.in.UpdateActiviteUseCase;
import com.inno.business.management.activite.domain.port.out.ActiviteRepositoryPort;
import com.inno.business.management.companie.domain.exception.UnauthorizedAccessException;

public class UpdateActiviteUseCaseImpl implements UpdateActiviteUseCase {

    private final UserRepositoryPort userRepository;
    private final ActiviteRepositoryPort activiteRepository;

    public UpdateActiviteUseCaseImpl(UserRepositoryPort userRepository,
            ActiviteRepositoryPort activiteRepository) {
        this.userRepository = userRepository;
        this.activiteRepository = activiteRepository;
    }

    @Override
    public Activite execute(UpdateActiviteCommand cmd) {
        User user = userRepository.findByEmail(cmd.ownerEmail())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        if (!activiteRepository.existsByIdAndOwnerId(cmd.activiteId(), user.getId())) {
            throw new UnauthorizedAccessException();
        }

        Activite activite;
        activite = activiteRepository.findById(cmd.activiteId())
                .orElseThrow(() -> new ActiviteNotFoundException(cmd.activiteId().toString()));

        activite.rename(cmd.nom());
        return activiteRepository.save(activite);
    }
}
