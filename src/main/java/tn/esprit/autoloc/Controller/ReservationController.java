package tn.esprit.autoloc.controller;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.service.IReservationService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/reservation")
public class ReservationController {

    private final IReservationService reservationService;

    public ReservationController(IReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping("/addReservation")
    public Reservation addReservation(@RequestBody Reservation reservation) {
        return reservationService.ajouterReservation(reservation);
    }

    @PutMapping("/updateReservation")
    public Reservation updateReservation(@RequestBody Reservation reservation) {
        return reservationService.modifierReservation(reservation);
    }

    @GetMapping("/getAllReservation")
    public List<Reservation> getAllReservations() {
        return reservationService.afficherAllReservation();
    }

    @GetMapping("/getReservation/{id}")
    public Reservation getReservationById(@PathVariable Long id) {
        return reservationService.afficherReservationById(id);
    }

    @DeleteMapping("/deleteReservation/{id}")
    public void deleteReservation(@PathVariable Long id) {
        reservationService.supprimerReservation(id);
    }

    // ===== Spring Data JPA Keywords =====

    @GetMapping("/getReservationsByStatut")
    public ResponseEntity<List<Reservation>> getReservationsByStatut(@RequestParam StatutReservation statut) {
        return ResponseEntity.ok(reservationService.afficherReservationsParStatut(statut));
    }

    @GetMapping("/getReservationsBetween")
    public ResponseEntity<List<Reservation>> getReservationsBetween(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
                                                                    @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return ResponseEntity.ok(reservationService.afficherReservationsEntreDates(debut, fin));
    }

    @GetMapping("/getReservationsByClientAndStatut")
    public ResponseEntity<List<Reservation>> getReservationsByClientAndStatut(@RequestParam String email,
                                                                             @RequestParam StatutReservation statut) {
        return ResponseEntity.ok(reservationService.afficherReservationsClientParStatut(email, statut));
    }

    // ===== Requêtes JPQL =====

    @GetMapping("/jpql/getReservationsByVilleAgence")
    public ResponseEntity<List<Reservation>> getReservationsByVilleAgence(@RequestParam String ville) {
        return ResponseEntity.ok(reservationService.afficherReservationsParVilleAgence(ville));
    }

    @GetMapping("/jpql/getReservationsPeriode")
    public ResponseEntity<List<Reservation>> getReservationsPeriode(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
                                                                    @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return ResponseEntity.ok(reservationService.afficherReservationsPeriode(debut, fin));
    }

    @GetMapping("/jpql/getReservationsByMarque")
    public ResponseEntity<List<Reservation>> getReservationsByMarque(@RequestParam String marque) {
        return ResponseEntity.ok(reservationService.afficherReservationsParMarque(marque));
    }
}
