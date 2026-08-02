package com.inno.business.management.planification.application;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

import com.inno.business.auth.domain.model.User;
import com.inno.business.auth.domain.port.out.UserRepositoryPort;
import com.inno.business.management.planification.domain.port.in.GetShiftsForDateUseCase;
import com.inno.business.management.shift.domain.model.JourSemaine;
import com.inno.business.management.shift.domain.port.out.ShiftRepositoryPort;


public class GetShiftsForDateUseCaseImpl implements GetShiftsForDateUseCase {

    private final UserRepositoryPort  userRepository;
    private final ShiftRepositoryPort shiftRepository;

    public GetShiftsForDateUseCaseImpl(UserRepositoryPort userRepository,ShiftRepositoryPort shiftRepository) {
        this.userRepository  = userRepository;
        this.shiftRepository = shiftRepository;
    }

    @Override
    public List<ShiftForDate> execute(String ownerEmail, LocalDate date) {
        User owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        JourSemaine jour = toJourSemaine(date.getDayOfWeek());

        return shiftRepository.findAllByOwnerId(owner.getId())
                .stream()
                .flatMap(shift -> shift.getHoraires().stream()
                        .filter(h -> h.getJour() == jour && h.hasAtLeastOneTime())
                        .map(h -> new ShiftForDate(
                                shift.getId(),
                                shift.getNom(),
                                h.getJour().name(),
                                h.getArriveeEntreprise(),
                                h.getRetourDomicile()
                        ))
                )
                .toList();
    }

    private JourSemaine toJourSemaine(DayOfWeek dow) {
        return switch (dow) {
            case MONDAY    -> JourSemaine.LUNDI;
            case TUESDAY   -> JourSemaine.MARDI;
            case WEDNESDAY -> JourSemaine.MERCREDI;
            case THURSDAY  -> JourSemaine.JEUDI;
            case FRIDAY    -> JourSemaine.VENDREDI;
            case SATURDAY  -> JourSemaine.SAMEDI;
            case SUNDAY    -> JourSemaine.DIMANCHE;
        };
    }
}
