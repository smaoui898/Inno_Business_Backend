package com.inno.business.management.sites.application;

import java.time.LocalDateTime;

import org.springframework.transaction.annotation.Transactional;

import com.inno.business.auth.domain.model.User;
import com.inno.business.auth.domain.port.out.PasswordEncoderPort;
import com.inno.business.auth.domain.port.out.UserRepositoryPort;
import com.inno.business.auth.domain.valueobject.Email;
import com.inno.business.auth.infrastructure.adapter.out.persistence.SpringCompanyRepository;
import com.inno.business.management.companie.domain.exception.UnauthorizedAccessException;
import com.inno.business.management.sites.domain.exception.SiteNotFoundException;
import com.inno.business.management.sites.domain.model.Site;
import com.inno.business.management.sites.domain.port.in.AssignSiteResponsableUseCase;
import com.inno.business.management.sites.domain.port.out.SiteRepositoryPort;

public class AssignSiteResponsableUseCaseImpl implements AssignSiteResponsableUseCase {

    private final UserRepositoryPort      userRepository;
    private final SiteRepositoryPort      siteRepository;
    private final PasswordEncoderPort     passwordEncoder;
    private final SpringCompanyRepository companyRepository;

    public AssignSiteResponsableUseCaseImpl(UserRepositoryPort userRepository,
                                            SiteRepositoryPort siteRepository,
                                            PasswordEncoderPort passwordEncoder,
                                            SpringCompanyRepository companyRepository) {
        this.userRepository    = userRepository;
        this.siteRepository    = siteRepository;
        this.passwordEncoder   = passwordEncoder;
        this.companyRepository = companyRepository;
    }

    @Override
    @Transactional
    public Site execute(AssignResponsableCommand cmd) {
        User owner = userRepository.findByEmail(cmd.ownerEmail())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        Site site = siteRepository.findById(cmd.siteId())
                .orElseThrow(() -> new SiteNotFoundException(cmd.siteId().toString()));

        // Même autorisation que Phase X : owner OU manager assigné
        boolean autorise = companyRepository.existsByIdAndUserId(site.getSocieteId(), owner.getId())
                        || companyRepository.existsByIdAndManagerId(site.getSocieteId(), owner.getId());
        if (!autorise) throw new UnauthorizedAccessException();

        if (userRepository.existsByEmail(cmd.email()))
            throw new RuntimeException("Email du responsable déjà utilisé : " + cmd.email());

        User responsable = new User(
                null,
                cmd.prenom(),
                cmd.nom(),
                cmd.telephone(),
                new Email(cmd.email()),
                passwordEncoder.encode(cmd.password()),
                "ROLE_RESPONSABLE_SITE",
                LocalDateTime.now(),
                owner.getId()
        );
        User saved = userRepository.save(responsable);

        site.assignResponsable(saved.getId());   // remplace l'ancien → un seul responsable
        return siteRepository.save(site);
    }
}