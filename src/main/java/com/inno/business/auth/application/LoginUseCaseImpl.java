package com.inno.business.auth.application;

import java.util.List;

import com.inno.business.auth.domain.exception.InvalidCredentialsException;
import com.inno.business.auth.domain.model.User;
import com.inno.business.auth.domain.port.in.LoginUseCase;
import com.inno.business.auth.domain.port.out.PasswordVerifierPort;
import com.inno.business.auth.domain.port.out.TokenGeneratorPort;
import com.inno.business.auth.domain.port.out.UserRepositoryPort;
import com.inno.business.auth.infrastructure.adapter.out.persistence.CompanyJpaEntity;
import com.inno.business.auth.infrastructure.adapter.out.persistence.SpringCompanyRepository;

public class LoginUseCaseImpl implements LoginUseCase {

    private final UserRepositoryPort userRepository;
    private final TokenGeneratorPort tokenGenerator;
    private final PasswordVerifierPort passwordVerifier;
    private final SpringCompanyRepository companyRepository;

    public LoginUseCaseImpl(UserRepositoryPort userRepository, TokenGeneratorPort tokenGenerator, PasswordVerifierPort passwordVerifier, SpringCompanyRepository companyRepository) {
        this.userRepository = userRepository;
        this.tokenGenerator = tokenGenerator;
        this.passwordVerifier = passwordVerifier;
        this.companyRepository = companyRepository;
    }

    @Override
    public LoginResult execute(LoginCommand command) {
        // 1. Chercher l'utilisateur 
        User user = userRepository.findByEmail(command.email()).orElseThrow(InvalidCredentialsException::new);

        // 2. VÃ©rifier le mot de passe
        if (!passwordVerifier.matches(command.password(), user.getPassword())) {
            throw new InvalidCredentialsException();
        }
        //3.Ge©ne©ration du token
        String token = tokenGenerator.generate(user);
        // Fetch des sociétés accessibles selon le rôle 
        List<CompanyJpaEntity> companies = fetchCompanies(user);

        List<SocieteInfo> societes = companies.stream()
                .map(c -> new SocieteInfo(
                        c.getId().toString(),
                        c.getRaisonSociale(),
                        c.getSocieteCode()))
                .toList();

        return new LoginResult(token, user.getEmailValue(), user.getRole(),user.getPrenom(),user.getNom(),societes); //resultat
    }
    private List<CompanyJpaEntity> fetchCompanies(User user) {
        return switch (user.getRole()) {
            // ROLE_USER : toutes les sociétés dont il est owner
            case "ROLE_USER"  -> companyRepository.findAllByUserId(user.getId());
            // ROLE_MANAGER : sociétés qui lui sont assignées (managerId)
            case "ROLE_MANAGER" -> companyRepository.findAllByManagerId(user.getId());
            // ROLE_ADMIN, ROLE_RESPONSABLE_SITE : liste vide
            default           -> List.of();
        };

    }

}
