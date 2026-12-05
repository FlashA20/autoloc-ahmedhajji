package tn.esprit.autoloc.Services.Impls;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.autoloc.Repository.IEquipmentRepository;
import tn.esprit.autoloc.Services.IEquipmentService;
import tn.esprit.autoloc.domain.Equipement;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EquipmentService implements IEquipmentService {
    private final IEquipmentRepository equipmentRepository;

    @Override
    @Transactional
    public Equipement addEquipment(Equipement equipment) {
        validateEquipment(equipment);
        if (equipment.getIdEquipement() != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "idEquipement must be omitted when creating equipment");
        }
        if (equipmentRepository.existsByLibelle(equipment.getLibelle())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Equipment already exists with this libelle");
        }
        return equipmentRepository.save(equipment);
    }

    @Override
    @Transactional
    public Equipement updateEquipment(Equipement equipment) {
        validateEquipment(equipment);
        Equipement existing = getEquipmentById(equipment.getIdEquipement());
        if (equipmentRepository.existsByLibelleAndIdEquipementNot(equipment.getLibelle(), existing.getIdEquipement())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Equipment already exists with this libelle");
        }
        existing.setLibelle(equipment.getLibelle());
        return equipmentRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteEquipment(Long id) {
        Equipement equipment = getEquipmentById(id);
        if (equipment.getVehicules() != null && !equipment.getVehicules().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Equipment is assigned to a vehicle");
        }
        equipmentRepository.delete(equipment);
    }

    @Override
    public Equipement getEquipmentById(Long id) {
        if (id == null || id <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A positive idEquipement is required");
        }
        return equipmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Equipment not found with id " + id));
    }

    @Override
    public List<Equipement> getAllEquipments() {
        return equipmentRepository.findAll();
    }

    private void validateEquipment(Equipement equipment) {
        if (equipment == null || equipment.getLibelle() == null
                || equipment.getLibelle().isBlank() || equipment.getLibelle().length() > 80) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "libelle is required and must not exceed 80 characters");
        }
    }
}
