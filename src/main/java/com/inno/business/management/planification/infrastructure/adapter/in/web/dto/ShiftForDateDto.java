package com.inno.business.management.planification.infrastructure.adapter.in.web.dto;

import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Shift disponible pour une date donnée")
public record ShiftForDateDto(
        UUID shiftId,
        String nom, // nom du shift
        @Schema(example = "LUNDI")
        String jour,
        @Schema(example = "08:00")
        String arriveeEntreprise, 
        @Schema(example = "17:00")
        String retourDomicile 
        ) {

}
