package com.inno.business.auth.domain.port.in;

import java.util.List;

public interface LoginUseCase {

    record LoginCommand(String email, String password) {}
    record SocieteInfo(String id, String raisonSociale, String societeCode) {}

    record LoginResult(String token, String email, String role,String prenom,String nom , List<SocieteInfo> societes) {


    }

    // methode qui execute la commande de login et retourne le resultat
    LoginResult execute(LoginCommand command);
}
