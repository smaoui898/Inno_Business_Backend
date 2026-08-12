package com.inno.business.management.planification.domain.port.in;
// on a obtien les shift pour une date donnée

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface GetShiftsForDateUseCase {

    record ShiftForDate(
        UUID   shiftId,
        String nom,
        String jour,
        String arriveeEntreprise, // "HH:mm" ou null
        String retourDomicile     // "HH:mm" ou null
    ) {}

    List<ShiftForDate> execute(String ownerEmail, LocalDate date);
}
