package com.inno.business.management.planification.domain.model;

public enum Direction {
    ALLER,
    RETOUR,
    ALLER_RETOUR;
    public static Direction fromString(String value) {
        if (value == null || value.isBlank()){
            throw new IllegalArgumentException("Direction obligatoire");
        }
        try {
            return Direction.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Direction invalide : " + value);
        }
    }
}

