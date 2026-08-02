package com.inno.business.management.importplanification.infrastructure.adapter.in.web;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import static org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.inno.business.management.importplanification.domain.model.ImportResult;
import com.inno.business.management.importplanification.domain.port.in.ImportPlanificationUseCase;
import com.inno.business.management.importplanification.infrastructure.adapter.in.web.dto.ImportErrorDto;
import com.inno.business.management.importplanification.infrastructure.adapter.in.web.dto.ImportResultDto;
import com.inno.business.management.importplanification.infrastructure.adapter.in.web.dto.ImportRowDto;
import com.inno.business.management.importplanification.infrastructure.adapter.in.web.dto.PlanificationSummaryDto;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/import-planification")
@CrossOrigin(origins = "*")
@Tag(name = "Import Planification",
     description = "Import CSV/Excel pour créer des planifications automatiquement")
@SecurityRequirement(name = "bearerAuth")
public class ImportPlanificationController {

    private final ImportPlanificationUseCase importUseCase;

    public ImportPlanificationController(ImportPlanificationUseCase importUseCase) {
        this.importUseCase = importUseCase;
    }

    //  POST importer un fichier 
    @PostMapping(consumes = MULTIPART_FORM_DATA_VALUE)
    @Operation(
        summary = "Lancer l'import",
        description = "Accepte .csv, .xlsx, .xls — valide chaque ligne et crée les planifications valides"
    )
    public ResponseEntity<ImportResultDto> importFile(
            @AuthenticationPrincipal UserDetails user,
            @RequestParam("file") MultipartFile file) throws IOException {

        ImportResult result = importUseCase.execute(
                user.getUsername(),
                file.getBytes(),
                file.getOriginalFilename() != null
                        ? file.getOriginalFilename() : "import.csv");

        return ResponseEntity.ok(toDto(result));
    }

    //  GET télécharger le modèle CSV 
    @GetMapping("/modele")
    @Operation(summary = "Télécharger le modèle CSV")
    public ResponseEntity<byte[]> downloadModele() {
        byte[] template = importUseCase.generateTemplate();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=planification_template.csv")
                .body(template);
    }

    //  Mapper 
    private ImportResultDto toDto(ImportResult r) {
        List<ImportRowDto> rows = r.getDonneesBrutes().stream()
                .map(row -> new ImportRowDto(
                        row.getLigneNumero(), row.getEmail(), row.getTel(),
                        row.getCin(), row.getAdresse(), row.getDateDepart(),
                        row.getHeureDepart(), row.getDateArrivee(),
                        row.getHeureArrivee(), row.isValid(),
                        row.getBeneficiaireNom(), row.getSiteNom()))
                .toList();

        List<ImportErrorDto> errors = r.getErrors().stream()
                .map(e -> new ImportErrorDto(e.getLigneNumero(), e.getMessages()))
                .toList();

        List<PlanificationSummaryDto> commande = r.getCommandeGeneree().stream()
                .map(s -> new PlanificationSummaryDto(
                        s.getDirection(), s.getDate(), s.getHeure(),
                        s.getSiteNom(), s.getNombreBeneficiaires(), s.getPlanificationId()))
                .toList();

        return new ImportResultDto(
                r.getLignesImportees(), r.getDirection(), r.getNombreSites(),
                r.getErreurCount(), rows, errors, commande);
    }
}