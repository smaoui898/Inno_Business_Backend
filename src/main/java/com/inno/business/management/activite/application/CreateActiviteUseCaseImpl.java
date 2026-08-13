package com.inno.business.management.activite.application;

import java.time.LocalDateTime;

import com.inno.business.auth.domain.model.User;
import com.inno.business.auth.domain.port.out.UserRepositoryPort;
import com.inno.business.auth.infrastructure.adapter.out.persistence.SpringCompanyRepository;
import com.inno.business.management.activite.domain.model.Activite;
import com.inno.business.management.activite.domain.port.in.CreateActiviteUseCase;
import com.inno.business.management.activite.domain.port.in.CreateActiviteUseCase.CreateActiviteCommand;
import com.inno.business.management.activite.domain.port.out.ActiviteRepositoryPort;
import com.inno.business.management.companie.domain.exception.UnauthorizedAccessException;

public class CreateActiviteUseCaseImpl implements CreateActiviteUseCase {

    private final UserRepositoryPort userRepository;
    private final ActiviteRepositoryPort activiteRepository;
    private final SpringCompanyRepository companyRepository;

    public CreateActiviteUseCaseImpl(UserRepositoryPort userRepository,ActiviteRepositoryPort activiteRepository,SpringCompanyRepository companyRepository) {
        this.userRepository = userRepository;
        this.activiteRepository = activiteRepository;
        this.companyRepository = companyRepository;
    }

    public Activite execute(CreateActiviteCommand cmd) {
        User user = userRepository.findByEmail(cmd.ownerEmail())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        // Accès : owner OU manager assigné à la société
        boolean autorise = companyRepository.existsByIdAndUserId(cmd.societeId(), user.getId())
                        || companyRepository.existsByIdAndManagerId(cmd.societeId(), user.getId());
        if (!autorise) throw new UnauthorizedAccessException();

        return activiteRepository.save(new Activite(
                null,
                user.getId(),
                cmd.societeId(),
                cmd.nom(),
                LocalDateTime.now()
        ));
    }
}
