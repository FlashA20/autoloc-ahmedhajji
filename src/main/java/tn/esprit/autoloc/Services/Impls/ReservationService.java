package tn.esprit.autoloc.Services.Impls;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.autoloc.Repository.IReservationRepository;
import tn.esprit.autoloc.Services.IReservationService;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.Vehicule;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationService implements IReservationService {

    private final IReservationRepository reservationRepository;

    @Override
    public List<Reservation> findReservationsByClientEmail(String email) {
        return reservationRepository.findByClient_Email(email);
    }

    @Override
    public List<Vehicule> findReservedVehiclesByClientEmail(String email) {
        return reservationRepository.findReservedVehiclesByClientEmail(email, StatutReservation.ANNULEE);
    }

    @Override
    public List<Reservation> afficherReservationsParDate(LocalDate date) {
        return reservationRepository.afficherReservationsParDate(date);
    }
}
