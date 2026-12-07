package tn.esprit.autoloc.dto;

/** Données renvoyées par l'API pour un client (sans email ni numéro de permis). */
public record ClientResponseDto(
        Long id,
        String nom,
        String prenom,
        String telephone
) {
}
