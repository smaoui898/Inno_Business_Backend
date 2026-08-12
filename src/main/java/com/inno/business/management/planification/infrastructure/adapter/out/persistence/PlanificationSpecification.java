package com.inno.business.management.planification.infrastructure.adapter.out.persistence;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.domain.Specification;

import com.inno.business.management.planification.domain.model.StatutPlanification;

import jakarta.persistence.criteria.Predicate;

/**
 * Construit dynamiquement les prédicats JPA selon les filtres fournis.
 * Évite le problème PostgreSQL "could not determine data type of parameter"
 * causé par les paramètres null dans les requêtes JPQL (:param IS NULL OR ...).
 */
public class PlanificationSpecification {

    private PlanificationSpecification() {}

    public static Specification<PlanificationJpaEntity> withFilters(
            UUID ownerId,
            LocalDate dateDebut,
            LocalDate dateFin,
            UUID shiftId,
            UUID siteId,
            String statut) {

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Toujours filtrer par owner
            predicates.add(cb.equal(root.get("owner").get("id"), ownerId));

            // Filtre plage de dates : planifications dont les dates chevauchent [dateDebut, dateFin]
            if (dateDebut != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("dateFin"), dateDebut));
            }
            if (dateFin != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("dateDebut"), dateFin));
            }

            // Filtre par shift
            if (shiftId != null) {
                predicates.add(cb.equal(root.get("shift").get("id"), shiftId));
            }

            // Filtre par site
            if (siteId != null) {
                predicates.add(cb.equal(root.get("site").get("id"), siteId));
            }

            // Filtre par statut (enum → String)
            if (statut != null && !statut.isBlank()) {
                try {
                    StatutPlanification s = StatutPlanification.valueOf(statut);
                    predicates.add(cb.equal(root.get("statut"), s));
                } catch (IllegalArgumentException ignored) {
                    // statut invalide → on ignore le filtre
                }
            }

            // Tri par dateDebut décroissant
            query.orderBy(cb.desc(root.get("dateDebut")));

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
