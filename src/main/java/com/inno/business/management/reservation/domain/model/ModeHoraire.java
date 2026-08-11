package com.inno.business.management.reservation.domain.model;

public enum ModeHoraire {
    INSTANTANE,
    PLANIFIEE;

    public static ModeHoraire fromString(String value) {
        if (value == null || value.isBlank()) {
            return INSTANTANE;
        }
        try {
            return ModeHoraire.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return INSTANTANE;
        }
    }
}
