package com.inno.business.management.reservation.infrastructure.adapter.in.web.dto;

import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

public record CreateReservationRequestDto(
        UUID   beneficiaireId,
        @Schema(example = "STANDARD") String typeCourse,
        @Schema(example = "INSTANTANEE") String modeHoraire,
        @Schema(example = "2026-07-31T14:30:00") String dateHeurePlanifiee,
        String adresseDepart,
        double latDepart,
        double lngDepart,
        String adresseArrivee,
        double latArrivee,
        double lngArrivee
) {}
