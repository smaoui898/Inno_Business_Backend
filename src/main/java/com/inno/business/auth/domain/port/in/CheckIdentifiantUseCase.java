package com.inno.business.auth.domain.port.in;

public interface CheckIdentifiantUseCase {
    boolean isTaken(String identifiant);
}