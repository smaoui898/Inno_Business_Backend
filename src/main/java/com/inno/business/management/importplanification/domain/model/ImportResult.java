package com.inno.business.management.importplanification.domain.model;

import java.util.List;

public class ImportResult {

    private final int lignesImportees;
    private final String direction;       // ALLER|RETOUR|ALLER_RETOUR|—
    private final int nombreSites;
    private final List<ImportRow> donneesBrutes;
    private final List<ImportError> errors;
    private final List<PlanificationSummary> commandeGeneree;

    public ImportResult(int lignesImportees, String direction, int nombreSites,
            List<ImportRow> donneesBrutes, List<ImportError> errors,
            List<PlanificationSummary> commandeGeneree) {
        this.lignesImportees = lignesImportees;
        this.direction = direction;
        this.nombreSites = nombreSites;
        this.donneesBrutes = donneesBrutes;
        this.errors = errors;
        this.commandeGeneree = commandeGeneree;
    }

    public int getLignesImportees() {
        return lignesImportees;
    }

    public String getDirection() {
        return direction;
    }

    public int getNombreSites() {
        return nombreSites;
    }

    public List<ImportRow> getDonneesBrutes() {
        return donneesBrutes;
    }

    public List<ImportError> getErrors() {
        return errors;
    }

    public List<PlanificationSummary> getCommandeGeneree() {
        return commandeGeneree;
    }

    public int getErreurCount() {
        return errors.size();
    }
}
