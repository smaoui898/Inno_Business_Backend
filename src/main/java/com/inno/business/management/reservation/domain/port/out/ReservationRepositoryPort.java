package com.inno.business.management.reservation.domain.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.inno.business.management.reservation.domain.model.Reservation;
import com.inno.business.management.reservation.domain.port.in.GetReservationsUseCase;

public interface ReservationRepositoryPort {
    Reservation save(Reservation reservation);
    Optional<Reservation> findById(UUID id);
    List<Reservation> findAll(UUID ownerId,GetReservationsUseCase.ReservationFilter filter);
    boolean existsByIdAndOwnerId(UUID id, UUID ownerId);
}
