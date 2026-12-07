package tn.esprit.autoloc.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.AgenceRepository;
import tn.esprit.autoloc.repository.VehiculeRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@AllArgsConstructor
public class IAgenceServiceImp implements IAgenceService {
    private final AgenceRepository agenceRepository;
    private final VehiculeRepository vehiculeRepository;

    @Override
    public Agence ajouterAgence(Agence agence) {
        return agenceRepository.save(agence);
    }

    @Override
    public Agence modifierAgence(Agence agence) {
        return agenceRepository.save(agence);
    }

    @Override
    public Agence afficherAgence(Long id) {
        return agenceRepository.findById(id).orElse(null);
    }

    @Override
    public List<Agence> afficherAllAgence() {
        return agenceRepository.findAll();
    }

    @Override
    public void supprimerAgence(Long id) {
        agenceRepository.deleteById(id);
    }

    /**
     * Enregistre une agence avec ses deux nouveaux véhicules.
     * Vehicule est le côté propriétaire du ManyToOne.
     */
    @Override
    @Transactional
    public Agence ajouterAgenceEtAffecterVehicules(Agence agence) {
        if (agence == null) {
            throw new IllegalArgumentException("L'agence est obligatoire.");
        }
        if (agence.getVehicules() == null || agence.getVehicules().size() != 2) {
            throw new IllegalArgumentException(
                    "L'agence doit contenir exactement deux véhicules.");
        }

        List<Vehicule> nouveauxVehicules = List.copyOf(agence.getVehicules());
        agence.setVehicules(new java.util.ArrayList<>());

        Agence agenceEnregistree = agenceRepository.save(agence);

        for (Vehicule vehicule : nouveauxVehicules) {
            vehicule.setAgence(agenceEnregistree);
            Vehicule vehiculeEnregistre = vehiculeRepository.save(vehicule);
            agenceEnregistree.getVehicules().add(vehiculeEnregistre);
        }

        return agenceEnregistree;
    }

    @Scheduled(fixedDelay = 2, timeUnit = TimeUnit.MINUTES)
    public void suivreNombreAgences() {
        List<Agence> a = agenceRepository.findAll();
        Integer nb = a.size();
        System.out.println("Le nombre total des agences : " + nb);
        System.out.println("Date et heure : " + LocalDateTime.now());
    }
}
