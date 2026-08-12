package com.inno.business.management.planification.domain.exception;

public class PlanificationNotFoundException extends RuntimeException {
    public PlanificationNotFoundException(String id) {
        super("Planification introuvable : " + id);
    }
}
