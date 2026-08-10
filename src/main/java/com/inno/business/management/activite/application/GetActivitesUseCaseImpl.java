package com.inno.business.management.activite.application;

import java.util.List;
import java.util.UUID;

import com.inno.business.auth.domain.model.User;
import com.inno.business.auth.domain.port.out.UserRepositoryPort;
import com.inno.business.auth.infrastructure.adapter.out.persistence.SpringCompanyRepository;
import com.inno.business.management.activite.domain.model.Activite;
import com.inno.business.management.activite.domain.port.in.GetActivitesUseCase;
import com.inno.business.management.activite.domain.port.out.ActiviteRepositoryPort;
import com.inno.business.management.companie.domain.exception.UnauthorizedAccessException;

public class GetActivitesUseCaseImpl implements GetActivitesUseCase {

    private final UserRepositoryPort userRepository;
    private final ActiviteRepositoryPort activiteRepository;
    private final SpringCompanyRepository companyRepository;

    public GetActivitesUseCaseImpl(UserRepositoryPort userRepository, ActiviteRepositoryPort activiteRepository, SpringCompanyRepository companyRepository) {
        this.userRepository = userRepository;
        this.activiteRepository = activiteRepository;
        this.companyRepository = companyRepository;
    }

    @Override
    public List<Activite> execute(String ownerEmail, UUID societeId) {
        User user = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        if (societeId != null) {
            boolean hasAccess;
            if ("ROLE_MANAGER".equals(user.getRole())) {
                hasAccess = companyRepository.findAllByManagerId(user.getId())
                        .stream().anyMatch(c -> c.getId().equals(societeId));
            } else {
                hasAccess = companyRepository.existsByIdAndUserId(societeId, user.getId());
            }
            if (!hasAccess) {
                throw new UnauthorizedAccessException();
            }
        }

        return societeId != null
                ? activiteRepository.findAllBySocieteId(societeId)
                : List.of();
    }
}
