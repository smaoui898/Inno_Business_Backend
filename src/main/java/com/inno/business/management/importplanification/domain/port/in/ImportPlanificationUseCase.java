package com.inno.business.management.importplanification.domain.port.in;

import com.inno.business.management.importplanification.domain.model.ImportResult;

public interface ImportPlanificationUseCase {

    // Traite le fichier et crée les planifications valides
    ImportResult execute(String ownerEmail, byte[] fileData, String fileName);

    // Retourne le template CSV
    byte[] generateTemplate();
}
