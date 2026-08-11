package com.inno.business.management.beneficiaire.application;

import java.util.List;
import java.util.UUID;

import com.inno.business.auth.domain.model.User;
import com.inno.business.auth.domain.port.out.UserRepositoryPort;
import com.inno.business.auth.infrastructure.adapter.out.persistence.SpringCompanyRepository;
import com.inno.business.management.beneficiaire.domain.port.in.GetBeneficiairesUseCase;
import com.inno.business.management.beneficiaire.domain.port.out.BeneficiaireRepositoryPort;
import com.inno.business.management.companie.domain.exception.UnauthorizedAccessException;

public class GetBeneficiairesUseCaseImpl implements GetBeneficiairesUseCase {

    private final UserRepositoryPort userRepository;
    private final BeneficiaireRepositoryPort beneficiaireRepository;
    private final SpringCompanyRepository companyRepository;

    public GetBeneficiairesUseCaseImpl(UserRepositoryPort userRepository,
            BeneficiaireRepositoryPort beneficiaireRepository,
            SpringCompanyRepository companyRepository) {
        this.userRepository = userRepository;
        this.beneficiaireRepository = beneficiaireRepository;
        this.companyRepository = companyRepository;
    }

    public PagedResult execute(String ownerEmail, BeneficiaireFilter filter) {
        User owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        UUID societeId = filter.societeId();
        if (societeId == null) {
            // aucune société active fournie → rien à afficher
            return new PagedResult(List.of(), 0, 0, 0);
        }

        // Accès si owner OU manager assigné (comme Phase X)
        boolean autorise = companyRepository.existsByIdAndUserId(societeId, owner.getId())
                        || companyRepository.existsByIdAndManagerId(societeId, owner.getId());
        if (!autorise) throw new UnauthorizedAccessException();

        return beneficiaireRepository.findAll(societeId, filter);
    }

}
