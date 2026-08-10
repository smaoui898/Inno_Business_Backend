package com.inno.business.management.reservation.infrastructure.adapter.in.web.dto;

import java.util.List;

public record RouteResponseDto(
        double              distanceKm,
        int                 dureeMinutes,
        double              coutTND,
        List<List<Double>>  polyline     // [[lng, lat], ...]
) {}
