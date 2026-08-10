package com.inno.business.management.reservation.domain.port.in;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.inno.business.management.reservation.domain.model.Reservation;

public interface GetReservationsUseCase {

    record ReservationFilter(
            String participant, // recherche par nom/email/téléphone bénéficiaire
            String statut,
            LocalDate du,
            LocalDate au,
            UUID siteId,
            String chauffeur) {

    }

    List<Reservation> execute(String ownerEmail, ReservationFilter filter);
}
