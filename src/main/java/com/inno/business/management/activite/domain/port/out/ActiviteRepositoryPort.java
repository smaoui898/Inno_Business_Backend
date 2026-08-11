package com.inno.business.management.activite.domain.port.out;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.inno.business.management.activite.domain.model.Activite;

public interface ActiviteRepositoryPort {

    List<Activite> findAllBySocieteId(UUID societeId);//get all activite  by societe id donc site

    Optional<Activite> findById(UUID id);//get one activite by id 

    Activite save(Activite activite);//save activite

    void delete(UUID id);//delete activite

    boolean existsByIdAndOwnerId(UUID id, UUID ownerId);//check if activite exists and is owned by owner
}
