package com.inno.business.management.activite.domain.port.in;

import com.inno.business.management.activite.domain.model.Activite;

import java.util.List;
import java.util.UUID;

public interface GetActivitesUseCase {

    List<Activite> execute(String ownerEmail, UUID societeId);
}
