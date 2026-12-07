package tn.esprit.autoloc.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.repository.AgenceRepository;
import tn.esprit.autoloc.repository.EmployeRepository;

import java.util.List;

@Service
@AllArgsConstructor
public class IEmployeServiceImp implements IEmployeService {
    private final EmployeRepository employeRepository;
    private final AgenceRepository agenceRepository;

    @Override
    public Employe ajouterEmploye(Employe employe) {
        return employeRepository.save(employe);
    }

    @Override
    public Employe modifierEmploye(Employe employe) {
        return employeRepository.save(employe);
    }

    @Override
    public Employe afficherEmployeById(Long id) {
        return employeRepository.findById(id).orElse(null);
    }

    @Override
    public List<Employe> afficherAllEmploye() {
        return employeRepository.findAll();
    }

    @Override
    public void supprimerEmploye(Long id) {
        employeRepository.deleteById(id);
    }

    /**
     * Désaffecte l'employé de son agence actuelle.
     * Employe est le côté propriétaire du ManyToOne.
     */
    @Override
    @Transactional
    public Employe desaffecterEmploye(Long idEmploye) {
        Employe employe = employeRepository.findById(idEmploye)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Employé introuvable : " + idEmploye));

        Agence ancienneAgence = employe.getAgence();
        if (ancienneAgence == null) {
            throw new IllegalStateException(
                    "L'employé n'est actuellement affecté à aucune agence.");
        }

        employe.setAgence(null);
        ancienneAgence.getEmployes().remove(employe);
        return employeRepository.save(employe);
    }

    /**
     * Affecte l'employé à la nouvelle agence.
     * La clé étrangère est portée par Employe.
     */
    @Override
    @Transactional
    public Employe affecterEmploye(Long idEmploye, Long idAgence) {
        Employe employe = employeRepository.findById(idEmploye)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Employé introuvable : " + idEmploye));
        Agence nouvelleAgence = agenceRepository.findById(idAgence)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Agence introuvable : " + idAgence));

        Agence ancienneAgence = employe.getAgence();
        if (ancienneAgence != null) {
            ancienneAgence.getEmployes().remove(employe);
        }

        employe.setAgence(nouvelleAgence);
        if (!nouvelleAgence.getEmployes().contains(employe)) {
            nouvelleAgence.getEmployes().add(employe);
        }
        return employeRepository.save(employe);
    }
}
