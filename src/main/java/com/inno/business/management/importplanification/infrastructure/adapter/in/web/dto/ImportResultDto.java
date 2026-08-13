package com.inno.business.management.importplanification.infrastructure.adapter.in.web.dto;

import java.util.List;

public record ImportResultDto(
        int                        lignesImportees,
        String                     direction,
        int                        nombreSites,
        int                        erreurCount,
        List<ImportRowDto>         donneesBrutes,
        List<ImportErrorDto>       errors,
        List<PlanificationSummaryDto> commandeGeneree
) {}
