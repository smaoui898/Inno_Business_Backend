package com.inno.business.management.reservation.infrastructure.adapter.in.web.dto;

import java.util.List;
import java.util.UUID;

public record ReservationResponseDto(
        UUID               id,
        String             statut,          // PENDING, EN_COURS…
        String             date,            // "dd/MM/yyyy"
        String             heure,           // "HH:mm"
        String             typeCourse,
        String             modeHoraire,
        // Bénéficiaire
        String             beneficiaireNom,
        String             beneficiaireEmail,
        String             beneficiaireTelephone,
        String             siteNom,
        // Trajet
        String             adresseDepart,
        double             latDepart,
        double             lngDepart,
        String             adresseArrivee,
        double             latArrivee,
        double             lngArrivee,
        double             distanceKm,
        int                dureeMinutes,
        double             coutTND,
        List<List<Double>> polyline,
        String             createdAt
) {}
