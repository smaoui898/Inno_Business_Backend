package com.inno.business.management.reservation.application;


import java.util.UUID;

import com.inno.business.auth.domain.model.User;
import com.inno.business.auth.domain.port.out.UserRepositoryPort;
import com.inno.business.management.companie.domain.exception.UnauthorizedAccessException;
import com.inno.business.management.reservation.domain.exception.ReservationNotFoundException;
import com.inno.business.management.reservation.domain.port.in.CancelReservationUseCase;
import com.inno.business.management.reservation.domain.port.out.ReservationRepositoryPort;

public class CancelReservationUseCaseImpl implements CancelReservationUseCase {

    private final UserRepositoryPort        userRepository;
    private final ReservationRepositoryPort reservationRepository;

    public CancelReservationUseCaseImpl(UserRepositoryPort userRepository,
                                        ReservationRepositoryPort reservationRepository) {
        this.userRepository      = userRepository;
        this.reservationRepository = reservationRepository;
    }

    @Override
    public void execute(String ownerEmail, UUID reservationId) {
        User owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        UUID ownerId = "ROLE_MANAGER".equals(owner.getRole())
                ? owner.getCreatedByUserId()
                : owner.getId();

        if (!reservationRepository.existsByIdAndOwnerId(reservationId, ownerId))
            throw new UnauthorizedAccessException();
        var reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ReservationNotFoundException(reservationId.toString()));

        reservation.annuler();
        reservationRepository.save(reservation);
    }
}
