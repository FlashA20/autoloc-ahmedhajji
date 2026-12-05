package tn.esprit.autoloc.Web.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.Services.IEquipmentService;
import tn.esprit.autoloc.domain.Equipement;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("Equipments")
@Tag(name = "EquipmentController", description = "Gestion des equipements")
public class EquipmentController {
    private final IEquipmentService equipmentService;

    @PostMapping("add")
    @Operation(summary = "Ajouter un equipement")
    public Equipement createEquipment(@RequestBody Equipement equipment) {
        return equipmentService.addEquipment(equipment);
    }

    @GetMapping("get/{id}")
    @Operation(summary = "Recuperer un equipement par son ID")
    public Equipement getEquipmentById(@PathVariable("id") Long id) {
        return equipmentService.getEquipmentById(id);
    }

    @GetMapping("getAll")
    @Operation(summary = "Recuperer tous les equipements")
    public List<Equipement> getAllEquipments() {
        return equipmentService.getAllEquipments();
    }

    @PutMapping("update")
    @Operation(summary = "Mettre a jour un equipement")
    public Equipement updateEquipment(@RequestBody Equipement equipment) {
        return equipmentService.updateEquipment(equipment);
    }

    @DeleteMapping("delete/{id}")
    @Operation(summary = "Supprimer un equipement")
    public void deleteEquipment(@PathVariable("id") Long id) {
        equipmentService.deleteEquipment(id);
    }
}
