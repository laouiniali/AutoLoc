package tn.esprit.autoloc.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.IVehiculeService;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/vehicule")
public class VehiculeController {

    private final IVehiculeService vehiculeService;

    public VehiculeController(IVehiculeService vehiculeService) {
        this.vehiculeService = vehiculeService;
    }

    @PostMapping("/addVehicule")
    public Vehicule addVehicule(@RequestBody Vehicule vehicule) {
        return vehiculeService.ajouterVehicule(vehicule);
    }

    @PutMapping("/updateVehicule")
    public Vehicule updateVehicule(@RequestBody Vehicule vehicule) {
        return vehiculeService.modifierVehicule(vehicule);
    }

    @GetMapping("/getAllVehicules")
    public List<Vehicule> getAllVehicules() {
        return vehiculeService.modifierAllVehicule();
    }

    @GetMapping("/getVehicule/{id}")
    public Vehicule getVehiculeById(@PathVariable Long id) {
        return vehiculeService.afficherVehiculeById(id);
    }

    @DeleteMapping("/deleteVehicule/{id}")
    public void deleteVehicule(@PathVariable Long id) {
        vehiculeService.supprimerVehicule(id);
    }

    @PutMapping("/{idVehicule}/equipements/{idEquipement}")
    public Vehicule affecterEquipement(@PathVariable Long idVehicule,
                                       @PathVariable Long idEquipement) {
        return vehiculeService.affecterEquipement(idVehicule, idEquipement);
    }

    @DeleteMapping("/{idVehicule}/equipements/{idEquipement}")
    public Vehicule desaffecterEquipement(@PathVariable Long idVehicule,
                                          @PathVariable Long idEquipement) {
        return vehiculeService.desaffecterEquipement(idVehicule, idEquipement);
    }

    @GetMapping("/getVehiculeByMarque/{m}")
    public List<Vehicule> afficherVehiculeByMarque(@PathVariable("m") String m) {
        return vehiculeService.afficherVehiculeByMarque(m);
    }

    // ===== Spring Data JPA Keywords =====

    @GetMapping("/getVehiculesByStatutAndCategorie")
    public ResponseEntity<List<Vehicule>> getVehiculesByStatutAndCategorie(@RequestParam StatutVehicule statut,
                                                                           @RequestParam CategorieVehicule categorie) {
        return ResponseEntity.ok(vehiculeService.afficherVehiculesParStatutEtCategorie(statut, categorie));
    }

    @GetMapping("/getVehiculesByTarifBetween")
    public ResponseEntity<List<Vehicule>> getVehiculesByTarifBetween(@RequestParam BigDecimal min,
                                                                     @RequestParam BigDecimal max) {
        return ResponseEntity.ok(vehiculeService.afficherVehiculesParTarif(min, max));
    }

    @GetMapping("/countVehiculesByVille/{ville}")
    public ResponseEntity<Long> countVehiculesByVille(@PathVariable String ville) {
        return ResponseEntity.ok(vehiculeService.compterVehiculesParVille(ville));
    }

    // ===== Requêtes JPQL =====

    @GetMapping("/jpql/getVehiculesByVilleAndStatut")
    public ResponseEntity<List<Vehicule>> getVehiculesByVilleAndStatut(@RequestParam String ville,
                                                                       @RequestParam StatutVehicule statut) {
        return ResponseEntity.ok(vehiculeService.afficherVehiculesParVilleEtStatut(ville, statut));
    }

    @GetMapping("/jpql/getVehiculesTarifMax")
    public ResponseEntity<List<Vehicule>> getVehiculesTarifMax(@RequestParam BigDecimal max) {
        return ResponseEntity.ok(vehiculeService.afficherVehiculesTarifMax(max));
    }

    @GetMapping("/jpql/getVehiculesReservesParClient")
    public ResponseEntity<List<Vehicule>> getVehiculesReservesParClient(@RequestParam String email) {
        return ResponseEntity.ok(vehiculeService.afficherVehiculesReservesParClient(email));
    }
}
