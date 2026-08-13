package com.inno.business.management.activite.application;

import com.inno.business.auth.domain.model.User;
import com.inno.business.auth.domain.port.out.UserRepositoryPort;
import com.inno.business.auth.infrastructure.adapter.out.persistence.SpringCompanyRepository;
import com.inno.business.management.activite.domain.exception.ActiviteNotFoundException;
import com.inno.business.management.activite.domain.model.Activite;
import com.inno.business.management.activite.domain.port.in.UpdateActiviteUseCase;
import com.inno.business.management.activite.domain.port.out.ActiviteRepositoryPort;
import com.inno.business.management.companie.domain.exception.UnauthorizedAccessException;

public class UpdateActiviteUseCaseImpl implements UpdateActiviteUseCase {

    private final UserRepositoryPort userRepository;
    private final ActiviteRepositoryPort activiteRepository;
    private final SpringCompanyRepository companyRepository;

    public UpdateActiviteUseCaseImpl(UserRepositoryPort userRepository,
            ActiviteRepositoryPort activiteRepository,
            SpringCompanyRepository companyRepository) {
        this.userRepository = userRepository;
        this.activiteRepository = activiteRepository;
        this.companyRepository = companyRepository;
    }

    @Override
    public Activite execute(UpdateActiviteCommand cmd) {
        User user = userRepository.findByEmail(cmd.ownerEmail())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        Activite activite = activiteRepository.findById(cmd.activiteId())
                .orElseThrow(() -> new ActiviteNotFoundException(cmd.activiteId().toString()));

        // Accès : owner OU manager assigné à la société de l'activité
        boolean autorise = companyRepository.existsByIdAndUserId(activite.getSocieteId(), user.getId())
                        || companyRepository.existsByIdAndManagerId(activite.getSocieteId(), user.getId());
        if (!autorise) throw new UnauthorizedAccessException();

        activite.rename(cmd.nom());
        return activiteRepository.save(activite);
    }
}