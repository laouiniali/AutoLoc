package tn.esprit.autoloc.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.dto.ClientRequestDto;
import tn.esprit.autoloc.dto.ClientResponseDto;

import java.time.LocalDate;

@Component
public class ClientMapper {

    public Client toEntity(ClientRequestDto dto) {
        if (dto == null) {
            return null;
        }

        Client client = new Client();
        client.setNom(dto.nom());
        client.setPrenom(dto.prenom());
        client.setEmail(dto.email());
        client.setTelephone(dto.telephone());
        client.setNumPermis(dto.numPermis());
        client.setDateInscription(LocalDate.now());
        return client;
    }

    public void updateEntity(Client client, ClientRequestDto dto) {
        client.setNom(dto.nom());
        client.setPrenom(dto.prenom());
        client.setEmail(dto.email());
        client.setTelephone(dto.telephone());
        client.setNumPermis(dto.numPermis());
    }

    public ClientResponseDto toResponseDto(Client client) {
        if (client == null) {
            return null;
        }

        return new ClientResponseDto(
                client.getIdClient(), client.getNom(), client.getPrenom(),
                client.getEmail(), client.getTelephone(), client.getNumPermis(),
                client.getDateInscription()
        );
    }
}
