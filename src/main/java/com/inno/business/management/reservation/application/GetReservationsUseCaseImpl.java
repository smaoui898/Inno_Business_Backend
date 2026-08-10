package com.inno.business.management.reservation.application;
import java.util.List;

import com.inno.business.auth.domain.model.User;
import com.inno.business.auth.domain.port.out.UserRepositoryPort;
import com.inno.business.management.reservation.domain.model.Reservation;
import com.inno.business.management.reservation.domain.port.in.GetReservationsUseCase;
import com.inno.business.management.reservation.domain.port.in.GetReservationsUseCase.ReservationFilter;
import com.inno.business.management.reservation.domain.port.out.ReservationRepositoryPort;

public class GetReservationsUseCaseImpl implements GetReservationsUseCase {

    private final UserRepositoryPort        userRepository;
    private final ReservationRepositoryPort reservationRepository;

    public GetReservationsUseCaseImpl(UserRepositoryPort userRepository,
                                      ReservationRepositoryPort reservationRepository) {
        this.userRepository      = userRepository;
        this.reservationRepository = reservationRepository;
    }

    @Override
    public List<Reservation> execute(String ownerEmail, ReservationFilter filter) {
        User owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        return reservationRepository.findAll(owner.getId(), filter);
    }
}
