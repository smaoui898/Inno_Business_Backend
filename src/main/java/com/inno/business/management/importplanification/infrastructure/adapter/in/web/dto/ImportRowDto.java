package com.inno.business.management.importplanification.infrastructure.adapter.in.web.dto;

public record ImportRowDto(
        int ligneNumero,
        String email,
        String tel,
        String cin,
        String adresse,
        String dateDepart,
        String heureDepart,
        String dateArrivee,
        String heureArrivee,
        boolean valid,
        String beneficiaireNom,
        String siteNom
        ) {

}
