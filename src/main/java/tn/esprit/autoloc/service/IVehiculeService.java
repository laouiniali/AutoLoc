package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;

import java.math.BigDecimal;

import java.util.List;

public interface IVehiculeService {
    Vehicule ajouterVehicule(Vehicule vehicule);
    Vehicule modifierVehicule(Vehicule vehicule);
    Vehicule afficherVehiculeById(Long id);
    List<Vehicule> modifierAllVehicule();
    void supprimerVehicule(Long id);
    Vehicule affecterEquipement(Long idVehicule, Long idEquipement);
    Vehicule desaffecterEquipement(Long idVehicule, Long idEquipement);

    List<Vehicule> afficherVehiculeByMarque(String m);

    List<Vehicule> afficherVehiculesParStatutEtCategorie(StatutVehicule statut, CategorieVehicule categorie);
    List<Vehicule> afficherVehiculesParTarif(BigDecimal min, BigDecimal max);
    long compterVehiculesParVille(String ville);

    List<Vehicule> afficherVehiculesParVilleEtStatut(String ville, StatutVehicule statut);
    List<Vehicule> afficherVehiculesTarifMax(BigDecimal max);
    List<Vehicule> afficherVehiculesReservesParClient(String email);
}
