package com.inno.business.management.beneficiaire.domain.model;

import java.util.UUID;

public class Adresse {

    private final UUID id;
    private final String rue;
    private final String ville;
    private final Double latitude;
    private final Double longitude;
    private final AdresseType type;
    private final boolean isDefault;

    public Adresse(UUID id, String rue, String ville, Double latitude, Double longitude, AdresseType type, boolean isDefault) {
        this.id = id;
        this.rue = rue;
        this.ville = ville;
        this.latitude = latitude;
        this.longitude = longitude;
        this.type = type != null ? type : AdresseType.HOME;
        this.isDefault = isDefault;
    }

    public UUID getId() {
        return id;
    }

    public String getRue() {
        return rue;
    }

    public String getVille() {
        return ville;
    }

    public AdresseType getType() {
        return type;
    }

    public boolean isDefault() {
        return isDefault;
    }

    public Double getLatitude()  { return latitude; }
    public Double getLongitude() { return longitude; }
}
