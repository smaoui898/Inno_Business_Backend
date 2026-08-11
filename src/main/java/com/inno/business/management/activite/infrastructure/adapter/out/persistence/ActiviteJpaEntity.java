package com.inno.business.management.activite.infrastructure.adapter.out.persistence;

import java.time.LocalDateTime;
import java.util.UUID;

import com.inno.business.auth.infrastructure.adapter.out.persistence.CompanyJpaEntity;
import com.inno.business.auth.infrastructure.adapter.out.persistence.UserJpaEntity;
import com.inno.business.management.activite.domain.model.Activite;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "activites")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ActiviteJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY) // Manytoone : plusieurs activites peuvent avoir le meme owner
    @JoinColumn(name = "owner_id", nullable = false)
    private UserJpaEntity owner;

    @ManyToOne(fetch = FetchType.LAZY) // Manytoone : plusieurs activites peuvent avoir la meme societe
    @JoinColumn(name = "societe_id")
    private CompanyJpaEntity societe;

    @Column(nullable = false)
    private String nom;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Activite toDomain() {
        return new Activite(
                id,
                owner.getId(),
                societe != null ? societe.getId() : null,
                nom,
                createdAt
        );
    }
}
