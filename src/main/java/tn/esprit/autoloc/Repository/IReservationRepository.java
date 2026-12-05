package tn.esprit.autoloc.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.Vehicule;

import java.time.LocalDate;
import java.util.List;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {
    List<Reservation> findByClient_Email(String email);

    @Query("SELECT DISTINCT res.vehicule FROM Reservation res " +
            "WHERE res.client.email = :email AND res.statut <> :excludedStatus")
    List<Vehicule> findReservedVehiclesByClientEmail(
            @Param("email") String email,
            @Param("excludedStatus") StatutReservation excludedStatus);

    @Query("SELECT res FROM Reservation res WHERE res.dateDebut < :date")
    List<Reservation> afficherReservationsParDate(@Param("date") LocalDate date);
}
