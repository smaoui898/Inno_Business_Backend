package com.inno.business.management.reservation.domain.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class Reservation {

    private final UUID id;
    private final UUID ownerId;
    private final UUID beneficiaireId;
    private final String typeCourse;     // STANDARD, VIP…
    private final ModeHoraire modeHoraire;
    private final LocalDateTime dateHeurePlanifiee; // null si INSTANTANEE
    private final String adresseDepart;
    private final double latDepart;
    private final double lngDepart;
    private final String adresseArrivee;
    private final double latArrivee;
    private final double lngArrivee;
    private final double distanceKm;
    private final int dureeMinutes;
    private final double coutTND;
    private final List<List<Double>> polyline;   // [[lng,lat],…]
    private StatutReservation statut;
    private final LocalDateTime createdAt;

    public Reservation(UUID id, UUID ownerId, UUID beneficiaireId,
            String typeCourse, ModeHoraire modeHoraire,
            LocalDateTime dateHeurePlanifiee,
            String adresseDepart, double latDepart, double lngDepart,
            String adresseArrivee, double latArrivee, double lngArrivee,
            double distanceKm, int dureeMinutes, double coutTND,
            List<List<Double>> polyline,
            StatutReservation statut, LocalDateTime createdAt) {

        if (ownerId == null) {
            throw new IllegalArgumentException("ownerId obligatoire");
        }
        if (beneficiaireId == null) {
            throw new IllegalArgumentException("beneficiaireId obligatoire");
        }
        if (adresseDepart == null || adresseDepart.isBlank()) {
            throw new IllegalArgumentException("Adresse de départ obligatoire");
        }
        if (adresseArrivee == null || adresseArrivee.isBlank()) {
            throw new IllegalArgumentException("Adresse d'arrivée obligatoire");
        }

        this.id = id;
        this.ownerId = ownerId;
        this.beneficiaireId = beneficiaireId;
        this.typeCourse = typeCourse;
        this.modeHoraire = modeHoraire;
        this.dateHeurePlanifiee = dateHeurePlanifiee;
        this.adresseDepart = adresseDepart;
        this.latDepart = latDepart;
        this.lngDepart = lngDepart;
        this.adresseArrivee = adresseArrivee;
        this.latArrivee = latArrivee;
        this.lngArrivee = lngArrivee;
        this.distanceKm = distanceKm;
        this.dureeMinutes = dureeMinutes;
        this.coutTND = coutTND;
        this.polyline = polyline;
        this.statut = statut;
        this.createdAt = createdAt;
    }

    public void annuler() {
        if (statut == StatutReservation.ANNULEE) {
            throw new IllegalStateException("Déjà annulée");
        }
        this.statut = StatutReservation.ANNULEE;
    }

    public UUID getId() {
        return id;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public UUID getBeneficiaireId() {
        return beneficiaireId;
    }

    public String getTypeCourse() {
        return typeCourse;
    }

    public ModeHoraire getModeHoraire() {
        return modeHoraire;
    }

    public LocalDateTime getDateHeurePlanifiee() {
        return dateHeurePlanifiee;
    }

    public String getAdresseDepart() {
        return adresseDepart;
    }

    public double getLatDepart() {
        return latDepart;
    }

    public double getLngDepart() {
        return lngDepart;
    }

    public String getAdresseArrivee() {
        return adresseArrivee;
    }

    public double getLatArrivee() {
        return latArrivee;
    }

    public double getLngArrivee() {
        return lngArrivee;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public int getDureeMinutes() {
        return dureeMinutes;
    }

    public double getCoutTND() {
        return coutTND;
    }

    public List<List<Double>> getPolyline() {
        return polyline;
    }

    public StatutReservation getStatut() {
        return statut;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
