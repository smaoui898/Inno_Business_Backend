package com.inno.business.management.planification.domain.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class Planification {
    private final UUID                  id;
    private final UUID                  ownerId;
    private final List<LocalDate>       dates;
    private final UUID                  shiftId;        // null si saisie manuelle
    private final String                heureManuelle;  // "HH:mm" ou null
    private final Direction             direction;
    private final UUID                  siteId;
    private final List<UUID>            beneficiaireIds;
    private       StatutPlanification   statut;
    private final LocalDateTime         createdAt;
     public Planification(UUID id, UUID ownerId, List<LocalDate> dates,UUID shiftId, String heureManuelle, Direction direction, UUID siteId,List<UUID> beneficiaireIds,StatutPlanification statut, LocalDateTime createdAt) {
        if (ownerId == null)  throw new IllegalArgumentException("ownerId obligatoire");
        if (siteId == null)   throw new IllegalArgumentException("siteId obligatoire");
        if (direction == null) throw new IllegalArgumentException("direction obligatoire");
        if (dates == null || dates.isEmpty()) throw new IllegalArgumentException("Au moins une date est requise");
        if (shiftId == null && (heureManuelle == null || heureManuelle.isBlank())) throw new IllegalArgumentException("Un shift ou une heure manuelle est requis");
        // ALLER_RETOUR nécessite un shift prédéfini
        if (direction == Direction.ALLER_RETOUR && shiftId == null) throw new IllegalArgumentException("ALLER_RETOUR nécessite un shift prédéfini");

        this.id                = id;
        this.ownerId           = ownerId;
        this.dates             = dates;
        this.shiftId           = shiftId;
        this.heureManuelle     = heureManuelle;
        this.direction         = direction;
        this.siteId            = siteId;
        this.beneficiaireIds   = beneficiaireIds != null ? beneficiaireIds : List.of();
        this.statut            = statut;
        this.createdAt         = createdAt;
     }
     // Annule la planification
    public void annuler() {
        if (this.statut == StatutPlanification.ANNULEE)
            throw new IllegalStateException("Planification déjà annulée");
        this.statut = StatutPlanification.ANNULEE;
    }

    public LocalDate getDateDebut() {
        return dates.stream().min(LocalDate::compareTo).orElse(null);
    }

    public LocalDate getDateFin() {
        return dates.stream().max(LocalDate::compareTo).orElse(null);
    }


    public UUID                id()                { return id; }
    public UUID                getOwnerId()        { return ownerId; }
    public List<LocalDate>     getDates()          { return dates; }
    public UUID                getShiftId()        { return shiftId; }
    public String              getHeureManuelle()  { return heureManuelle; }
    public Direction           getDirection()      { return direction; }
    public UUID                getSiteId()         { return siteId; }
    public List<UUID>          getBeneficiaireIds(){ return beneficiaireIds; }
    public StatutPlanification getStatut()         { return statut; }
    public LocalDateTime       getCreatedAt()      { return createdAt; }
}
