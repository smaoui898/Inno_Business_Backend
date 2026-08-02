package com.inno.business.management.planification.application;

import java.util.UUID;

import com.inno.business.auth.domain.model.User;
import com.inno.business.auth.domain.port.out.UserRepositoryPort;
import com.inno.business.management.companie.domain.exception.UnauthorizedAccessException;
import com.inno.business.management.planification.domain.exception.PlanificationNotFoundException;
import com.inno.business.management.planification.domain.model.Planification;
import com.inno.business.management.planification.domain.port.in.CancelPlanificationUseCase;
import com.inno.business.management.planification.domain.port.out.PlanificationRepositoryPort;

public class CancelPlanificationUseCaseImpl implements CancelPlanificationUseCase {

    private final UserRepositoryPort          userRepository;
    private final PlanificationRepositoryPort planifRepository;

    public CancelPlanificationUseCaseImpl(UserRepositoryPort userRepository,
                                          PlanificationRepositoryPort planifRepository) {
        this.userRepository   = userRepository;
        this.planifRepository = planifRepository;
    }

    @Override
    public void execute(String ownerEmail, UUID planificationId) {
        User owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        if (!planifRepository.existsByIdAndOwnerId(planificationId, owner.getId()))
            throw new UnauthorizedAccessException();

        Planification planif = planifRepository.findById(planificationId)
                .orElseThrow(() -> new PlanificationNotFoundException(planificationId.toString()));

        planif.annuler();
        planifRepository.save(planif);
    }
}
