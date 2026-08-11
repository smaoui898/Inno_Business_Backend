package com.inno.business.management.sites.domain.port.in;

import java.util.UUID;
import com.inno.business.management.sites.domain.model.Site;

public interface AssignSiteResponsableUseCase {

    record AssignResponsableCommand(
        String ownerEmail,
        UUID   siteId,
        String prenom,
        String nom,
        String telephone,
        String email,
        String password
    ) {}

    Site execute(AssignResponsableCommand command);
}