package com.inno.business.management.reservation.domain.port.in;

import java.time.LocalDateTime;
import java.util.UUID;

import com.inno.business.management.reservation.domain.model.ModeHoraire;
import com.inno.business.management.reservation.domain.model.Reservation;

public interface CreateReservationUseCase {

    record CreateReservationCommand(
            String ownerEmail,
            UUID beneficiaireId,
            String typeCourse,
            ModeHoraire modeHoraire,
            LocalDateTime dateHeurePlanifiee,
            String adresseDepart,
            double latDepart,
            double lngDepart,
            String adresseArrivee,
            double latArrivee,
            double lngArrivee
            ) {

    }

    Reservation execute(CreateReservationCommand command);
}
