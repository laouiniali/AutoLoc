package tn.esprit.autoloc.controller;

import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.dto.ReservationResponseDto;
import tn.esprit.autoloc.service.IReservationService;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservationDtoController {

    private final IReservationService reservationService;

    public ReservationDtoController(IReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping
    public List<ReservationResponseDto> toutes() {
        return reservationService.consulterReservationsDto();
    }

    @GetMapping("/client/{idClient}")
    public List<ReservationResponseDto> parClient(@PathVariable Long idClient) {
        return reservationService.consulterReservationsClientDto(idClient);
    }
}
