package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.dto.ReservationResponseDto;
import tn.esprit.autoloc.domain.StatutReservation;

import java.time.LocalDate;

import java.util.List;

public interface IReservationService {
    Reservation ajouterReservation(Reservation reservation);
    Reservation modifierReservation(Reservation reservation);
    Reservation afficherReservationById(Long id);
    List<Reservation> afficherAllReservation();
    void supprimerReservation(Long id);

    List<Reservation> afficherReservationsParStatut(StatutReservation statut);
    List<Reservation> afficherReservationsEntreDates(LocalDate debut, LocalDate fin);
    List<Reservation> afficherReservationsClientParStatut(String email, StatutReservation statut);

    List<Reservation> afficherReservationsParVilleAgence(String ville);
    List<Reservation> afficherReservationsPeriode(LocalDate debut, LocalDate fin);
    List<Reservation> afficherReservationsParMarque(String marque);

    // ===== DTO =====
    List<ReservationResponseDto> consulterReservationsDto();
    List<ReservationResponseDto> consulterReservationsClientDto(Long idClient);
}
