package tn.esprit.autoloc.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.repository.ReservationRepository;

import java.time.LocalDate;
import java.util.List;
@Service
@AllArgsConstructor
public class IReservationServiceImp implements IReservationService{
    private final ReservationRepository reservationRepository;
    @Override
    public Reservation ajouterReservation(Reservation reservation) {
        return reservationRepository.save(reservation);
    }

    @Override
    public Reservation modifierReservation(Reservation reservation) {
        return reservationRepository.save(reservation);
    }

    @Override
    public Reservation afficherReservationById(Long id) {
        return reservationRepository.findById(id).orElse(null);
    }

    @Override
    public List<Reservation> afficherAllReservation() {
        return reservationRepository.findAll();
    }

    @Override
    public void supprimerReservation(Long id) {
        reservationRepository.deleteById(id);

    }

    @Override
    public List<Reservation> afficherReservationsParStatut(StatutReservation statut) {
        return reservationRepository.findByStatut(statut);
    }

    @Override
    public List<Reservation> afficherReservationsEntreDates(LocalDate debut, LocalDate fin) {
        return reservationRepository.findByDateDebutBetween(debut, fin);
    }

    @Override
    public List<Reservation> afficherReservationsClientParStatut(String email, StatutReservation statut) {
        return reservationRepository.findByClientEmailAndStatut(email, statut);
    }

    // ===== Requêtes JPQL =====

    @Override
    public List<Reservation> afficherReservationsParVilleAgence(String ville) {
        return reservationRepository.retrieveReservationsByVilleAgence(ville);
    }

    @Override
    public List<Reservation> afficherReservationsPeriode(LocalDate debut, LocalDate fin) {
        return reservationRepository.retrieveReservationsPeriode(debut, fin);
    }

    @Override
    public List<Reservation> afficherReservationsParMarque(String marque) {
        return reservationRepository.retrieveReservationsByMarque(marque);
    }
}
