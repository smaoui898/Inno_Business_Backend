package com.inno.business.management.planification.infrastructure.adapter.out.persistence;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Persistable;

import com.inno.business.auth.infrastructure.adapter.out.persistence.CompanyJpaEntity;
import com.inno.business.auth.infrastructure.adapter.out.persistence.UserJpaEntity;
import com.inno.business.management.planification.domain.model.Direction;
import com.inno.business.management.planification.domain.model.Planification;
import com.inno.business.management.planification.domain.model.StatutPlanification;
import com.inno.business.management.shift.infrastructure.adapter.out.persistence.ShiftJpaEntity;
import com.inno.business.management.sites.infrastructure.adapter.out.persistence.SiteJpaEntity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "planifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PlanificationJpaEntity implements Persistable<UUID> {

    @Id
    private UUID id;

    @Transient
    private boolean isNew = true;

    @Override
    public UUID getId() {
        return id;
    }

    @Override
    public boolean isNew() {
        return isNew;
    }

    @PostLoad
    @PrePersist
    void markNotNew() {
        this.isNew = false;
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private UserJpaEntity owner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shift_id")
    private ShiftJpaEntity shift;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "site_id", nullable = false)
    private SiteJpaEntity site;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "societe_id", nullable = false)
    private CompanyJpaEntity societe;

    @Column(name = "heure_manuelle")
    private String heureManuelle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Direction direction;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutPlanification statut;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "planif_dates",
            joinColumns = @JoinColumn(name = "planif_id"))
    @Column(name = "date_planif")
    private List<LocalDate> dates = new ArrayList<>();

    @Column(name = "date_debut")
    private LocalDate dateDebut;

    @Column(name = "date_fin")
    private LocalDate dateFin;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "planif_beneficiaires",
            joinColumns = @JoinColumn(name = "planif_id"))
    @Column(name = "beneficiaire_id")
    private List<UUID> beneficiaireIds = new ArrayList<>();

    // Mapping JPA → Domain
    // Copies défensives des collections pour éviter le partage de référence
    // avec les PersistentBag de Hibernate qui peuvent être vidés lors d'un save()
    public Planification toDomain() {
        return new Planification(
                id,
                owner.getId(),
                new ArrayList<>(dates),               // copie indépendante
                shift != null ? shift.getId() : null,
                heureManuelle,
                direction,
                site.getId(),
                new ArrayList<>(beneficiaireIds),     // copie indépendante
                statut,
                createdAt
        );
    }
}
