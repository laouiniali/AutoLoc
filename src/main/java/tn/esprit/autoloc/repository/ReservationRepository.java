package tn.esprit.autoloc.repository;

import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation,Long> {

    // Keyword 1 : égalité simple sur un enum
    List<Reservation> findByStatut(StatutReservation statut);

    // Keyword 2 : Between sur des dates
    List<Reservation> findByDateDebutBetween(LocalDate debut, LocalDate fin);

    // Keyword 3 : propriété imbriquée client.email + And
    List<Reservation> findByClientEmailAndStatut(String email, StatutReservation statut);

    // ===== DTO : chargement du client et du véhicule en une seule requête =====

    @Query("SELECT r FROM Reservation r JOIN FETCH r.client JOIN FETCH r.vehicule ORDER BY r.idReservation")
    List<Reservation> findAllWithClientAndVehicule();

    @Query("SELECT r FROM Reservation r JOIN FETCH r.client JOIN FETCH r.vehicule WHERE r.client.idClient = :idClient ORDER BY r.idReservation")
    List<Reservation> findByClientIdWithVehicule(@Param("idClient") Long idClient);

    // ===== Requêtes JPQL =====

    // JPQL 1 : réservations des véhicules d'une ville (double jointure vehicule -> agence)
    @Query("SELECT r FROM Reservation r WHERE r.vehicule.agence.ville = :ville")
    List<Reservation> retrieveReservationsByVilleAgence(@Param("ville") String ville);

    // JPQL 2 : réservations comprises entre deux dates, triées par date de début
    @Query("SELECT r FROM Reservation r WHERE r.dateDebut >= :debut AND r.dateFin <= :fin ORDER BY r.dateDebut")
    List<Reservation> retrieveReservationsPeriode(@Param("debut") LocalDate debut, @Param("fin") LocalDate fin);

    // JPQL 3 : réservations d'une marque de véhicule
    @Query("SELECT r FROM Reservation r WHERE r.vehicule.marque = :marque")
    List<Reservation> retrieveReservationsByMarque(@Param("marque") String marque);
}
