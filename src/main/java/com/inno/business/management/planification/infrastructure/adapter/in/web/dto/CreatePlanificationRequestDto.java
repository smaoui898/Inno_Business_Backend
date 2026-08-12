package com.inno.business.management.planification.infrastructure.adapter.in.web.dto;

import java.util.List;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Données pour créer une planification")
public record CreatePlanificationRequestDto(
        List<String> dates,
        UUID shiftId,
        @Schema(example = "09:00")
        String heureManuelle,
        @Schema(example = "ALLER")
        String direction,
        UUID siteId,
        List<UUID> beneficiaireIds
        ) {

}
