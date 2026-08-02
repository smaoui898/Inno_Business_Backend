package com.inno.business.management.planification.infrastructure.adapter.in.web;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.UUID;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.inno.business.management.planification.domain.model.Direction;
import com.inno.business.management.planification.domain.model.Planification;
import com.inno.business.management.planification.domain.port.in.CancelPlanificationUseCase;
import com.inno.business.management.planification.domain.port.in.CreatePlanificationUseCase;
import com.inno.business.management.planification.domain.port.in.GetPlanificationsUseCase;
import com.inno.business.management.planification.domain.port.in.GetShiftsForDateUseCase;
import com.inno.business.management.planification.infrastructure.adapter.in.web.dto.CreatePlanificationRequestDto;
import com.inno.business.management.planification.infrastructure.adapter.in.web.dto.PlanificationResponseDto;
import com.inno.business.management.planification.infrastructure.adapter.in.web.dto.ShiftForDateDto;
import com.inno.business.management.shift.infrastructure.adapter.out.persistence.SpringShiftRepository;
import com.inno.business.management.sites.infrastructure.adapter.out.persistence.SpringSiteRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/planifications")
@CrossOrigin(origins = "*")
@Tag(name = "Planifications", description = "Gestion des planifications de transport")
@SecurityRequirement(name = "bearerAuth")
public class PlanificationController {

    private final GetPlanificationsUseCase getUseCase;
    private final CreatePlanificationUseCase createUseCase;
    private final CancelPlanificationUseCase cancelUseCase;
    private final GetShiftsForDateUseCase shiftsForDateUseCase;
    private final SpringSiteRepository siteRepo;
    private final SpringShiftRepository shiftRepo;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public PlanificationController(GetPlanificationsUseCase getUseCase, CreatePlanificationUseCase createUseCase, CancelPlanificationUseCase cancelUseCase,
            GetShiftsForDateUseCase shiftsForDateUseCase, SpringSiteRepository siteRepo, SpringShiftRepository shiftRepo) {
        this.getUseCase = getUseCase;
        this.createUseCase = createUseCase;
        this.cancelUseCase = cancelUseCase;
        this.shiftsForDateUseCase = shiftsForDateUseCase;
        this.siteRepo = siteRepo;
        this.shiftRepo = shiftRepo;
    }

    // GET liste des planifications 
    @GetMapping
    @Operation(summary = "Liste des planifications",
            description = "Filtres optionnels : dateDebut, dateFin, shiftId, siteId, statut")
    public ResponseEntity<List<PlanificationResponseDto>> getAll(
            @AuthenticationPrincipal UserDetails user,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin,
            @RequestParam(required = false) UUID shiftId,
            @RequestParam(required = false) UUID siteId,
            @RequestParam(required = false) String statut) {

        var filter = new GetPlanificationsUseCase.PlanificationFilter(
                dateDebut, dateFin, shiftId, siteId, statut);

        List<PlanificationResponseDto> result = getUseCase
                .execute(user.getUsername(), filter)
                .stream()
                .map(this::toDto)
                .toList();

        return ResponseEntity.ok(result);
    }

    // POST créer une planification 
    @PostMapping
    @Operation(summary = "Créer une planification",
            description = "shiftId OU heureManuelle requis.")
    public ResponseEntity<PlanificationResponseDto> create(
            @AuthenticationPrincipal UserDetails user,
            @RequestBody CreatePlanificationRequestDto dto) {

        Planification planif = createUseCase.execute(
                new CreatePlanificationUseCase.CreatePlanificationCommand(
                        user.getUsername(),
                        dto.dates().stream()
                                .map(PlanificationController::parseDate)
                                .toList(),
                        dto.shiftId(), // dto.shiftId() ou dto.heureManuelle() njbou mel dto les données
                        dto.heureManuelle(),
                        Direction.fromString(dto.direction()),
                        dto.siteId(),
                        dto.beneficiaireIds() != null ? dto.beneficiaireIds() : List.of()
                ));

        return ResponseEntity.status(201).body(toDto(planif));
    }

    //   DELETE annuler une planification  
    @DeleteMapping("/{id}")
    @Operation(summary = "Annuler une planification",
            description = "Change le statut à ANNULEE sans supprimer la donnée")
    public ResponseEntity<Void> cancel(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable UUID id) {

        cancelUseCase.execute(user.getUsername(), id);
        return ResponseEntity.noContent().build();
    }

    // GET shifts disponibles pour une date  
    @GetMapping("/shifts-disponibles")
    @Operation(summary = "Shifts disponibles",
            description = "Retourne les shifts ayant un horaire pour le jour de la semaine de la date fournie")
    public ResponseEntity<List<ShiftForDateDto>> getShiftsForDate(
            @AuthenticationPrincipal UserDetails user,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        List<ShiftForDateDto> result = shiftsForDateUseCase
                .execute(user.getUsername(), date)
                .stream()
                .map(s -> new ShiftForDateDto(
                s.shiftId(), s.nom(), s.jour(),
                s.arriveeEntreprise(), s.retourDomicile()))
                .toList();

        return ResponseEntity.ok(result);
    }

    // Mapper    
    //transformer un objet du domaine (planification) en un objet  pret a envoyer en json (Dto)
    private PlanificationResponseDto toDto(Planification p) {
        String shiftNom = null;
        if (p.getShiftId() != null) {
            shiftNom = shiftRepo.findById(p.getShiftId())
                    .map(s -> s.getNom()).orElse("Shift supprimé");
        }

        String siteNom = siteRepo.findById(p.getSiteId())
                .map(s -> s.getNom()).orElse("Site supprimé");

        return new PlanificationResponseDto(
                p.id(),
                shiftNom,
                p.getHeureManuelle(),
                p.getDirection().name(),
                p.getDates().stream().map(d -> d.format(DATE_FMT)).toList(),
                siteNom,
                p.getBeneficiaireIds().size(),
                p.getStatut().name(),
                p.getCreatedAt() != null ? p.getCreatedAt().format(DATE_FMT) : null
        );
    }

    private static LocalDate parseDate(String dateStr) {
        if (dateStr == null) return null;
        try {
            return LocalDate.parse(dateStr); // Tente le format ISO yyyy-MM-dd
        } catch (DateTimeParseException e) {
            return LocalDate.parse(dateStr, DATE_FMT); // Fallback sur dd/MM/yyyy
        }
    }
}
