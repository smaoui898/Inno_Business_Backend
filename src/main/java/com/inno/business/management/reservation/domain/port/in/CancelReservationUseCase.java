package com.inno.business.management.reservation.domain.port.in;

import java.util.UUID;

public interface CancelReservationUseCase {

    void execute(String ownerEmail, UUID reservationId);
}

