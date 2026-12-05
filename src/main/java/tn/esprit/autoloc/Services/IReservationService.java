package tn.esprit.autoloc.Services;

import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.Vehicule;

import java.time.LocalDate;
import java.util.List;

public interface IReservationService {
    List<Reservation> findReservationsByClientEmail(String email);
    List<Vehicule> findReservedVehiclesByClientEmail(String email);
    List<Reservation> afficherReservationsParDate(LocalDate date);
}
