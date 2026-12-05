package tn.esprit.autoloc.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.autoloc.domain.Equipement;

public interface IEquipmentRepository extends JpaRepository<Equipement, Long> {
    boolean existsByLibelle(String libelle);
    boolean existsByLibelleAndIdEquipementNot(String libelle, Long idEquipement);
}
