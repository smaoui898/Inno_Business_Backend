package com.inno.business.management.activite.infrastructure.adapter.out.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.inno.business.auth.infrastructure.adapter.out.persistence.SpringCompanyRepository;
import com.inno.business.auth.infrastructure.adapter.out.persistence.SpringUserRepository;
import com.inno.business.management.activite.domain.model.Activite;
import com.inno.business.management.activite.domain.port.out.ActiviteRepositoryPort;

@Component
public class ActiviteRepositoryAdapter implements ActiviteRepositoryPort {

    private final SpringActiviteRepository activiteRepo;
    private final SpringUserRepository userRepo;
    private final SpringCompanyRepository companyRepo;

    public ActiviteRepositoryAdapter(SpringActiviteRepository activiteRepo,
            SpringUserRepository userRepo,
            SpringCompanyRepository companyRepo) {
        this.activiteRepo = activiteRepo;
        this.userRepo = userRepo;
        this.companyRepo = companyRepo;
    }

    @Override
    public List<Activite> findAllBySocieteId(UUID societeId) {
        return activiteRepo.findAllBySocieteId(societeId)
                .stream().map(ActiviteJpaEntity::toDomain).toList();
    }

    @Override
    public Optional<Activite> findById(UUID id) {
        return activiteRepo.findById(id).map(ActiviteJpaEntity::toDomain);
    }

    @Override
    public Activite save(Activite a) {
        var owner = userRepo.findById(a.getOwnerId())
                .orElseThrow(() -> new RuntimeException("Owner non trouvé"));
        var societe = a.getSocieteId() != null
                ? companyRepo.findById(a.getSocieteId()).orElse(null)
                : null;

        ActiviteJpaEntity entity;

        if (a.getId() != null) {
            // Mise à jour : on charge l'entité existante
            entity = activiteRepo.findById(a.getId())
                    .orElse(new ActiviteJpaEntity());
            entity.setId(a.getId());
        } else {
            // Création : nouvelle entité sans ID forcé (laissé à @GeneratedValue)
            entity = new ActiviteJpaEntity();
        }

        entity.setOwner(owner);
        entity.setSociete(societe);
        entity.setNom(a.getNom());
        if (entity.getCreatedAt() == null) {
            entity.setCreatedAt(a.getCreatedAt());
        }

        return activiteRepo.save(entity).toDomain();
    }

    @Override
    public void delete(UUID id) {
        activiteRepo.deleteById(id);
    }

    @Override
    public boolean existsByIdAndOwnerId(UUID id, UUID ownerId) {
        return activiteRepo.existsByIdAndOwnerId(id, ownerId);
    }
}
