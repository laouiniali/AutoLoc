package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.dto.ClientRequestDto;
import tn.esprit.autoloc.dto.ClientResponseDto;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.ClientMapper;
import tn.esprit.autoloc.repository.ClientRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ClientServiceTest {

    private ClientRepository repository;
    private IClientServiceImp service;

    @BeforeEach
    void setUp() {
        repository = mock(ClientRepository.class);
        service = new IClientServiceImp(repository, new ClientMapper());
    }

    @Test
    void createClientMapsRequestAndReturnsGeneratedId() {
        ClientRequestDto request = validRequest();
        when(repository.save(any(Client.class))).thenAnswer(invocation -> {
            Client client = invocation.getArgument(0);
            client.setIdClient(10L);
            return client;
        });

        ClientResponseDto response = service.ajouterClientDto(request);

        assertEquals(10L, response.id());
        assertEquals("Ali", response.prenom());
        assertNotNull(response.dateInscription());
        verify(repository).save(any(Client.class));
    }

    @Test
    void getClientReturnsNotFoundWhenIdDoesNotExist() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> service.consulterClientDto(999L));
    }

    @Test
    void updateClientChangesExistingEntityWithoutReplacingItsId() {
        Client existing = client(5L);
        when(repository.findById(5L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        ClientResponseDto response = service.modifierClientDto(5L,
                new ClientRequestDto("Laouini", "Ali", "ali@example.com",
                        "20123456", "TN-12345"));

        assertEquals(5L, response.id());
        assertEquals("Laouini", response.nom());
        assertEquals("ali@example.com", response.email());
        verify(repository).save(existing);
    }

    @Test
    void deleteClientDoesNotDeleteAnUnknownId() {
        when(repository.findById(77L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.supprimerClient(77L));
        verify(repository, never()).delete(any(Client.class));
    }

    @Test
    void listClientsMapsEveryEntityToResponseDto() {
        when(repository.findAll()).thenReturn(List.of(client(1L), client(2L)));

        List<ClientResponseDto> responses = service.consulterTousClientsDto();

        assertEquals(2, responses.size());
        assertEquals(1L, responses.get(0).id());
        assertEquals(2L, responses.get(1).id());
    }

    private ClientRequestDto validRequest() {
        return new ClientRequestDto("Laouini", "Ali", "ali@example.com",
                "20123456", "TN-12345");
    }

    private Client client(Long id) {
        Client client = new Client();
        client.setIdClient(id);
        client.setNom("Laouini");
        client.setPrenom("Ali");
        client.setEmail("ali" + id + "@example.com");
        client.setTelephone("20123456");
        client.setNumPermis("TN-" + id);
        return client;
    }
}
