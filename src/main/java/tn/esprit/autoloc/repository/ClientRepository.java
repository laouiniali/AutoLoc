package tn.esprit.autoloc.repository;

import tn.esprit.autoloc.domain.StatutReservation;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.domain.Client;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ClientRepository extends JpaRepository<Client,Long> {

    // Keyword 1 : ContainingIgnoreCase
    List<Client> findByNomContainingIgnoreCase(String nom);

    // Keyword 2 : After + OrderBy ... Desc
    List<Client> findByDateInscriptionAfterOrderByDateInscriptionDesc(LocalDate date);

    // Keyword 3 : existsBy
    boolean existsByEmail(String email);

    // ===== Requêtes JPQL =====

    // JPQL 1 : recherche par nom (LIKE insensible à la casse) triée par prénom
    @Query("SELECT c FROM Client c WHERE LOWER(c.nom) LIKE LOWER(CONCAT('%', :nom, '%')) ORDER BY c.prenom")
    List<Client> retrieveClientsByNomLike(@Param("nom") String nom);

    // JPQL 2 : clients ayant au moins une réservation avec un statut donné
    @Query("SELECT DISTINCT r.client FROM Reservation r WHERE r.statut = :statut")
    List<Client> retrieveClientsByStatutReservation(@Param("statut") StatutReservation statut);

    // JPQL 3 : nombre de réservations d'un client (COUNT)
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.client.email = :email")
    long countReservationsClient(@Param("email") String email);
}
