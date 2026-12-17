package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.dto.ClientRequestDto;
import tn.esprit.autoloc.dto.ClientResponseDto;

import java.util.List;

public interface IClientService {
    Client ajouterClient(Client client);
    Client modifierClient(Client client);
    Client afficherClientById(Long id);
    List<Client> afficherAllClient();
    void supprimerClient(Long id);

    ClientResponseDto ajouterClientDto(ClientRequestDto request);
    ClientResponseDto modifierClientDto(Long id, ClientRequestDto request);
    ClientResponseDto consulterClientDto(Long id);
    List<ClientResponseDto> consulterTousClientsDto();
}
