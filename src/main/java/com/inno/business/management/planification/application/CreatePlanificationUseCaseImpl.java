package com.inno.business.management.planification.application;

import java.time.LocalDateTime;
import java.util.UUID;

import com.inno.business.auth.domain.model.User;
import com.inno.business.auth.domain.port.out.UserRepositoryPort;
import com.inno.business.auth.infrastructure.adapter.out.persistence.SpringCompanyRepository;
import com.inno.business.management.companie.domain.exception.UnauthorizedAccessException;
import com.inno.business.management.planification.domain.model.Planification;
import com.inno.business.management.planification.domain.model.StatutPlanification;
import com.inno.business.management.planification.domain.port.in.CreatePlanificationUseCase;
import com.inno.business.management.planification.domain.port.out.PlanificationRepositoryPort;
import com.inno.business.management.sites.domain.exception.SiteNotFoundException;
import com.inno.business.management.sites.domain.port.out.SiteRepositoryPort;


public class CreatePlanificationUseCaseImpl implements CreatePlanificationUseCase {

    private final UserRepositoryPort          userRepository;
    private final PlanificationRepositoryPort planifRepository;
    private final SiteRepositoryPort          siteRepository;
    private final SpringCompanyRepository     companyRepository;

    public CreatePlanificationUseCaseImpl(UserRepositoryPort userRepository,PlanificationRepositoryPort planifRepository,SiteRepositoryPort siteRepository,SpringCompanyRepository companyRepository) {
        this.userRepository   = userRepository;
        this.planifRepository = planifRepository;
        this.siteRepository   = siteRepository;
        this.companyRepository = companyRepository;
    }

    @Override
    public Planification execute(CreatePlanificationCommand cmd) {
        User owner = userRepository.findByEmail(cmd.ownerEmail())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        // Vérifie que le site appartient au groupe de l'owner
        var site = siteRepository.findById(cmd.siteId())
                .orElseThrow(() -> new SiteNotFoundException(cmd.siteId().toString()));

        // Accès : owner OU manager assigné à la société
        boolean autorise = companyRepository.existsByIdAndUserId(site.getSocieteId(), owner.getId())
                        || companyRepository.existsByIdAndManagerId(site.getSocieteId(), owner.getId());
        if (!autorise) throw new UnauthorizedAccessException();

        // La planification appartient au GROUPE (owner racine), même créée par un manager
        UUID ownerId = "ROLE_MANAGER".equals(owner.getRole())
                ? owner.getCreatedByUserId()
                : owner.getId();

        Planification planification = new Planification(
                UUID.randomUUID(),
                ownerId,
                cmd.dates(),
                cmd.shiftId(),
                cmd.heureManuelle(),
                cmd.direction(),
                cmd.siteId(),
                cmd.beneficiaireIds(),
                StatutPlanification.ACTIVE,
                LocalDateTime.now()
        );

        return planifRepository.save(planification);
    }
}
