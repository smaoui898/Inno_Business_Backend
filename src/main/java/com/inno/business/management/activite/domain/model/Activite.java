package com.inno.business.management.activite.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Activite {

    private final UUID id; //id de l'activité
    private final UUID ownerId; //id owner
    private final UUID societeId; //id societe
    private String nom; //nom de l'activité
    private final LocalDateTime createdAt; //date de création

    public Activite(UUID id, UUID ownerId, UUID societeId,
            String nom, LocalDateTime createdAt) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de l'activité est obligatoire");
        }
        this.id = id;
        this.ownerId = ownerId;
        this.societeId = societeId;
        this.nom = nom;
        this.createdAt = createdAt;
    }

    public void rename(String newNom) {
        if (newNom == null || newNom.isBlank()) {
            throw new IllegalArgumentException("Le nom ne peut pas être vide");
        }
        this.nom = newNom;
    }

    public UUID getId() {
        return id;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public UUID getSocieteId() {
        return societeId;
    }

    public String getNom() {
        return nom;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
