package tn.esprit.autoloc.Services.Impls;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.logging.Log;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tn.esprit.autoloc.Web.dto.*;
import tn.esprit.autoloc.domain.StatutVehicule;
import java.time.LocalDate;
import tn.esprit.autoloc.Web.mapper.VehiculeMapper;
import tn.esprit.autoloc.Web.exception.ResourceNotFoundException;
import tn.esprit.autoloc.Web.exception.DuplicateImmatriculationException;
import tn.esprit.autoloc.Repository.IVehiculeRepository;
import tn.esprit.autoloc.Services.IVehiculeServices;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.Repository.IAgenceRepository;
import tn.esprit.autoloc.Services.IEquipmentService;
import tn.esprit.autoloc.domain.Equipement;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class VehiculeServices implements IVehiculeServices {

    private final IVehiculeRepository iVehiculeRepository;
    private final IAgenceRepository iAgenceRepository;
    private final IEquipmentService equipmentService;
    private final VehiculeMapper vehiculeMapper;
    @Override
    public Vehicule addVehicule(Vehicule vehicule) {
        return iVehiculeRepository.save(vehicule);
    }

    @Override
    @Transactional
    public Vehicule updateVehicule(Vehicule vehicule) {
        if (vehicule.getIdVehicule() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "idVehicule is required for update");
        }
        Vehicule existingVehicule = iVehiculeRepository.findById(vehicule.getIdVehicule())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Vehicule not found with id " + vehicule.getIdVehicule()));

        existingVehicule.setImmatriculation(vehicule.getImmatriculation());
        existingVehicule.setMarque(vehicule.getMarque());
        existingVehicule.setModele(vehicule.getModele());
        existingVehicule.setCategorie(vehicule.getCategorie());
        existingVehicule.setTarifJournalier(vehicule.getTarifJournalier());
        existingVehicule.setStatut(vehicule.getStatut());
        if (vehicule.getAgence() != null) {
            existingVehicule.setAgence(vehicule.getAgence());
        }
        if (vehicule.getEquipements() != null) {
            existingVehicule.setEquipements(vehicule.getEquipements());
        }
        return iVehiculeRepository.save(existingVehicule);
    }

    @Override
    public void deleteVehicule(Long id) {
        iVehiculeRepository.deleteById(id);
    }

    @Override
    public Vehicule getVehiculeById(Long id) {
        return iVehiculeRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Vehicule not found with "));
    }

    @Override
    public List<Vehicule> getAllVehicules() {
        return iVehiculeRepository.findAll();
    }

    @Override
    public Vehicule assignVehiculeToAgence(Long vehiculeId, Long agenceId) {
        if (agenceId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "agenceId is required");
        }
        Vehicule vehicule = getVehiculeById(vehiculeId);
        Agence agence = iAgenceRepository.findById(agenceId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Agence not found with id " + agenceId));
        vehicule.setAgence(agence);
        return iVehiculeRepository.save(vehicule);
    }

    @Override
    @Transactional
    public Vehicule assignVehiculeToEquipement(Long vehiculeId, Long equipementId) {
        if (vehiculeId == null || vehiculeId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A positive vehiculeId is required");
        }
        Vehicule vehicule = iVehiculeRepository.findById(vehiculeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Vehicule not found with id " + vehiculeId));
        Equipement equipment = equipmentService.getEquipmentById(equipementId);
        if (vehicule.getEquipements() == null) {
            vehicule.setEquipements(new java.util.ArrayList<>());
        }
        boolean alreadyAssigned = vehicule.getEquipements().stream()
                .anyMatch(item -> equipment.getIdEquipement().equals(item.getIdEquipement()));
        if (!alreadyAssigned) {
            vehicule.getEquipements().add(equipment);
        }
        return iVehiculeRepository.save(vehicule);
    }
    @Override
    public Vehicule unassignVehiculeToAgence(Long vehiculeId, Long agenceId) {
        if (vehiculeId == null || vehiculeId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A positive vehiculeId is required");
        }
        Vehicule vehicule = iVehiculeRepository.findById(vehiculeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Vehicule not found with id " + vehiculeId));
        if (vehicule.getAgence() != null && vehicule.getAgence().getIdAgence().equals(agenceId)) {
            vehicule.setAgence(null);
            return iVehiculeRepository.save(vehicule);
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vehicule is not assigned to the specified agence");
        }
    }
    @Override
    public Vehicule unassignVehiculeToEquipement(Long vehiculeId, Long equipementId) {
        if (vehiculeId == null || vehiculeId <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A positive vehiculeId is required");
        }
        Vehicule vehicule = iVehiculeRepository.findById(vehiculeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Vehicule not found with id " + vehiculeId));
        Equipement equipment = equipmentService.getEquipmentById(equipementId);
        if (vehicule.getEquipements() != null && vehicule.getEquipements().removeIf(item -> item.getIdEquipement().equals(equipment.getIdEquipement()))) {
            return iVehiculeRepository.save(vehicule);
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Vehicule is not assigned to the specified equipement");
        }
    }
    @Override
    public List<Vehicule> afficherVehiculesParCategorie(CategorieVehicule categorieVehicule) {
        return iVehiculeRepository.findByCategorie(categorieVehicule);
    }

    @Override
    public List<Vehicule> afficherVehiculesParCategorieEtTarif(CategorieVehicule categorie, BigDecimal min, BigDecimal max) {
        if (min.compareTo(max) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Le tarif minimum dépasse le tarif maximum");
        }
        return iVehiculeRepository.findByCategorieAndTarifJournalierBetween(categorie, min, max);
    }
    @Scheduled(fixedRate = 60000) // Exécuter toutes les 60 secondes
    @Override
    public void alert() {
        log.info("Alert");
    }

    @Override
    @Transactional(readOnly = true)
    public VehiculeResponseDTO findById(Long id) {
        Vehicule vehicule = iVehiculeRepository.findByIdAvecEquipements(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable : " + id));
        return vehiculeMapper.toDto(vehicule);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findAll() {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findAll());
    }

    @Override
    @Transactional
    public VehiculeResponseDTO create(VehiculeRequestDTO dto) {
        if (iVehiculeRepository.existsByImmatriculation(dto.immatriculation())) {
            throw new DuplicateImmatriculationException(dto.immatriculation());
        }
        Vehicule vehicule = vehiculeMapper.toEntity(dto);
        Agence agence = iAgenceRepository.findById(dto.agenceId())
                .orElseThrow(() -> new ResourceNotFoundException("Agence introuvable : " + dto.agenceId()));
        vehicule.setAgence(agence);
        if (agence.getVehicules() == null) {
            agence.setVehicules(new java.util.ArrayList<>());
        }
        agence.getVehicules().add(vehicule);
        return vehiculeMapper.toDto(iVehiculeRepository.save(vehicule));
    }
    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByMarque(String marque) {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findByMarque(marque));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByCategorieAndStatut(CategorieVehicule categorie, StatutVehicule statut) {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findByCategorieAndStatut(categorie, statut));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByTarifJournalierBetweenOrderByTarifJournalierAsc(BigDecimal min, BigDecimal max) {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findByTarifJournalierBetweenOrderByTarifJournalierAsc(min, max));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByModeleContainingIgnoreCase(String keyword) {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findByModeleContainingIgnoreCase(keyword));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByCategorieIn(List<CategorieVehicule> categories) {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findByCategorieIn(categories));
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByImmatriculation(String immatriculation) {
        return iVehiculeRepository.existsByImmatriculation(immatriculation);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByStatut(StatutVehicule statut) {
        return iVehiculeRepository.countByStatut(statut);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findTop3ByOrderByTarifJournalierAsc() {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findTop3ByOrderByTarifJournalierAsc());
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByAgence_IdAgence(Long agenceId) {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findByAgence_IdAgence(agenceId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByAgenceIsNull() {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findByAgenceIsNull());
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByVilleAgence(String ville) {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findByVilleAgence(ville));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findByEquipement(String libelle) {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findByEquipement(libelle));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findAvecAuMoinsNEquipements(long n) {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findAvecAuMoinsNEquipements(n));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findReservesParClient(Long clientId) {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findReservesParClient(clientId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findJamaisReserves() {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findJamaisReserves());
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeResumeDTO> findEnMaintenanceLe(LocalDate date) {
        return vehiculeMapper.toResumeDtoList(iVehiculeRepository.findEnMaintenanceLe(date));
    }

    @Override
    @Transactional(readOnly = true)
    public List<NbVehiculesAgenceDTO> compterParAgence() {
        return iVehiculeRepository.compterParAgence();
    }
}
