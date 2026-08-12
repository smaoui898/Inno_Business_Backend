package com.inno.business.management.planification.infrastructure.adapter.in.web.dto;

import java.util.List;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Détails d'une planification")
public record PlanificationResponseDto(
        UUID id,
        String shiftNom, // null si saisie manuelle
        String heureManuelle,
        String direction, // ALLER | RETOUR | ALLER_RETOUR
        List<String> dates, // "dd/MM/yyyy"
        String siteNom,
        int nombreBeneficiaires,
        String statut, // ACTIVE | ANNULEE | TERMINEE
        String createdAt
        ) {

}
