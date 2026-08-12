package com.inno.business.management.importplanification.infrastructure.adapter.in.web.dto;

import java.util.UUID;

public record PlanificationSummaryDto(
        String direction,
        String date,
        String heure,
        String siteNom,
        int nombreBeneficiaires,
        UUID planificationId
        ) {

}
