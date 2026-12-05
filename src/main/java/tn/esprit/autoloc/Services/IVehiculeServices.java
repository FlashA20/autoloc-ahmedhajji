package tn.esprit.autoloc.Services;

import tn.esprit.autoloc.Web.dto.*;
import tn.esprit.autoloc.domain.StatutVehicule;
import java.time.LocalDate;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Vehicule;

import java.math.BigDecimal;
import java.util.List;

public interface IVehiculeServices {
    Vehicule addVehicule(Vehicule vehicule);
    Vehicule updateVehicule(Vehicule vehicule);
    void deleteVehicule(Long id);
    Vehicule getVehiculeById(Long id);
    List<Vehicule> getAllVehicules();
    Vehicule assignVehiculeToAgence(Long vehiculeId, Long agenceId);
    Vehicule assignVehiculeToEquipement(Long vehiculeId, Long equipementId);
    Vehicule unassignVehiculeToAgence(Long vehiculeId, Long agenceId);
    Vehicule unassignVehiculeToEquipement(Long vehiculeId, Long equipementId);
    List<Vehicule> afficherVehiculesParCategorie(CategorieVehicule categorie);
    List<Vehicule> afficherVehiculesParCategorieEtTarif(CategorieVehicule categorie, BigDecimal min, BigDecimal max);

    void alert();

    VehiculeResponseDTO findById(Long id);
    List<VehiculeResumeDTO> findAll();
    VehiculeResponseDTO create(VehiculeRequestDTO dto);
    List<VehiculeResumeDTO> findByMarque(String marque);

    List<VehiculeResumeDTO> findByCategorieAndStatut(CategorieVehicule categorie, StatutVehicule statut);

    List<VehiculeResumeDTO> findByTarifJournalierBetweenOrderByTarifJournalierAsc(BigDecimal min, BigDecimal max);

    List<VehiculeResumeDTO> findByModeleContainingIgnoreCase(String keyword);

    List<VehiculeResumeDTO> findByCategorieIn(List<CategorieVehicule> categories);

    boolean existsByImmatriculation(String immatriculation);

    long countByStatut(StatutVehicule statut);

    List<VehiculeResumeDTO> findTop3ByOrderByTarifJournalierAsc();

    List<VehiculeResumeDTO> findByAgence_IdAgence(Long agenceId);

    List<VehiculeResumeDTO> findByAgenceIsNull();

    List<VehiculeResumeDTO> findByVilleAgence(String ville);

    List<VehiculeResumeDTO> findByEquipement(String libelle);

    List<VehiculeResumeDTO> findAvecAuMoinsNEquipements(long n);

    List<VehiculeResumeDTO> findReservesParClient(Long clientId);

    List<VehiculeResumeDTO> findJamaisReserves();

    List<VehiculeResumeDTO> findEnMaintenanceLe(LocalDate date);

    List<NbVehiculesAgenceDTO> compterParAgence();
}
