package tn.esprit.autoloc.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.EquipementRepository;
import tn.esprit.autoloc.repository.VehiculeRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@AllArgsConstructor
public class IVehiculeServiceImp implements IVehiculeService {
    private final VehiculeRepository vehiculeRepository;
    private final EquipementRepository equipementRepository;

    @Override
    public Vehicule ajouterVehicule(Vehicule vehicule) {
        return vehiculeRepository.save(vehicule);
    }

    @Override
    public Vehicule modifierVehicule(Vehicule vehicule) {
        return vehiculeRepository.save(vehicule);
    }

    @Override
    public Vehicule afficherVehiculeById(Long id) {
        return vehiculeRepository.findById(id).orElse(null);
    }

    @Override
    public List<Vehicule> modifierAllVehicule() {
        return vehiculeRepository.findAll();
    }

    @Override
    public void supprimerVehicule(Long id) {
        vehiculeRepository.deleteById(id);
    }

    /**
     * Vehicule est propriétaire du ManyToMany (Equipement utilise mappedBy).
     */
    @Override
    @Transactional
    public Vehicule affecterEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Véhicule introuvable : " + idVehicule));
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Équipement introuvable : " + idEquipement));

        if (!vehicule.getEquipements().contains(equipement)) {
            vehicule.getEquipements().add(equipement);
            equipement.getVehicules().add(vehicule);
        }
        return vehiculeRepository.save(vehicule);
    }

    @Override
    @Transactional
    public Vehicule desaffecterEquipement(Long idVehicule, Long idEquipement) {
        Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Véhicule introuvable : " + idVehicule));
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Équipement introuvable : " + idEquipement));

        vehicule.getEquipements().remove(equipement);
        equipement.getVehicules().remove(vehicule);
        return vehiculeRepository.save(vehicule);
    }

    @Override
    public List<Vehicule> afficherVehiculeByMarque(String m) {
        return vehiculeRepository.findByMarqueLike(m);
    }

    @Override
    public List<Vehicule> afficherVehiculesParStatutEtCategorie(StatutVehicule statut, CategorieVehicule categorie) {
        return vehiculeRepository.findByStatutAndCategorie(statut, categorie);
    }

    @Override
    public List<Vehicule> afficherVehiculesParTarif(BigDecimal min, BigDecimal max) {
        return vehiculeRepository.findByTarifJournalierBetweenOrderByTarifJournalierAsc(min, max);
    }

    @Override
    public long compterVehiculesParVille(String ville) {
        return vehiculeRepository.countByAgenceVille(ville);
    }


    // ===== Requêtes JPQL =====

    @Override
    public List<Vehicule> afficherVehiculesParVilleEtStatut(String ville, StatutVehicule statut) {
        return vehiculeRepository.retrieveVehiculesByVilleAndStatut(ville, statut);
    }

    @Override
    public List<Vehicule> afficherVehiculesTarifMax(BigDecimal max) {
        return vehiculeRepository.retrieveVehiculesTarifMax(max);
    }

    @Override
    public List<Vehicule> afficherVehiculesReservesParClient(String email) {
        return vehiculeRepository.retrieveVehiculesReservesParClient(email);
    }

    @Scheduled(initialDelay = 5, fixedRate = 60, timeUnit = TimeUnit.SECONDS)
    public void actualiserEtatVehicules() {
        List<Vehicule> v = vehiculeRepository.findAll();
        Integer nb = v.size();
        System.out.println("Le nombre total des vehicules : " + nb);
        System.out.println("Date et heure : " + LocalDateTime.now());
    }

    @Scheduled(cron = "0 0 9 * * MON")
    public void genererRapportVehicules() {
        List<Vehicule> v = vehiculeRepository.findAll();
        Integer nb = v.size();
        System.out.println("===== RAPPORT DES VEHICULES =====");
        System.out.println("Nombre total des vehicules : " + nb);
        System.out.println("Date et heure : " + LocalDateTime.now());
        System.out.println("=================================");
    }

}
