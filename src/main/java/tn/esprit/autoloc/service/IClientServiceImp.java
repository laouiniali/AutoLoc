package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.StatutReservation;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.repository.ClientRepository;

import java.time.LocalDate;
import java.util.List;
@Service
@AllArgsConstructor
public class IClientServiceImp implements IClientService{
    private final ClientRepository clientRepository;

    @Override
    public Client ajouterClient(Client client) {
        return clientRepository.save(client);
    }

    @Override
    public Client modifierClient(Client client) {
        return clientRepository.save(client);
    }

    @Override
    public Client afficherClientById(Long id) {
        return clientRepository.findById(id).orElse(null);
    }

    @Override
    public List<Client> afficherAllClient() {
        return clientRepository.findAll();
    }

    @Override
    public void supprimerClient(Long id) {
        clientRepository.deleteById(id);

    }

    @Override
    public List<Client> rechercherClientsParNom(String nom) {
        return clientRepository.findByNomContainingIgnoreCase(nom);
    }

    @Override
     public List<Client> afficherClientsInscritsApres(LocalDate date) {
        return clientRepository.findByDateInscriptionAfterOrderByDateInscriptionDesc(date);
    }

    @Override
    public boolean verifierEmailExiste(String email) {
        return clientRepository.existsByEmail(email);
    }

    // ===== Requêtes JPQL =====

    @Override
    public List<Client> rechercherClientsParNomJPQL(String nom) {
        return clientRepository.retrieveClientsByNomLike(nom);
    }

    @Override
    public List<Client> afficherClientsParStatutReservation(StatutReservation statut) {
        return clientRepository.retrieveClientsByStatutReservation(statut);
    }

    @Override
    public long compterReservationsClient(String email) {
        return clientRepository.countReservationsClient(email);
    }
}
