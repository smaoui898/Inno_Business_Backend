package com.inno.business.management.importplanification.domain.model;

public class ImportRow {

    private final int ligneNumero;
    private final String email;
    private final String tel;
    private final String cin;
    private final String adresse;
    private final String dateDepart;
    private final String heureDepart;
    private final String dateArrivee;
    private final String heureArrivee;
    private final boolean valid;
    private final String beneficiaireNom; // null si non trouvé
    private final String siteNom;         // null si non trouvé

    public ImportRow(int ligneNumero, String email, String tel, String cin,
            String adresse, String dateDepart, String heureDepart,
            String dateArrivee, String heureArrivee,
            boolean valid, String beneficiaireNom, String siteNom) {
        this.ligneNumero = ligneNumero;
        this.email = email;
        this.tel = tel;
        this.cin = cin;
        this.adresse = adresse;
        this.dateDepart = dateDepart;
        this.heureDepart = heureDepart;
        this.dateArrivee = dateArrivee;
        this.heureArrivee = heureArrivee;
        this.valid = valid;
        this.beneficiaireNom = beneficiaireNom;
        this.siteNom = siteNom;
    }

    public int getLigneNumero() {
        return ligneNumero;
    }

    public String getEmail() {
        return email;
    }

    public String getTel() {
        return tel;
    }

    public String getCin() {
        return cin;
    }

    public String getAdresse() {
        return adresse;
    }

    public String getDateDepart() {
        return dateDepart;
    }

    public String getHeureDepart() {
        return heureDepart;
    }

    public String getDateArrivee() {
        return dateArrivee;
    }

    public String getHeureArrivee() {
        return heureArrivee;
    }

    public boolean isValid() {
        return valid;
    }

    public String getBeneficiaireNom() {
        return beneficiaireNom;
    }

    public String getSiteNom() {
        return siteNom;
    }
}
