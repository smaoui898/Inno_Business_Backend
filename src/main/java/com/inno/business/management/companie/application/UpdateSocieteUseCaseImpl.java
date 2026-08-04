package com.inno.business.management.companie.application;

import com.inno.business.auth.domain.model.User;
import com.inno.business.auth.domain.port.out.UserRepositoryPort;
import com.inno.business.management.companie.domain.exception.SocieteNotFoundException;
import com.inno.business.management.companie.domain.exception.UnauthorizedAccessException;
import com.inno.business.management.companie.domain.model.Societe;
import com.inno.business.management.companie.domain.ports.in.UpdateSocieteUseCase;
import com.inno.business.management.companie.domain.ports.out.SocieteRepositoryPort;

public class UpdateSocieteUseCaseImpl implements UpdateSocieteUseCase {

    private final UserRepositoryPort    userRepository;
    private final SocieteRepositoryPort societeRepository;

    public UpdateSocieteUseCaseImpl(UserRepositoryPort userRepository,
                                    SocieteRepositoryPort societeRepository) {
        this.userRepository    = userRepository;
        this.societeRepository = societeRepository;
    }


    @Override
    public Societe execute(UpdateSocieteCommand cmd) {
        User user = userRepository.findByEmail(cmd.ownerEmail())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        Societe existing = societeRepository.findById(cmd.societeId())
                .orElseThrow(() -> new SocieteNotFoundException(cmd.societeId().toString()));

        // Autorisé si owner de la société OU manager assigné
        boolean isOwner            = user.getId().equals(existing.getOwnerId());
        boolean isAssignedManager = existing.getManagerIds().contains(user.getId());
        if (!isOwner && !isAssignedManager) {
            throw new UnauthorizedAccessException();
        }

        Societe updated = new Societe(
                existing.getId(), existing.getOwnerId(), existing.getSocieteCode(),
                existing.getTypeSociete(),
                cmd.raisonSociale()     != null ? cmd.raisonSociale()     : existing.getRaisonSociale(),
                cmd.identifiantUnique() != null ? cmd.identifiantUnique() : existing.getIdentifiantUnique(),
                cmd.adresse()           != null ? cmd.adresse()           : existing.getAdresse(),
                cmd.ville()             != null ? cmd.ville()             : existing.getVille(),
                cmd.emailSociete()      != null ? cmd.emailSociete()      : existing.getEmailSociete(),
                cmd.telephoneSociete()  != null ? cmd.telephoneSociete()  : existing.getTelephoneSociete(),
                existing.getRneDocumentPath(), existing.getPatenteDocumentPath(),
                existing.getCinGerantDocumentPath(),
                existing.getManagerIds(), existing.isActive(), existing.getCreatedAt()
        );
        return societeRepository.save(updated);
    }
}