package tn.esprit.autoloc.repository;

import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface VehiculeRepository extends JpaRepository<Vehicule, Long> {
    List<Vehicule> findByMarqueLike(String marque);

    // Keyword 1 : And
    List<Vehicule> findByStatutAndCategorie(StatutVehicule statut, CategorieVehicule categorie);

    // Keyword 2 : Between + OrderBy ... Asc
    List<Vehicule> findByTarifJournalierBetweenOrderByTarifJournalierAsc(BigDecimal min, BigDecimal max);

    // Keyword 3 : countBy (propriété imbriquée agence.ville)
    long countByAgenceVille(String ville);

    // ===== Requêtes JPQL =====

    // JPQL 1 : véhicules d'une ville (jointure agence) ayant un statut donné
    @Query("SELECT v FROM Vehicule v WHERE v.agence.ville = :ville AND v.statut = :statut")
    List<Vehicule> retrieveVehiculesByVilleAndStatut(@Param("ville") String ville, @Param("statut") StatutVehicule statut);

    // JPQL 2 : véhicules dont le tarif est inférieur ou égal à un maximum, du plus cher au moins cher
    @Query("SELECT v FROM Vehicule v WHERE v.tarifJournalier <= :max ORDER BY v.tarifJournalier DESC")
    List<Vehicule> retrieveVehiculesTarifMax(@Param("max") BigDecimal max);

    // JPQL 3 : véhicules réservés par un client (navigation Reservation -> Vehicule)
    @Query("SELECT DISTINCT r.vehicule FROM Reservation r WHERE r.client.email = :email")
    List<Vehicule> retrieveVehiculesReservesParClient(@Param("email") String email);
}
