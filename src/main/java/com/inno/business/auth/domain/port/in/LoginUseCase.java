package com.inno.business.auth.domain.port.in;

import java.util.List;

public interface LoginUseCase {

    record LoginCommand(String email, String password) {}
    record SocieteInfo(String id, String raisonSociale, String societeCode) {}

    record LoginResult(String token, String refreshToken, String email, String role,
                       String prenom, String nom, List<SocieteInfo> societes) {}

    LoginResult execute(LoginCommand command);
}