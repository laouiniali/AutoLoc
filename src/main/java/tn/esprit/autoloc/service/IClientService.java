package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.dto.ClientRequestDto;
import tn.esprit.autoloc.dto.ClientResponseDto;

import java.time.LocalDate;
import java.util.List;

public interface IClientService {
    Client ajouterClient(Client client);
    Client modifierClient(Client client);
    Client afficherClientById(Long id);
    List<Client> afficherAllClient();
    void supprimerClient(Long id);

    List<Client> rechercherClientsParNom(String nom);
    List<Client> afficherClientsInscritsApres(LocalDate date);
    boolean verifierEmailExiste(String email);

    List<Client> rechercherClientsParNomJPQL(String nom);
    List<Client> afficherClientsParStatutReservation(StatutReservation statut);
    long compterReservationsClient(String email);

    // ===== DTO =====
    ClientResponseDto ajouterClientDto(ClientRequestDto dto);
    ClientResponseDto consulterClientDto(Long id);
}
