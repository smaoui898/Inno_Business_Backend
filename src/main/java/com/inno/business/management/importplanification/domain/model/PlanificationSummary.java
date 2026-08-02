package com.inno.business.management.importplanification.domain.model;

import java.util.UUID;
//planification summary : c'est un résumé de planification pour chaque date et heure 
public class PlanificationSummary {

    private final String direction;
    private final String date;
    private final String heure;
    private final String siteNom;
    private final int nombreBeneficiaires;
    private final UUID planificationId;

    public PlanificationSummary(String direction, String date, String heure,
            String siteNom, int nombreBeneficiaires,
            UUID planificationId) {
        this.direction = direction;
        this.date = date;
        this.heure = heure;
        this.siteNom = siteNom;
        this.nombreBeneficiaires = nombreBeneficiaires;
        this.planificationId = planificationId;
    }

    public String getDirection() {
        return direction;
    }

    public String getDate() {
        return date;
    }

    public String getHeure() {
        return heure;
    }

    public String getSiteNom() {
        return siteNom;
    }

    public int getNombreBeneficiaires() {
        return nombreBeneficiaires;
    }

    public UUID getPlanificationId() {
        return planificationId;
    }
}
