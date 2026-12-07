package tn.esprit.autoloc.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.dto.ReservationResponseDto;
import tn.esprit.autoloc.mapper.ReservationMapper;
import tn.esprit.autoloc.repository.ClientRepository;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.repository.ReservationRepository;

import java.time.LocalDate;
import java.util.List;
@Service
@AllArgsConstructor
public class IReservationServiceImp implements IReservationService{
    private final ReservationRepository reservationRepository;
    private final ClientRepository clientRepository;
    private final ReservationMapper reservationMapper;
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

    // ===== DTO =====

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDto> consulterReservationsDto() {
        return reservationMapper.toResponseDtoList(reservationRepository.findAllWithClientAndVehicule());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDto> consulterReservationsClientDto(Long idClient) {
        if (!clientRepository.existsById(idClient)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Client introuvable : " + idClient);
        }
        return reservationMapper.toResponseDtoList(reservationRepository.findByClientIdWithVehicule(idClient));
    }
}
