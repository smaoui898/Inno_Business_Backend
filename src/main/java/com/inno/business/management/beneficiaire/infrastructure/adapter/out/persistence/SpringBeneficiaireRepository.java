package com.inno.business.management.beneficiaire.infrastructure.adapter.out.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface SpringBeneficiaireRepository extends JpaRepository<BeneficiaireJpaEntity, UUID> {

    //recupérer tout les beneficiaires d'un site spécifique
    List<BeneficiaireJpaEntity> findAllBySiteId(UUID siteId);

    //compter tout les beneficiaires d'un site
    @Query("SELECT COUNT(b) FROM BeneficiaireJpaEntity b WHERE b.site.id = :siteId")
    long countBySiteId(@Param("siteId") UUID siteId);

    // recherche dynamique de beneficiaires (pagination)
    //b.societeId   = :societeId : on ne récuprere que les beneficiaires de la société connecté (filtre obligatoire)
    //+filtre de recherche textuelle globale(optional)
    //+filtre matricule(optional)
    //+filtre type course(optional)
    //+filtre site(optional)
    @Query("""
    SELECT b FROM BeneficiaireJpaEntity b
    WHERE b.societeId = :societeId
      AND (:search IS NULL OR LOWER(b.prenom) LIKE %:search%
           OR LOWER(b.nom) LIKE %:search%
           OR LOWER(b.email) LIKE %:search%
           OR b.telephone LIKE %:search%)
      AND (:matricule  IS NULL OR b.matricule LIKE %:matricule%)
      AND (:typeCourse IS NULL OR CAST(b.typeCourse AS string) = :typeCourse)
      AND (:siteId     IS NULL OR b.site.id = :siteId)
      AND (:statut     IS NULL OR CAST(b.statut AS string) = :statut)
      AND (:activiteId IS NULL OR b.activiteId = :activiteId)
      AND (:shiftId    IS NULL OR b.shiftId = :shiftId)
    """)
    Page<BeneficiaireJpaEntity> findWithFilters(
            @Param("societeId") UUID societeId,
            @Param("search") String search,
            @Param("matricule") String matricule,
            @Param("typeCourse") String typeCourse,
            @Param("siteId") UUID siteId,
            @Param("statut") String statut,
            @Param("activiteId") UUID activiteId,
            @Param("shiftId") UUID shiftId,
            Pageable pageable);

    @Query("SELECT CASE WHEN COUNT(b) > 0 THEN true ELSE false END "
            + "FROM BeneficiaireJpaEntity b WHERE b.id = :id AND b.societeId = :societeId")
    boolean existsByIdAndSocieteId(@Param("id") UUID id, @Param("societeId") UUID societeId);

    //compter les beneficiaires selon les shifts 
    @Query("SELECT COUNT(b) FROM BeneficiaireJpaEntity b WHERE b.shiftId = :shiftId")
    long countByShiftId(@Param("shiftId") UUID shiftId);

    //desaffecte sans supprimer les beneficiaires
    @Modifying
    //car la requete modifie la base de données donc on fait une transaction
    @Transactional
    @Query("UPDATE BeneficiaireJpaEntity b SET b.shiftId = null WHERE b.shiftId = :shiftId")
    void unassignAllFromShift(@Param("shiftId") UUID shiftId);
    // Ajouter ces 3 queries (JOIN FETCH pour éviter LazyInitializationException) :

    @Query("SELECT b FROM BeneficiaireJpaEntity b JOIN FETCH b.site WHERE b.email = :email")
    Optional<BeneficiaireJpaEntity> findFirstByEmailFetch(@Param("email") String email);

    @Query("SELECT b FROM BeneficiaireJpaEntity b JOIN FETCH b.site WHERE b.telephone = :telephone")
    Optional<BeneficiaireJpaEntity> findFirstByTelephoneFetch(@Param("telephone") String telephone);

    @Query("SELECT b FROM BeneficiaireJpaEntity b JOIN FETCH b.site WHERE b.cin = :cin")
    Optional<BeneficiaireJpaEntity> findFirstByCinFetch(@Param("cin") String cin);
}
