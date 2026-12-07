package tn.esprit.autoloc.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.dto.ClientRequestDto;
import tn.esprit.autoloc.dto.ClientResponseDto;
import tn.esprit.autoloc.service.IClientService;

@RestController
@RequestMapping("/api/clients")
public class ClientDtoController {

    private final IClientService clientService;

    public ClientDtoController(IClientService clientService) {
        this.clientService = clientService;
    }

    @PostMapping
    public ResponseEntity<ClientResponseDto> ajouter(@Valid @RequestBody ClientRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clientService.ajouterClientDto(dto));
    }

    @GetMapping("/{id}")
    public ClientResponseDto consulter(@PathVariable Long id) {
        return clientService.consulterClientDto(id);
    }
}
