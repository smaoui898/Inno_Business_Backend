package com.inno.business.auth.infrastructure.adapter.out.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpringCompanyRepository extends JpaRepository<CompanyJpaEntity, UUID> {
   //pour auth 
    Optional<CompanyJpaEntity> findByUserId(UUID userId);
    //pour societe 
    List<CompanyJpaEntity> findAllByUserId(UUID userId);
    @Query("SELECT c FROM CompanyJpaEntity c JOIN c.managerIds m WHERE m = :managerId")
    List<CompanyJpaEntity> findAllByManagerId(@Param("managerId") UUID managerId);
    @Query("SELECT COUNT(c) > 0 FROM CompanyJpaEntity c JOIN c.managerIds m WHERE c.id = :id AND m = :managerId")
    boolean existsByIdAndManagerId(@Param("id") UUID id, @Param("managerId") UUID managerId);
    boolean existsByIdAndUserId(UUID id, UUID userId);
    boolean existsByIdentifiantUnique(String identifiantUnique);
}
