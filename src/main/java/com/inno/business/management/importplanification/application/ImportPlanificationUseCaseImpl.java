package com.inno.business.management.importplanification.application;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import com.inno.business.auth.domain.model.User;
import com.inno.business.auth.domain.port.out.UserRepositoryPort;
import com.inno.business.auth.infrastructure.adapter.out.persistence.SpringCompanyRepository;
import com.inno.business.management.beneficiaire.infrastructure.adapter.out.persistence.BeneficiaireJpaEntity;
import com.inno.business.management.beneficiaire.infrastructure.adapter.out.persistence.SpringBeneficiaireRepository;
import com.inno.business.management.importplanification.domain.model.ImportError;
import com.inno.business.management.importplanification.domain.model.ImportResult;
import com.inno.business.management.importplanification.domain.model.ImportRow;
import com.inno.business.management.importplanification.domain.model.PlanificationSummary;
import com.inno.business.management.importplanification.domain.port.in.ImportPlanificationUseCase;
import com.inno.business.management.planification.domain.model.Direction;
import static com.inno.business.management.planification.domain.model.Direction.RETOUR;
import com.inno.business.management.planification.domain.model.Planification;
import com.inno.business.management.planification.domain.model.StatutPlanification;
import com.inno.business.management.planification.domain.port.out.PlanificationRepositoryPort;

public class ImportPlanificationUseCaseImpl implements ImportPlanificationUseCase {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DISPLAY_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final UserRepositoryPort userRepository;
    private final PlanificationRepositoryPort planifRepository;
    private final SpringBeneficiaireRepository beneficiaireRepo;
    private final SpringCompanyRepository companyRepository;

    public ImportPlanificationUseCaseImpl(UserRepositoryPort userRepository,
            PlanificationRepositoryPort planifRepository,
            SpringBeneficiaireRepository beneficiaireRepo,
            SpringCompanyRepository companyRepository) {
        this.userRepository = userRepository;
        this.planifRepository = planifRepository;
        this.beneficiaireRepo = beneficiaireRepo;
        this.companyRepository = companyRepository;
    }

    //  Clé de groupement pour les planifications 
    private record GroupKey(LocalDate date, String heure, UUID siteId, String siteNom) {

    }

    //  Ligne brute du fichier 
    //ligne eli hachti biha
    private record RawRow(String email, String tel, String cin, String adresse,
            String dateDepart, String heureDepart,
            String dateArrivee, String heureArrivee) {

    }

    //  Point d'entrée
    @Override
    public ImportResult execute(String ownerEmail, byte[] fileData, String fileName) {
        User owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        //  Parsing du fichier
        List<RawRow> rawRows;
        try {
            rawRows = parseFile(fileData, fileName.toLowerCase());
        } catch (Exception e) {
            return new ImportResult(0, "—", 0, List.of(),
                    List.of(new ImportError(0,
                            List.of("Impossible de lire le fichier : " + e.getMessage()))),
                    List.of());
        }

        if (rawRows.isEmpty()) {
            return new ImportResult(0, "—", 0, List.of(),
                    List.of(new ImportError(0,
                            List.of("Fichier vide ou aucune donnée après l'en-tête"))),
                    List.of());
        }

        // 2. Traitement ligne par ligne
        List<ImportRow> donneesBrutes = new ArrayList<>();
        List<ImportError> errors = new ArrayList<>();
        Map<GroupKey, List<UUID>> allerGroups = new LinkedHashMap<>();
        Map<GroupKey, List<UUID>> retourGroups = new LinkedHashMap<>();

        int ligneNum = 2;
        for (RawRow raw : rawRows) {
            List<String> rowErrors = new ArrayList<>();

            //  Recherche du bénéficiaire 
            BeneficiaireJpaEntity benef = findBeneficiary(raw);
            String benefNom = null;
            String siteNom = null;
            UUID siteId = null;

            if (benef == null) {
                rowErrors.add("Bénéficiaire introuvable (email, tél ou CIN invalide)");
            } else {
                // Vérification appartenance au groupe
                if (!companyRepository.existsByIdAndUserId(benef.getSocieteId(), owner.getId())) {
                    rowErrors.add("Ce bénéficiaire n'appartient pas à votre groupe");
                    benef = null;
                } else {
                    benefNom = benef.getPrenom() + " " + benef.getNom();
                    siteId = benef.getSite().getId();
                    siteNom = benef.getSite().getNom();
                }
            }

            //  Validation ALLER (date + heure départ) 
            LocalDate dateDepart = null;
            boolean allerValid = false;
            boolean hasDateDepart = notBlank(raw.dateDepart());
            boolean hasHeureDepart = notBlank(raw.heureDepart());

            if (hasDateDepart && hasHeureDepart) {
                try {
                    dateDepart = LocalDate.parse(raw.dateDepart().trim(), DATE_FMT);
                    LocalTime.parse(raw.heureDepart().trim(), TIME_FMT); // validation
                    allerValid = true;
                } catch (DateTimeParseException e) {
                    rowErrors.add("Date/heure départ invalide (format attendu : dd/MM/yyyy HH:mm)");
                }
            } else if (hasDateDepart || hasHeureDepart) {
                rowErrors.add("Date départ et heure départ doivent être fournies ensemble");
            }

            //  Validation RETOUR (date + heure arrivée) 
            LocalDate dateArrivee = null;
            boolean retourValid = false;
            boolean hasDateArrivee = notBlank(raw.dateArrivee());
            boolean hasHeureArrivee = notBlank(raw.heureArrivee());

            if (hasDateArrivee && hasHeureArrivee) {
                try {
                    dateArrivee = LocalDate.parse(raw.dateArrivee().trim(), DATE_FMT);
                    LocalTime.parse(raw.heureArrivee().trim(), TIME_FMT);
                    retourValid = true;
                } catch (DateTimeParseException e) {
                    rowErrors.add("Date/heure arrivée invalide (format attendu : dd/MM/yyyy HH:mm)");
                }
            } else if (hasDateArrivee || hasHeureArrivee) {
                rowErrors.add("Date arrivée et heure arrivée doivent être fournies ensemble");
            }

            if (!allerValid && !retourValid && rowErrors.isEmpty()) {
                rowErrors.add("Au moins une direction (départ ou arrivée) est requise");
            }

            boolean valid = rowErrors.isEmpty() && benef != null;
            donneesBrutes.add(new ImportRow(
                    ligneNum, raw.email(), raw.tel(), raw.cin(), raw.adresse(),
                    raw.dateDepart(), raw.heureDepart(), raw.dateArrivee(), raw.heureArrivee(),
                    valid, benefNom, siteNom));

            if (!rowErrors.isEmpty()) {
                errors.add(new ImportError(ligneNum, rowErrors));
            }

            //  Groupement des lignes valides 
            if (valid && siteId != null) {
                if (allerValid) {
                    var key = new GroupKey(dateDepart, raw.heureDepart().trim(), siteId, siteNom);
                    allerGroups.computeIfAbsent(key, k -> new ArrayList<>())
                            .add(benef.getId());
                }
                if (retourValid) {
                    var key = new GroupKey(dateArrivee, raw.heureArrivee().trim(), siteId, siteNom);
                    retourGroups.computeIfAbsent(key, k -> new ArrayList<>())
                            .add(benef.getId());
                }
            }

            ligneNum++;
        }

        // 3. Création des planifications
        List<PlanificationSummary> commandeGeneree = new ArrayList<>();
        Set<String> directionsSet = new LinkedHashSet<>();
        Set<String> siteNomsSet = new LinkedHashSet<>();

        for (var entry : allerGroups.entrySet()) {
            GroupKey key = entry.getKey();
            List<UUID> benefIds = entry.getValue();
            try {
                Planification planif = new Planification(
                        UUID.randomUUID(), owner.getId(),
                        List.of(key.date()), null,
                        key.heure(), Direction.ALLER,
                        key.siteId(), benefIds,
                        StatutPlanification.ACTIVE, LocalDateTime.now());
                planifRepository.save(planif);
                commandeGeneree.add(new PlanificationSummary(
                        "ALLER", key.date().format(DISPLAY_FMT),
                        key.heure(), key.siteNom(), benefIds.size(), planif.id()));
                directionsSet.add("ALLER");
                if (key.siteNom() != null) {
                    siteNomsSet.add(key.siteNom());
                }
            } catch (Exception e) {
                errors.add(new ImportError(0,
                        List.of("Erreur création planification ALLER : " + e.getMessage())));
            }
        }

        for (var entry : retourGroups.entrySet()) {
            GroupKey key = entry.getKey();
            List<UUID> benefIds = entry.getValue();
            try {
                Planification planif;
                planif = new Planification(
                        UUID.randomUUID(), owner.getId(),
                        List.of(key.date()), null,
                        key.heure(), RETOUR,
                        key.siteId(), benefIds,
                        StatutPlanification.ACTIVE, LocalDateTime.now());
                planifRepository.save(planif);
                commandeGeneree.add(new PlanificationSummary(
                        "RETOUR", key.date().format(DISPLAY_FMT),
                        key.heure(), key.siteNom(), benefIds.size(), planif.id()));
                directionsSet.add("RETOUR");
                if (key.siteNom() != null) {
                    siteNomsSet.add(key.siteNom());
                }
            } catch (Exception e) {
                errors.add(new ImportError(0,
                        List.of("Erreur création planification RETOUR : " + e.getMessage())));
            }
        }

        int lignesImportees = (int) donneesBrutes.stream().filter(ImportRow::isValid).count();

        String direction;
        if (directionsSet.size() == 2) {
            direction = "ALLER_RETOUR";
        } else if (directionsSet.size() == 1) {
            direction = directionsSet.iterator().next();
        } else {
            direction = "—";
        }

        return new ImportResult(lignesImportees, direction, siteNomsSet.size(),
                donneesBrutes, errors, commandeGeneree);
    }

    //  Template CSV 
    @Override
    public byte[] generateTemplate() {
        String bom = "\uFEFF"; // BOM UTF-8 pour Excel
        String csv = bom + """
                EMAIL,TÉL,CIN,ADRESSE,DATE DÉPART,H. DÉPART,DATE ARRIVÉE,H. ARRIVÉE
                exemple@email.com,+21652000000,12345678,12 Rue de la Paix,28/07/2026,09:00,28/07/2026,17:00
                """;
        return csv.getBytes(StandardCharsets.UTF_8);
    }

    //  Parsing 
    private List<RawRow> parseFile(byte[] data, String lowerFileName)
            throws IOException {
        if (lowerFileName.endsWith(".csv")) {
            return parseCsv(data);
        }
        // .xlsx et .xls via WorkbookFactory
        try (Workbook wb = WorkbookFactory.create(new ByteArrayInputStream(data))) {
            return parseWorkbook(wb);
        }
    }

    private List<RawRow> parseCsv(byte[] data) {
        List<RawRow> rows = new ArrayList<>();
        String content = new String(data, StandardCharsets.UTF_8)
                .replace("\uFEFF", ""); // supprimer BOM
        String[] lines = content.split("\\r?\\n");

        // Ligne 0 = en-têtes
        for (int i = 1; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] cols = splitCsv(line);
            rows.add(new RawRow(
                    col(cols, 0), col(cols, 1), col(cols, 2), col(cols, 3),
                    col(cols, 4), col(cols, 5), col(cols, 6), col(cols, 7)));
        }
        return rows;
    }

    private List<RawRow> parseWorkbook(Workbook wb) {
        List<RawRow> rows = new ArrayList<>();
        Sheet sheet = wb.getSheetAt(0);
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) {
                continue;
            }
            rows.add(new RawRow(
                    xlsxCell(row, 0), xlsxCell(row, 1), xlsxCell(row, 2), xlsxCell(row, 3),
                    xlsxCell(row, 4), xlsxCell(row, 5), xlsxCell(row, 6), xlsxCell(row, 7)));
        }
        return rows;
    }

    //  Helpers 
    private BeneficiaireJpaEntity findBeneficiary(RawRow raw) {
        if (notBlank(raw.email())) {
            var b = beneficiaireRepo.findFirstByEmailFetch(raw.email().trim());
            if (b.isPresent()) {
                return b.get();
            }
        }
        if (notBlank(raw.tel())) {
            var b = beneficiaireRepo.findFirstByTelephoneFetch(raw.tel().trim());
            if (b.isPresent()) {
                return b.get();
            }
        }
        if (notBlank(raw.cin())) {
            var b = beneficiaireRepo.findFirstByCinFetch(raw.cin().trim());
            if (b.isPresent()) {
                return b.get();
            }
        }
        return null;
    }

    private static boolean notBlank(String s) {
        return s != null && !s.trim().isEmpty();
    }

    private static String col(String[] cols, int i) {
        return i < cols.length ? cols[i].trim() : "";
    }

    private static String xlsxCell(Row row, int idx) {
        Cell cell = row.getCell(idx, Row.MissingCellPolicy.RETURN_BLANK_AS_NULL);
        if (cell == null) {
            return "";
        }
        return switch (cell.getCellType()) {
            case STRING ->
                cell.getStringCellValue().trim();
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    yield cell.getLocalDateTimeCellValue().toLocalDate()
                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                }
                long v = (long) cell.getNumericCellValue();
                yield String.valueOf(v);
            }
            case BOOLEAN ->
                String.valueOf(cell.getBooleanCellValue());
            default ->
                "";
        };
    }

    private static String[] splitCsv(String line) {
        List<String> result = new ArrayList<>();
        boolean inQuotes = false;
        StringBuilder current = new StringBuilder();
        for (char c : line.toCharArray()) {
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                result.add(current.toString().trim());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        result.add(current.toString().trim());
        return result.toArray(new String[0]);
    }
}
