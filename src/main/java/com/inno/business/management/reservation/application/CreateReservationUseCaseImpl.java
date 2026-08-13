package com.inno.business.management.reservation.application;

import java.time.LocalDateTime;
import java.util.UUID;

import com.inno.business.auth.domain.model.User;
import com.inno.business.auth.domain.port.out.UserRepositoryPort;
import com.inno.business.auth.infrastructure.adapter.out.persistence.SpringCompanyRepository;
import com.inno.business.management.beneficiaire.infrastructure.adapter.out.persistence.BeneficiaireJpaEntity;
import com.inno.business.management.beneficiaire.infrastructure.adapter.out.persistence.SpringBeneficiaireRepository;
import com.inno.business.management.companie.domain.exception.UnauthorizedAccessException;
import com.inno.business.management.reservation.domain.model.Reservation;
import com.inno.business.management.reservation.domain.model.StatutReservation;
import com.inno.business.management.reservation.domain.port.in.CalculateRouteUseCase;
import com.inno.business.management.reservation.domain.port.in.CreateReservationUseCase;
import com.inno.business.management.reservation.domain.port.out.ReservationRepositoryPort;

public class CreateReservationUseCaseImpl implements CreateReservationUseCase {

    private final UserRepositoryPort userRepository;
    private final ReservationRepositoryPort reservationRepository;
    private final SpringBeneficiaireRepository beneficiaireRepo;
    private final SpringCompanyRepository companyRepository;
    private final CalculateRouteUseCase calculateRoute;

    public CreateReservationUseCaseImpl(
            UserRepositoryPort userRepository,
            ReservationRepositoryPort reservationRepository,
            SpringBeneficiaireRepository beneficiaireRepo,
            SpringCompanyRepository companyRepository,
            CalculateRouteUseCase calculateRoute) {
        this.userRepository = userRepository;
        this.reservationRepository = reservationRepository;
        this.beneficiaireRepo = beneficiaireRepo;
        this.companyRepository = companyRepository;
        this.calculateRoute = calculateRoute;
    }

    @Override
    public Reservation execute(CreateReservationCommand cmd) {
        User owner = userRepository.findByEmail(cmd.ownerEmail())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        BeneficiaireJpaEntity benef = beneficiaireRepo.findById(cmd.beneficiaireId())
                .orElseThrow(() -> new RuntimeException(
                "Bénéficiaire introuvable : " + cmd.beneficiaireId()));
        // Accès : owner OU manager assigné à la société
        boolean autorise = companyRepository.existsByIdAndUserId(benef.getSocieteId(), owner.getId())
                        || companyRepository.existsByIdAndManagerId(benef.getSocieteId(), owner.getId());
        if (!autorise) throw new UnauthorizedAccessException();

        // La réservation appartient au GROUPE (owner racine), même créée par un manager
        UUID ownerId = "ROLE_MANAGER".equals(owner.getRole())
                ? owner.getCreatedByUserId()
                : owner.getId();

        // Calcul de la route via OSRM
        CalculateRouteUseCase.RouteResult route = calculateRoute.execute(
                cmd.latDepart(), cmd.lngDepart(),
                cmd.latArrivee(), cmd.lngArrivee());

        Reservation reservation = new Reservation(
                UUID.randomUUID(),
                ownerId,
                cmd.beneficiaireId(),
                cmd.typeCourse(),
                cmd.modeHoraire(),
                cmd.dateHeurePlanifiee(),
                cmd.adresseDepart(), cmd.latDepart(), cmd.lngDepart(),
                cmd.adresseArrivee(), cmd.latArrivee(), cmd.lngArrivee(),
                route.distanceKm(), route.dureeMinutes(), route.coutTND(),
                route.polyline(),
                StatutReservation.EN_ATTENTE,
                LocalDateTime.now()
        );

        return reservationRepository.save(reservation);
    }
}
