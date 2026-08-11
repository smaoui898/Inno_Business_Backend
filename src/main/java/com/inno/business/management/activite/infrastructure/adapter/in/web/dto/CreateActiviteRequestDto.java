package com.inno.business.management.activite.infrastructure.adapter.in.web.dto;

import java.util.UUID;

public record CreateActiviteRequestDto(
        UUID   societeId,
        String nom
) {}
