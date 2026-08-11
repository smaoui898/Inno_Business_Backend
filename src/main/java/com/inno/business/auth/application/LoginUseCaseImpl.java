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

    public LoginUseCaseImpl(UserRepositoryPort userRepository, TokenGeneratorPort tokenGenerator,
                            PasswordVerifierPort passwordVerifier, SpringCompanyRepository companyRepository) {
        this.userRepository = userRepository;
        this.tokenGenerator = tokenGenerator;
        this.passwordVerifier = passwordVerifier;
        this.companyRepository = companyRepository;
    }

    @Override
    public LoginResult execute(LoginCommand command) {
        User user = userRepository.findByEmail(command.email()).orElseThrow(InvalidCredentialsException::new);

        if (!passwordVerifier.matches(command.password(), user.getPassword())) {
            throw new InvalidCredentialsException();
        }

        String token = tokenGenerator.generate(user);
        String refreshToken = tokenGenerator.generateRefresh(user);

        // Sociétés accessibles selon le rôle
        List<CompanyJpaEntity> companies = fetchCompanies(user);
        List<SocieteInfo> societes = companies.stream()
                .map(c -> new SocieteInfo(c.getId().toString(), c.getRaisonSociale(), c.getSocieteCode()))
                .toList();

        return new LoginResult(token, refreshToken, user.getEmailValue(), user.getRole(),
                user.getPrenom(), user.getNom(), societes);
    }

    private List<CompanyJpaEntity> fetchCompanies(User user) {
        return switch (user.getRole()) {
            case "ROLE_USER"    -> companyRepository.findAllByUserId(user.getId());
            case "ROLE_MANAGER" -> companyRepository.findAllByManagerId(user.getId());
            default             -> List.of();
        };
    }
}