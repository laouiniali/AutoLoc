package tn.esprit.autoloc.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.dto.ClientRequestDto;
import tn.esprit.autoloc.dto.ClientResponseDto;
import tn.esprit.autoloc.service.IClientService;

import java.util.List;

@RestController
@RequestMapping("/api/clients")
@Tag(name = "Clients", description = "Gestion des clients avec DTO")
public class ClientDtoController {

    private final IClientService clientService;

    public ClientDtoController(IClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping
    @Operation(summary = "Lister les clients")
    public List<ClientResponseDto> getAll() {
        return clientService.consulterTousClientsDto();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un client par identifiant")
    public ClientResponseDto getById(@PathVariable Long id) {
        return clientService.consulterClientDto(id);
    }

    @PostMapping
    @Operation(summary = "Créer un client")
    public ResponseEntity<ClientResponseDto> create(@Valid @RequestBody ClientRequestDto request) {
        ClientResponseDto created = clientService.ajouterClientDto(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un client")
    public ClientResponseDto update(
            @PathVariable Long id,
            @Valid @RequestBody ClientRequestDto request) {
        return clientService.modifierClientDto(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un client")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        clientService.supprimerClient(id);
        return ResponseEntity.noContent().build();
    }
}
