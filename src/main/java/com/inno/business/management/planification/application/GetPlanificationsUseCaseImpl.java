package com.inno.business.management.planification.application;

import java.util.List;
import java.util.UUID;

import com.inno.business.auth.domain.model.User;
import com.inno.business.auth.domain.port.out.UserRepositoryPort;
import com.inno.business.management.planification.domain.model.Planification;
import com.inno.business.management.planification.domain.port.in.GetPlanificationsUseCase;
import com.inno.business.management.planification.domain.port.out.PlanificationRepositoryPort;

public class GetPlanificationsUseCaseImpl implements GetPlanificationsUseCase {

    private final UserRepositoryPort          userRepository;
    private final PlanificationRepositoryPort planifRepository;

    public GetPlanificationsUseCaseImpl(UserRepositoryPort userRepository,PlanificationRepositoryPort planifRepository) {
        this.userRepository   = userRepository;
        this.planifRepository = planifRepository;
    }

    @Override
    public List<Planification> execute(String ownerEmail, PlanificationFilter filter) {
        User owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        UUID ownerId = "ROLE_MANAGER".equals(owner.getRole())
                ? owner.getCreatedByUserId()
                : owner.getId();
        return planifRepository.findAll(ownerId, filter);
    }
}
