package tn.esprit.autoloc.dto;

import tn.esprit.autoloc.domain.StatutReservation;

import java.time.LocalDate;

/** Vue aplatie d'une réservation : infos essentielles du client et du véhicule. */
public record ReservationResponseDto(
        Long id,
        LocalDate dateDebut,
        LocalDate dateFin,
        StatutReservation statut,
        String clientNom,
        String clientPrenom,
        String vehiculeMarque,
        String vehiculeModele,
        String vehiculeImmatriculation
) {
}
