package com.inno.business.management.reservation.infrastructure.adapter.out;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface SpringReservationRepository
        extends JpaRepository<ReservationJpaEntity, UUID>,
                JpaSpecificationExecutor<ReservationJpaEntity> {

    // @EntityGraph charge eagerly : owner, beneficiaire, site, polyline
    // pour éviter LazyInitializationException dans toDomain()
    @EntityGraph(attributePaths = {
        "owner",
        "beneficiaire",
        "beneficiaire.site",
        "polyline"
    })
    List<ReservationJpaEntity> findAll(Specification<ReservationJpaEntity> spec, Sort sort);

    boolean existsByIdAndOwnerId(UUID id, UUID ownerId);
}
