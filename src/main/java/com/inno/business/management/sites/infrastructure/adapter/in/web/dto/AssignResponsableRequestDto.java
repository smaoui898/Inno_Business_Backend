package com.inno.business.management.sites.infrastructure.adapter.in.web.dto;

public record AssignResponsableRequestDto(
        String prenom,
        String nom,
        String telephone,
        String email,
        String password
) {}