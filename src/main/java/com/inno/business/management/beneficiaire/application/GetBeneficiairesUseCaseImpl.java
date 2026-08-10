package com.inno.business.management.beneficiaire.application;

import java.util.List;
import java.util.UUID;

import com.inno.business.auth.domain.model.User;
import com.inno.business.auth.domain.port.out.UserRepositoryPort;
import com.inno.business.auth.infrastructure.adapter.out.persistence.CompanyJpaEntity;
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

   @Override
    public PagedResult execute(String ownerEmail, BeneficiaireFilter filter,
                               UUID activeSocieteId) {
        User user = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        UUID societeId;

        if (activeSocieteId != null) {
            //  Vérification accès à cette société 
            boolean hasAccess;
            if ("ROLE_MANAGER".equals(user.getRole())) {
                hasAccess = companyRepository.findAllByManagerId(user.getId())
                        .stream()
                        .anyMatch(c -> c.getId().equals(activeSocieteId));
            } else {
                hasAccess = companyRepository.existsByIdAndUserId(
                        activeSocieteId, user.getId());
            }
            if (!hasAccess) throw new UnauthorizedAccessException();
            societeId = activeSocieteId;

        } else {
            //  Fallback : première société accessible 
            List<CompanyJpaEntity> companies =
                    "ROLE_MANAGER".equals(user.getRole())
                            ? companyRepository.findAllByManagerId(user.getId())
                            : companyRepository.findAllByUserId(user.getId());

            if (companies.isEmpty())
                return new PagedResult(List.of(), 0, 0, 0);

            societeId = companies.get(0).getId();
        }

        return beneficiaireRepository.findAll(societeId, filter);
    }
}
