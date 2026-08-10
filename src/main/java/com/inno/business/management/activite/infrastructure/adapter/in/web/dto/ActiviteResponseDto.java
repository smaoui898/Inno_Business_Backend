package com.inno.business.management.activite.infrastructure.adapter.in.web.dto;

import java.util.UUID;

public record ActiviteResponseDto(
        UUID id,
        String nom,
        UUID societeId,
        String createdAt
        ) {

}
