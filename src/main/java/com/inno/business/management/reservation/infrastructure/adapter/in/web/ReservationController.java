package com.inno.business.management.reservation.infrastructure.adapter.in.web;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.inno.business.management.beneficiaire.infrastructure.adapter.out.persistence.BeneficiaireJpaEntity;
import com.inno.business.management.beneficiaire.infrastructure.adapter.out.persistence.SpringBeneficiaireRepository;
import com.inno.business.management.reservation.domain.model.ModeHoraire;
import com.inno.business.management.reservation.domain.model.Reservation;
import com.inno.business.management.reservation.domain.port.in.CalculateRouteUseCase;
import com.inno.business.management.reservation.domain.port.in.CancelReservationUseCase;
import com.inno.business.management.reservation.domain.port.in.CreateReservationUseCase;
import com.inno.business.management.reservation.domain.port.in.GetReservationsUseCase;
import com.inno.business.management.reservation.infrastructure.adapter.in.web.dto.CreateReservationRequestDto;
import com.inno.business.management.reservation.infrastructure.adapter.in.web.dto.ReservationResponseDto;
import com.inno.business.management.reservation.infrastructure.adapter.in.web.dto.RouteResponseDto;
import com.inno.business.management.sites.infrastructure.adapter.out.persistence.SpringSiteRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/reservations")
@CrossOrigin(origins = "*")
@Tag(name = "Réservations", description = "Réserver un trajet et voir les résultats")
@SecurityRequirement(name = "bearerAuth")
public class ReservationController {

    private final CalculateRouteUseCase    calculateRoute;
    private final CreateReservationUseCase createUseCase;
    private final GetReservationsUseCase   getUseCase;
    private final CancelReservationUseCase cancelUseCase;
    private final SpringBeneficiaireRepository beneficiaireRepo;
    private final SpringSiteRepository         siteRepo;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    public ReservationController(
            CalculateRouteUseCase calculateRoute,
            CreateReservationUseCase createUseCase,
            GetReservationsUseCase getUseCase,
            CancelReservationUseCase cancelUseCase,
            SpringBeneficiaireRepository beneficiaireRepo,
            SpringSiteRepository siteRepo) {
        this.calculateRoute   = calculateRoute;
        this.createUseCase    = createUseCase;
        this.getUseCase       = getUseCase;
        this.cancelUseCase    = cancelUseCase;
        this.beneficiaireRepo = beneficiaireRepo;
        this.siteRepo         = siteRepo;
    }

    // GET calcul de route (prévisualisation) 
    @GetMapping("/route")
    @Operation(summary = "Calculer une route via OSM/OSRM",
               description = "Retourne distance, durée, coût estimé et polyline GeoJSON")
    public ResponseEntity<RouteResponseDto> calculateRoute(
            @RequestParam double latDepart,
            @RequestParam double lngDepart,
            @RequestParam double latArrivee,
            @RequestParam double lngArrivee) {

        CalculateRouteUseCase.RouteResult result =
                calculateRoute.execute(latDepart, lngDepart, latArrivee, lngArrivee);

        return ResponseEntity.ok(new RouteResponseDto(
                result.distanceKm(), result.dureeMinutes(),
                result.coutTND(), result.polyline()));
    }

    // POST créer une réservation 
    @PostMapping
    @Operation(summary = "Réserver un trajet",
               description = "Crée une réservation PENDING avec calcul automatique distance/durée/coût")
    public ResponseEntity<ReservationResponseDto> create(
            @AuthenticationPrincipal UserDetails user,
            @RequestBody CreateReservationRequestDto dto) {

        LocalDateTime planifiee = null;
        if (dto.dateHeurePlanifiee() != null && !dto.dateHeurePlanifiee().isBlank()) {
            planifiee = LocalDateTime.parse(dto.dateHeurePlanifiee());
        }

        Reservation reservation = createUseCase.execute(
                new CreateReservationUseCase.CreateReservationCommand(
                        user.getUsername(),
                        dto.beneficiaireId(),
                        dto.typeCourse() != null ? dto.typeCourse() : "STANDARD",
                        ModeHoraire.fromString(dto.modeHoraire()),
                        planifiee,
                        dto.adresseDepart(), dto.latDepart(), dto.lngDepart(),
                        dto.adresseArrivee(), dto.latArrivee(), dto.lngArrivee()
                ));

        return ResponseEntity.status(201).body(toDto(reservation));
    }

    //  GET liste (Résultats) 
    @GetMapping
    @Operation(summary = "Liste des réservations (Résultats)",
               description = "Filtres : participant, statut, du, au, siteId")
    public ResponseEntity<List<ReservationResponseDto>> getAll(
            @AuthenticationPrincipal UserDetails user,
            @RequestParam(required = false) String    participant,
            @RequestParam(required = false) String    statut,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate du,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate au,
            @RequestParam(required = false) UUID      siteId,
            @RequestParam(required = false) String chauffeur
) {

        var filter = new GetReservationsUseCase.ReservationFilter(
                participant, statut, du, au, siteId,chauffeur);

        List<ReservationResponseDto> result = getUseCase
                .execute(user.getUsername(), filter)
                .stream()
                .map(this::toDto)
                .toList();

        return ResponseEntity.ok(result);
    }

    //  DELETE annuler 
    @DeleteMapping("/{id}")
    @Operation(summary = "Annuler une réservation")
    public ResponseEntity<Void> cancel(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable UUID id) {

        cancelUseCase.execute(user.getUsername(), id);
        return ResponseEntity.noContent().build();
    }

    //  Mapper 
    //mapper pour transformers un objet reservation en un objet reservationResponseDto
    //un objet reservation est crée par le domaine et stocké dans la bdd sous forme de jpa entity
    //lorsque on veut l'afficher on doit le transformer en reservationResponseDto
    private ReservationResponseDto toDto(Reservation r) {
        // Enrichissement depuis BDD
        BeneficiaireJpaEntity benef = beneficiaireRepo.findById(r.getBeneficiaireId())
                .orElse(null);

        String benefNom    = benef != null ? benef.getPrenom() + " " + benef.getNom() : "—";
        String benefEmail  = benef != null ? benef.getEmail() : null;
        String benefTel    = benef != null ? benef.getTelephone() : null;
        String siteNom     = (benef != null)
                ? siteRepo.findById(benef.getSite().getId())
                          .map(s -> s.getNom()).orElse("—")
                : "—";

        return new ReservationResponseDto(
                r.getId(),
                r.getStatut().name(),
                r.getCreatedAt() != null ? r.getCreatedAt().format(DATE_FMT) : null,
                r.getCreatedAt() != null ? r.getCreatedAt().format(TIME_FMT) : null,
                r.getTypeCourse(),
                r.getModeHoraire() != null ? r.getModeHoraire().name() : null,
                benefNom, benefEmail, benefTel, siteNom,
                r.getAdresseDepart(), r.getLatDepart(), r.getLngDepart(),
                r.getAdresseArrivee(), r.getLatArrivee(), r.getLngArrivee(),
                r.getDistanceKm(), r.getDureeMinutes(), r.getCoutTND(),
                r.getPolyline(),
                r.getCreatedAt() != null ? r.getCreatedAt().format(DATE_FMT) : null
        );
    }
}
