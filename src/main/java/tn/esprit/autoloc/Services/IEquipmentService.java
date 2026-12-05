package tn.esprit.autoloc.Services;

import tn.esprit.autoloc.domain.Equipement;
import java.util.List;

public interface IEquipmentService {
    Equipement addEquipment(Equipement equipment);
    Equipement updateEquipment(Equipement equipment);
    void deleteEquipment(Long id);
    Equipement getEquipmentById(Long id);
    List<Equipement> getAllEquipments();
}
