package com.inno.business.management.planification.infrastructure.adapter.out.persistence;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.inno.business.auth.infrastructure.adapter.out.persistence.SpringUserRepository;
import com.inno.business.management.planification.domain.model.Planification;
import com.inno.business.management.planification.domain.port.in.GetPlanificationsUseCase;
import com.inno.business.management.planification.domain.port.out.PlanificationRepositoryPort;
import com.inno.business.management.shift.infrastructure.adapter.out.persistence.SpringShiftRepository;
import com.inno.business.management.sites.infrastructure.adapter.out.persistence.SpringSiteRepository;

@Component
public class PlanificationRepositoryAdapter implements PlanificationRepositoryPort {

    private final SpringPlanificationRepository planifRepo;
    private final SpringUserRepository          userRepo;
    private final SpringShiftRepository         shiftRepo;
    private final SpringSiteRepository          siteRepo;
    

    public PlanificationRepositoryAdapter(SpringPlanificationRepository planifRepo,SpringUserRepository userRepo,
        SpringShiftRepository shiftRepo,SpringSiteRepository siteRepo) {
        this.planifRepo = planifRepo;
        this.userRepo   = userRepo;
        this.shiftRepo  = shiftRepo;
        this.siteRepo   = siteRepo;
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public List<Planification> findAll(UUID ownerId,
                                       GetPlanificationsUseCase.PlanificationFilter f) {
        return planifRepo.findAll(
                        PlanificationSpecification.withFilters(
                                ownerId,
                                f.dateDebut(),
                                f.dateFin(),
                                f.shiftId(),
                                f.siteId(),
                                f.statut()))
                .stream()
                .map(PlanificationJpaEntity::toDomain)
                .toList();
    }

    @Override
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public Optional<Planification> findById(UUID id) {
        return planifRepo.findById(id).map(PlanificationJpaEntity::toDomain);
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public Planification save(Planification p) {
        var owner = userRepo.findById(p.getOwnerId())
                .orElseThrow(() -> new RuntimeException("Owner non trouvé"));
        var site  = siteRepo.findById(p.getSiteId())
                .orElseThrow(() -> new RuntimeException("Site non trouvé"));
        var shift = p.getShiftId() != null
                ? shiftRepo.findById(p.getShiftId()).orElse(null)
                : null;

        // Création vs mise à jour
        PlanificationJpaEntity entity;
        if (p.id() != null && planifRepo.existsById(p.id())) {
            // Mise à jour : charger l'entité existante
            entity = planifRepo.findById(p.id()).get();
        } else {
            // Création : nouvelle entité (isNew=true par défaut)
            entity = new PlanificationJpaEntity();
            entity.setId(p.id());
            entity.setCreatedAt(p.getCreatedAt());
        }

        entity.setOwner(owner);
        entity.setSite(site);
        entity.setSociete(site.getSociete());
        entity.setShift(shift);
        entity.setHeureManuelle(p.getHeureManuelle());
        entity.setDirection(p.getDirection());
        entity.setStatut(p.getStatut());

        // Snapshots pris AVANT le clear() pour éviter tout problème de partage de référence
        List<LocalDate> datesSnapshot           = new java.util.ArrayList<>(p.getDates());
        List<UUID>     beneficiaireIdsSnapshot   = new java.util.ArrayList<>(p.getBeneficiaireIds());

        entity.getDates().clear();
        entity.getDates().addAll(datesSnapshot);
        entity.setDateDebut(p.getDateDebut());
        entity.setDateFin(p.getDateFin());

        entity.getBeneficiaireIds().clear();
        entity.getBeneficiaireIds().addAll(beneficiaireIdsSnapshot);

        return planifRepo.save(entity).toDomain();
    }

    @Override
    public void delete(UUID id) { planifRepo.deleteById(id); }

    @Override
    public boolean existsByIdAndOwnerId(UUID id, UUID ownerId) {
        return planifRepo.existsByIdAndOwnerId(id, ownerId);
    }
}
