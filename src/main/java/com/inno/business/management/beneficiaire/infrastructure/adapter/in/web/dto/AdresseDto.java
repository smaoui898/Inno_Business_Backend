package com.inno.business.management.beneficiaire.infrastructure.adapter.in.web.dto;

import java.util.UUID;

public record AdresseDto(
        UUID id,
        String rue,
        String ville,
        Double latitude,
        Double longitude,
        String type,
        boolean isDefault
) {}
