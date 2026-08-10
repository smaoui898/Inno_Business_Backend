package com.inno.business.management.reservation.infrastructure.adapter.out;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.inno.business.auth.infrastructure.adapter.out.persistence.UserJpaEntity;
import com.inno.business.management.beneficiaire.infrastructure.adapter.out.persistence.BeneficiaireJpaEntity;
import com.inno.business.management.reservation.domain.model.ModeHoraire;
import com.inno.business.management.reservation.domain.model.Reservation;
import com.inno.business.management.reservation.domain.model.StatutReservation;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "reservations")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ReservationJpaEntity {

    @Id
    private UUID id;
    // ManyToOne =  plusieurs réservation pour un owner
    @ManyToOne(fetch = FetchType.LAZY) //lazy fetch = ne pas charger le owner à chaque fois
    //joincolumn = column de jointure
    @JoinColumn(name = "owner_id", nullable = false)
    private UserJpaEntity owner;
    // ManyToOne =  plusieurs réservation pour un beneficiaire
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "beneficiaire_id", nullable = false)
    private BeneficiaireJpaEntity beneficiaire;

    @Column(name = "type_course", nullable = false)
    private String typeCourse;

    @Enumerated(EnumType.STRING)
    @Column(name = "mode_horaire", nullable = false)
    private ModeHoraire modeHoraire;

    @Column(name = "date_heure_planifiee") // si le mode est planifié
    private LocalDateTime dateHeurePlanifiee;

    @Column(name = "adresse_depart", nullable = false)
    private String adresseDepart;

    @Column(name = "lat_depart")
    private double latDepart;

    @Column(name = "lng_depart")
    private double lngDepart;

    @Column(name = "adresse_arrivee", nullable = false)
    private String adresseArrivee;

    @Column(name = "lat_arrivee")
    private double latArrivee;

    @Column(name = "lng_arrivee")
    private double lngArrivee;

    @Column(name = "distance_km")
    private double distanceKm;

    @Column(name = "duree_minutes")
    private int dureeMinutes;

    @Column(name = "cout_tnd")
    private double coutTND;

    // Polyline stockée comme liste de paires [lng, lat] dans une table annexe
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "reservation_polyline",
            joinColumns = @JoinColumn(name = "reservation_id"))
    @OrderColumn(name = "point_index")
    @AttributeOverrides({
        @AttributeOverride(name = "lng", column = @Column(name = "lng")),
        @AttributeOverride(name = "lat", column = @Column(name = "lat"))
    })
    private List<PolylinePoint> polyline = new ArrayList<>();
    // Enum = liste fermée de valeurs = statut de la réservation 
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutReservation statut;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    //  Embeddable pour stocker un point de la polyline 
    @Embeddable
    @Getter @Setter @NoArgsConstructor @AllArgsConstructor
    public static class PolylinePoint {
        private double lng;
        private double lat;
    }

    //  Mapping JPA → Domain 
    public Reservation toDomain() {
        List<List<Double>> poly = polyline.stream()
                .map(p -> List.of(p.getLng(), p.getLat()))
                .toList();

        return new Reservation(
                id,
                owner.getId(),
                beneficiaire.getId(),
                typeCourse,
                modeHoraire,
                dateHeurePlanifiee,
                adresseDepart, latDepart, lngDepart,
                adresseArrivee, latArrivee, lngArrivee,
                distanceKm, dureeMinutes, coutTND,
                poly, statut, createdAt
        );
    }
}
