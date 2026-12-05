package tn.esprit.autoloc.Web.Controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import tn.esprit.autoloc.Services.IVehiculeServices;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.Web.dto.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/vehicules")
public class VehiculeRestController {
    private final IVehiculeServices iVehiculeServices;

    @GetMapping
    public List<VehiculeResumeDTO> findAll() {
        return iVehiculeServices.findAll();
    }

    @GetMapping("/{id}")
    public VehiculeResponseDTO findById(@PathVariable Long id) {
        return iVehiculeServices.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeResponseDTO create(@Valid @RequestBody VehiculeRequestDTO dto) {
        return iVehiculeServices.create(dto);
    }
    @GetMapping("/recherche/marque/{marque}")
    public List<VehiculeResumeDTO> findByMarque(@PathVariable String marque) {
        return iVehiculeServices.findByMarque(marque);
    }

    @GetMapping("/recherche/categorie/{categorie}/statut/{statut}")
    public List<VehiculeResumeDTO> findByCategorieAndStatut(@PathVariable CategorieVehicule categorie, @PathVariable StatutVehicule statut) {
        return iVehiculeServices.findByCategorieAndStatut(categorie, statut);
    }

    @GetMapping("/recherche/tarif/{min}/{max}")
    public List<VehiculeResumeDTO> findByTarifJournalierBetweenOrderByTarifJournalierAsc(@PathVariable BigDecimal min, @PathVariable BigDecimal max) {
        return iVehiculeServices.findByTarifJournalierBetweenOrderByTarifJournalierAsc(min, max);
    }

    @GetMapping("/recherche/modele/{keyword}")
    public List<VehiculeResumeDTO> findByModeleContainingIgnoreCase(@PathVariable String keyword) {
        return iVehiculeServices.findByModeleContainingIgnoreCase(keyword);
    }

    @GetMapping("/recherche/categories/{categories}")
    public List<VehiculeResumeDTO> findByCategorieIn(@PathVariable List<CategorieVehicule> categories) {
        return iVehiculeServices.findByCategorieIn(categories);
    }

    @GetMapping("/recherche/immatriculation/{immatriculation}")
    public boolean existsByImmatriculation(@PathVariable String immatriculation) {
        return iVehiculeServices.existsByImmatriculation(immatriculation);
    }

    @GetMapping("/recherche/statut/{statut}/nombre")
    public long countByStatut(@PathVariable StatutVehicule statut) {
        return iVehiculeServices.countByStatut(statut);
    }

    @GetMapping("/recherche/moins-chers")
    public List<VehiculeResumeDTO> findTop3ByOrderByTarifJournalierAsc() {
        return iVehiculeServices.findTop3ByOrderByTarifJournalierAsc();
    }

    @GetMapping("/recherche/agence/{agenceId}")
    public List<VehiculeResumeDTO> findByAgence_IdAgence(@PathVariable Long agenceId) {
        return iVehiculeServices.findByAgence_IdAgence(agenceId);
    }

    @GetMapping("/recherche/sans-agence")
    public List<VehiculeResumeDTO> findByAgenceIsNull() {
        return iVehiculeServices.findByAgenceIsNull();
    }

    @GetMapping("/ville/{ville}")
    public List<VehiculeResumeDTO> findByVilleAgence(@PathVariable String ville) {
        return iVehiculeServices.findByVilleAgence(ville);
    }

    @GetMapping("/equipement/{libelle}")
    public List<VehiculeResumeDTO> findByEquipement(@PathVariable String libelle) {
        return iVehiculeServices.findByEquipement(libelle);
    }

    @GetMapping("/equipements/minimum/{n}")
    public List<VehiculeResumeDTO> findAvecAuMoinsNEquipements(@PathVariable long n) {
        return iVehiculeServices.findAvecAuMoinsNEquipements(n);
    }

    @GetMapping("/reservations/client/{clientId}")
    public List<VehiculeResumeDTO> findReservesParClient(@PathVariable Long clientId) {
        return iVehiculeServices.findReservesParClient(clientId);
    }

    @GetMapping("/reservations/jamais")
    public List<VehiculeResumeDTO> findJamaisReserves() {
        return iVehiculeServices.findJamaisReserves();
    }

    @GetMapping("/maintenance/{date}")
    public List<VehiculeResumeDTO> findEnMaintenanceLe(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return iVehiculeServices.findEnMaintenanceLe(date);
    }

    @GetMapping("/statistiques/agences")
    public List<NbVehiculesAgenceDTO> compterParAgence() {
        return iVehiculeServices.compterParAgence();
    }
}
