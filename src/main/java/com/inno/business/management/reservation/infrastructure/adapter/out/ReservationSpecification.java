package com.inno.business.management.reservation.infrastructure.adapter.out;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.domain.Specification;

import com.inno.business.management.reservation.domain.port.in.GetReservationsUseCase;

import jakarta.persistence.criteria.Predicate;

public class ReservationSpecification {

    /**
     * Construit une Specification dynamique en n'ajoutant QUE les filtres non-null.
     * Évite l'erreur PostgreSQL "could not determine data type of parameter"
     * qui survient avec le pattern (? IS NULL OR ...) en JPQL.
     */
    public static Specification<ReservationJpaEntity> of(
            UUID ownerId,
            GetReservationsUseCase.ReservationFilter f) {

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Toujours filtrer par owner
            predicates.add(cb.equal(root.get("owner").get("id"), ownerId));

            // Filtre statut (optionnel)
            if (f.statut() != null && !f.statut().isBlank()) {
                predicates.add(cb.equal(root.get("statut").as(String.class), f.statut()));
            }

            // Filtre date début (optionnel)
            if (f.du() != null) {
                LocalDateTime du = f.du().atStartOfDay();
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), du));
            }

            // Filtre date fin (optionnel)
            if (f.au() != null) {
                LocalDateTime au = f.au().plusDays(1).atStartOfDay();
                predicates.add(cb.lessThan(root.get("createdAt"), au));
            }

            // Filtre site (optionnel)
            if (f.siteId() != null) {
                predicates.add(cb.equal(
                        root.get("beneficiaire").get("site").get("id"),
                        f.siteId()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
