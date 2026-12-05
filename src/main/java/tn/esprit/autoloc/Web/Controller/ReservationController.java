package tn.esprit.autoloc.Web.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.Services.IReservationService;
import tn.esprit.autoloc.domain.Reservation;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Reservation", description = "Consultation des réservations")
@RestController
@RequiredArgsConstructor
@RequestMapping("/Reservations")
public class ReservationController {

    private final IReservationService reservationService;

    @GetMapping("/by-client/{email}")
    @Operation(summary = "Afficher les réservations d'un client par email")
    public List<Reservation> findReservationsByClientEmail(@PathVariable String email) {
        return reservationService.findReservationsByClientEmail(email);
    }

    @GetMapping("/before-date")
    @Operation(summary = "Afficher les réservations dont la date de début précède la date fournie")
    public List<Reservation> afficherReservationsParDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return reservationService.afficherReservationsParDate(date);
    }
}
