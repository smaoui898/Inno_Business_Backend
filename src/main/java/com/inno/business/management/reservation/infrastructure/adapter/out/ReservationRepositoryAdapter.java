package com.inno.business.management.reservation.infrastructure.adapter.out;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Sort;

import org.springframework.stereotype.Component;

import com.inno.business.auth.infrastructure.adapter.out.persistence.SpringUserRepository;
import com.inno.business.management.beneficiaire.infrastructure.adapter.out.persistence.SpringBeneficiaireRepository;
import com.inno.business.management.reservation.domain.model.Reservation;
import com.inno.business.management.reservation.domain.port.in.GetReservationsUseCase;
import com.inno.business.management.reservation.domain.port.out.ReservationRepositoryPort;

@Component // class qui implémente le port out
public class ReservationRepositoryAdapter implements ReservationRepositoryPort {

    private final SpringReservationRepository reservationRepo;
    private final SpringUserRepository        userRepo;
    private final SpringBeneficiaireRepository beneficiaireRepo;

    public ReservationRepositoryAdapter(SpringReservationRepository reservationRepo,SpringUserRepository userRepo,SpringBeneficiaireRepository beneficiaireRepo) {
        this.reservationRepo = reservationRepo;
        this.userRepo = userRepo;
        this.beneficiaireRepo = beneficiaireRepo;
    }

    @Override
    public Reservation save(Reservation r) {
        var owner  = userRepo.findById(r.getOwnerId())
                .orElseThrow(() -> new RuntimeException("Owner non trouvé"));
        var benef  = beneficiaireRepo.findById(r.getBeneficiaireId())
                .orElseThrow(() -> new RuntimeException("Bénéficiaire non trouvé"));

        ReservationJpaEntity entity = reservationRepo.findById(
                r.getId() != null ? r.getId() : UUID.randomUUID())
                .orElse(new ReservationJpaEntity());

        entity.setId(r.getId() != null ? r.getId() : UUID.randomUUID());
        entity.setOwner(owner);
        entity.setBeneficiaire(benef);
        entity.setTypeCourse(r.getTypeCourse());
        entity.setModeHoraire(r.getModeHoraire());
        entity.setDateHeurePlanifiee(r.getDateHeurePlanifiee());
        entity.setAdresseDepart(r.getAdresseDepart());
        entity.setLatDepart(r.getLatDepart());
        entity.setLngDepart(r.getLngDepart());
        entity.setAdresseArrivee(r.getAdresseArrivee());
        entity.setLatArrivee(r.getLatArrivee());
        entity.setLngArrivee(r.getLngArrivee());
        entity.setDistanceKm(r.getDistanceKm());
        entity.setDureeMinutes(r.getDureeMinutes());
        entity.setCoutTND(r.getCoutTND());
        entity.setStatut(r.getStatut());
        if (entity.getCreatedAt() == null) entity.setCreatedAt(r.getCreatedAt());

        // Polyline
        entity.getPolyline().clear();
        if (r.getPolyline() != null) {
            r.getPolyline().forEach(pt -> entity.getPolyline().add(
                    new ReservationJpaEntity.PolylinePoint(pt.get(0), pt.get(1))));
        }

        return reservationRepo.save(entity).toDomain();
    }

    @Override
    public Optional<Reservation> findById(UUID id) {
        return reservationRepo.findById(id).map(ReservationJpaEntity::toDomain);
    }

    @Override
    public List<Reservation> findAll(UUID ownerId,
                                     GetReservationsUseCase.ReservationFilter f) {
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt");

        List<ReservationJpaEntity> entities = reservationRepo.findAll(
                ReservationSpecification.of(ownerId, f), sort);

        // Filtre participant en mémoire (nom/email/téléphone)
        return entities.stream()
                .filter(e -> matchesParticipant(e, f.participant()))
                .map(ReservationJpaEntity::toDomain)
                .toList();
    }

    private boolean matchesParticipant(ReservationJpaEntity e, String participant) {
        if (participant == null || participant.isBlank()) return true;
        String q = participant.toLowerCase(Locale.ROOT);
        var b = e.getBeneficiaire();
        return b.getPrenom().toLowerCase().contains(q)
            || b.getNom().toLowerCase().contains(q)
            || (b.getEmail() != null && b.getEmail().toLowerCase().contains(q))
            || b.getTelephone().contains(q);
    }

    @Override
    public boolean existsByIdAndOwnerId(UUID id, UUID ownerId) {
        return reservationRepo.existsByIdAndOwnerId(id, ownerId);
    }
}
