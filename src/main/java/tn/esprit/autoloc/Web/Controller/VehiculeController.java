package tn.esprit.autoloc.Web.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.Services.IReservationService;
import tn.esprit.autoloc.Services.IVehiculeServices;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Vehicule;

import java.math.BigDecimal;
import java.util.List;

@Tag(name = "VehiculeAhmed_Hajji", description = "Gestion des vehicules")
@RestController
@RequiredArgsConstructor
@RequestMapping("Vehicules")
public class VehiculeController {
    private final IVehiculeServices iVehiculeServices;
    private final IReservationService reservationService;
    @Operation(summary = "Ajouter un vehicule", description = "Cette méthode permet d'ajouter un vehicule")
    @PostMapping("add")
    Vehicule createVehicule(@RequestBody Vehicule vehicule){
        return iVehiculeServices.addVehicule(vehicule);
    }

    @Operation(summary = "Récupérer un vehicule par son ID", description = "Cette méthode permet de récupérer un vehicule par son ID")
    @GetMapping("get/{id}")
    Vehicule getVehiculeById(@PathVariable Long id) {
        return iVehiculeServices.getVehiculeById(id);
    }
    @Operation(summary = "Récupérer tous les vehicules", description = "Cette méthode permet de récupérer tous les vehicules")
    @GetMapping("getAll")
    List<Vehicule> getAllVehicules() {
        return iVehiculeServices.getAllVehicules();
    }
    @Operation(summary = "Mettre à jour un vehicule", description = "Cette méthode permet de mettre à jour un vehicule")
    @PutMapping("update")
    Vehicule updateVehicule(@RequestBody Vehicule vehicule) {
        return iVehiculeServices.updateVehicule(vehicule);
    }

    @Operation(summary = "Supprimer un vehicule", description = "Cette méthode permet de supprimer un vehicule")
    @DeleteMapping("delete/{id}")
    void deleteVehicule(@PathVariable Long id) {
        iVehiculeServices.deleteVehicule(id);
    }
    @PutMapping("/assign/{vehiculeId}/toAgence/{agenceId}")
    @Operation(summary = "Assigner un vehicule à une agence", description = "Cette méthode permet d'assigner un vehicule à une agence")
    public Vehicule assignVehiculeToAgence(@PathVariable Long vehiculeId, @PathVariable Long agenceId) {
        return iVehiculeServices.assignVehiculeToAgence(vehiculeId, agenceId);
    }

    @PutMapping("/assign/{vehiculeId}/toEquipement/{equipementId}")
    @Operation(summary = "Assigner un equipement a un vehicule",
            description = "Ajoute un equipement au vehicule sans dupliquer une association existante")
    public Vehicule assignVehiculeToEquipement(@PathVariable("vehiculeId") Long vehiculeId,
                                               @PathVariable("equipementId") Long equipementId) {
        return iVehiculeServices.assignVehiculeToEquipement(vehiculeId, equipementId);
    }
    @PutMapping("/unassign/{vehiculeId}/fromAgence/{agenceId}")
    @Operation(summary = "Désassigner un vehicule d'une agence", description = "Cette méthode permet de désassigner un vehicule d'une agence")
    public Vehicule unassignVehiculeToAgence(@PathVariable Long vehiculeId, @PathVariable Long agenceId) {
        return iVehiculeServices.unassignVehiculeToAgence(vehiculeId, agenceId);
    }
    @PutMapping("/unassign/{vehiculeId}/fromEquipement/{equipementId}")
    @Operation(summary = "Désassigner un equipement d'un vehicule", description = "Supprime un equipement du vehicule si l'association existe")
    public Vehicule unassignVehiculeToEquipement(@PathVariable("vehiculeId") Long vehiculeId, @PathVariable("equipementId") Long equipementId) {
        return iVehiculeServices.unassignVehiculeToEquipement(vehiculeId, equipementId);
    }
    @GetMapping("/listByCategorie/{categorie}")
    @Operation(summary = "Afficher les vehicules par categorie", description = "Cette méthode permet d'afficher les vehicules par categorie")
    public List<Vehicule> afficherVehiculesParCategorie(@PathVariable CategorieVehicule categorie) {
        return iVehiculeServices.afficherVehiculesParCategorie(categorie);
    }

    @GetMapping("/listByCategorieAndTarif/{categorie}")
    @Operation(summary = "Afficher les véhicules par catégorie et tarif journalier", description = "Les bornes min et max sont incluses.")
    public List<Vehicule> afficherVehiculesParCategorieEtTarif(
            @PathVariable CategorieVehicule categorie,
            @RequestParam BigDecimal min,
            @RequestParam BigDecimal max) {
        return iVehiculeServices.afficherVehiculesParCategorieEtTarif(categorie, min, max);
    }

    @GetMapping("/reservedByClient/{email}")
    @Operation(summary = "Afficher les véhicules réservés par un client par email")
    public List<Vehicule> findReservedVehiclesByClientEmail(@PathVariable String email) {
        return reservationService.findReservedVehiclesByClientEmail(email);
    }
}
