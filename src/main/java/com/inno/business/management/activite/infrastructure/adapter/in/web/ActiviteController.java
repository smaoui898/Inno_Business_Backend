package com.inno.business.management.activite.infrastructure.adapter.in.web;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.inno.business.management.activite.domain.model.Activite;
import com.inno.business.management.activite.domain.port.in.CreateActiviteUseCase;
import com.inno.business.management.activite.domain.port.in.DeleteActiviteUseCase;
import com.inno.business.management.activite.domain.port.in.GetActivitesUseCase;
import com.inno.business.management.activite.domain.port.in.UpdateActiviteUseCase;
import com.inno.business.management.activite.infrastructure.adapter.in.web.dto.ActiviteResponseDto;
import com.inno.business.management.activite.infrastructure.adapter.in.web.dto.CreateActiviteRequestDto;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/activites")
@CrossOrigin(origins = "*")
@Tag(name = "Activités", description = "Gestion des activités par société")
@SecurityRequirement(name = "bearerAuth")
public class ActiviteController {

    private final GetActivitesUseCase getUseCase;
    private final CreateActiviteUseCase createUseCase;
    private final UpdateActiviteUseCase updateUseCase;
    private final DeleteActiviteUseCase deleteUseCase;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public ActiviteController(GetActivitesUseCase getUseCase,
            CreateActiviteUseCase createUseCase,
            UpdateActiviteUseCase updateUseCase,
            DeleteActiviteUseCase deleteUseCase) {
        this.getUseCase = getUseCase;
        this.createUseCase = createUseCase;
        this.updateUseCase = updateUseCase;
        this.deleteUseCase = deleteUseCase;
    }

    // GET liste 
    @GetMapping
    @Operation(summary = "Liste des activités d'une société")
    public ResponseEntity<List<ActiviteResponseDto>> getAll(
            @AuthenticationPrincipal UserDetails user,
            @RequestParam(required = false) UUID societeId) {

        List<ActiviteResponseDto> result = getUseCase
                .execute(user.getUsername(), societeId)
                .stream()
                .map(this::toDto)
                .toList();

        return ResponseEntity.ok(result);
    }

    // POST créer 
    @PostMapping
    @Operation(summary = "Créer une activité")
    public ResponseEntity<ActiviteResponseDto> create(
            @AuthenticationPrincipal UserDetails user,
            @RequestBody CreateActiviteRequestDto dto) {

        Activite activite = createUseCase.execute(
                new CreateActiviteUseCase.CreateActiviteCommand(
                        user.getUsername(), dto.societeId(), dto.nom()));

        return ResponseEntity.status(201).body(toDto(activite));
    }

    // PUT modifier 
    @PutMapping("/{id}")
    @Operation(summary = "Renommer une activité")
    public ResponseEntity<ActiviteResponseDto> update(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable UUID id,
            @RequestBody CreateActiviteRequestDto dto) {

        Activite activite = updateUseCase.execute(
                new UpdateActiviteUseCase.UpdateActiviteCommand(
                        user.getUsername(), id, dto.nom()));

        return ResponseEntity.ok(toDto(activite));
    }

    // DELETE supprimer 
    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une activité")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal UserDetails user,
            @PathVariable UUID id) {

        deleteUseCase.execute(user.getUsername(), id);
        return ResponseEntity.noContent().build();
    }

    private ActiviteResponseDto toDto(Activite a) {
        return new ActiviteResponseDto(
                a.getId(), a.getNom(), a.getSocieteId(),
                a.getCreatedAt() != null ? a.getCreatedAt().format(FMT) : null);
    }
}
