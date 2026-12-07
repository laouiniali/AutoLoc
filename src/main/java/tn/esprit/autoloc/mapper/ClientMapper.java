package tn.esprit.autoloc.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.dto.ClientRequestDto;
import tn.esprit.autoloc.dto.ClientResponseDto;

@Mapper(componentModel = "spring")
public interface ClientMapper {

    @Mapping(target = "idClient", ignore = true)
    @Mapping(target = "numPermis", ignore = true)
    @Mapping(target = "dateInscription", ignore = true)
    @Mapping(target = "reservations", ignore = true)
    @Mapping(target = "email", source = "email", qualifiedByName = "videVersNull")
    @Mapping(target = "telephone", source = "telephone", qualifiedByName = "videVersNull")
    Client toEntity(ClientRequestDto dto);

    @Mapping(target = "id", source = "idClient")
    ClientResponseDto toResponseDto(Client client);

    /** Une chaîne vide est stockée comme NULL (l'email est unique : deux "" entreraient en conflit). */
    @Named("videVersNull")
    default String videVersNull(String valeur) {
        return (valeur == null || valeur.isBlank()) ? null : valeur.trim();
    }
}
