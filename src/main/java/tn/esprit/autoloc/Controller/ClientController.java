package tn.esprit.autoloc.controller;

import tn.esprit.autoloc.domain.StatutReservation;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.service.IClientService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/client")
public class ClientController {

    private final IClientService clientService;

    public ClientController(IClientService clientService) {
        this.clientService = clientService;
    }

    @PostMapping("/addClient")
    public Client addClient(@RequestBody Client client) {
        return clientService.ajouterClient(client);
    }

    @PutMapping("/updateClient")
    public Client updateClient(@RequestBody Client client) {
        return clientService.modifierClient(client);
    }

    @GetMapping("/getAllClient")
    public List<Client> getAllClients() {
        return clientService.afficherAllClient();
    }

    @GetMapping("/getClient/{id}")
    public Client getClientById(@PathVariable Long id) {
        return clientService.afficherClientById(id);
    }

    @DeleteMapping("/deleteClient/{id}")
    public void deleteClient(@PathVariable Long id) {
        clientService.supprimerClient(id);
    }

    // ===== Spring Data JPA Keywords =====

    @GetMapping("/getClientsByNom")
    public ResponseEntity<List<Client>> getClientsByNom(@RequestParam String nom) {
        return ResponseEntity.ok(clientService.rechercherClientsParNom(nom));
    }

    @GetMapping("/getClientsInscritsApres")
    public ResponseEntity<List<Client>> getClientsInscritsApres(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(clientService.afficherClientsInscritsApres(date));
    }

    @GetMapping("/existsByEmail")
    public ResponseEntity<Boolean> existsByEmail(@RequestParam String email) {
        return ResponseEntity.ok(clientService.verifierEmailExiste(email));
    }

    // ===== Requêtes JPQL =====

    @GetMapping("/jpql/getClientsByNomLike")
    public ResponseEntity<List<Client>> getClientsByNomLike(@RequestParam String nom) {
        return ResponseEntity.ok(clientService.rechercherClientsParNomJPQL(nom));
    }

    @GetMapping("/jpql/getClientsByStatutReservation")
    public ResponseEntity<List<Client>> getClientsByStatutReservation(@RequestParam StatutReservation statut) {
        return ResponseEntity.ok(clientService.afficherClientsParStatutReservation(statut));
    }

    @GetMapping("/jpql/countReservationsClient")
    public ResponseEntity<Long> countReservationsClient(@RequestParam String email) {
        return ResponseEntity.ok(clientService.compterReservationsClient(email));
    }
}
