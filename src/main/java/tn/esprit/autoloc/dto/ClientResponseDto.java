package tn.esprit.autoloc.dto;

import java.time.LocalDate;

public record ClientResponseDto(
        Long id,
        String nom,
        String prenom,
        String email,
        String telephone,
        String numPermis,
        LocalDate dateInscription
) {
}
