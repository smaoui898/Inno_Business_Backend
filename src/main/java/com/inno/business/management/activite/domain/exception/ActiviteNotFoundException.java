package com.inno.business.management.activite.domain.exception;

public class ActiviteNotFoundException extends RuntimeException {

    public ActiviteNotFoundException(String id) {
        super("Activité introuvable : " + id);
    }
}
