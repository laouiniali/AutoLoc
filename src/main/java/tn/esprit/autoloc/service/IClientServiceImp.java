package tn.esprit.autoloc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.dto.ClientRequestDto;
import tn.esprit.autoloc.dto.ClientResponseDto;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.ClientMapper;
import tn.esprit.autoloc.repository.ClientRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class IClientServiceImp implements IClientService {

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;

    @Override
    public Client ajouterClient(Client client) {
        return clientRepository.save(client);
    }

    @Override
    public Client modifierClient(Client client) {
        if (client.getIdClient() == null) {
            throw new ResourceNotFoundException("L'identifiant du client est obligatoire.");
        }

        Client existing = findClientOrThrow(client.getIdClient());
        existing.setNom(client.getNom());
        existing.setPrenom(client.getPrenom());
        existing.setEmail(client.getEmail());
        existing.setTelephone(client.getTelephone());
        existing.setNumPermis(client.getNumPermis());
        return clientRepository.save(existing);
    }

    @Override
    @Transactional(readOnly = true)
    public Client afficherClientById(Long id) {
        return findClientOrThrow(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Client> afficherAllClient() {
        return clientRepository.findAll();
    }

    @Override
    public void supprimerClient(Long id) {
        Client existing = findClientOrThrow(id);
        clientRepository.delete(existing);
    }

    @Override
    public ClientResponseDto ajouterClientDto(ClientRequestDto request) {
        Client saved = clientRepository.save(clientMapper.toEntity(request));
        return clientMapper.toResponseDto(saved);
    }

    @Override
    public ClientResponseDto modifierClientDto(Long id, ClientRequestDto request) {
        Client existing = findClientOrThrow(id);
        clientMapper.updateEntity(existing, request);
        return clientMapper.toResponseDto(clientRepository.save(existing));
    }

    @Override
    @Transactional(readOnly = true)
    public ClientResponseDto consulterClientDto(Long id) {
        return clientMapper.toResponseDto(findClientOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientResponseDto> consulterTousClientsDto() {
        return clientRepository.findAll().stream()
                .map(clientMapper::toResponseDto)
                .toList();
    }

    private Client findClientOrThrow(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client introuvable : " + id));
    }
}
