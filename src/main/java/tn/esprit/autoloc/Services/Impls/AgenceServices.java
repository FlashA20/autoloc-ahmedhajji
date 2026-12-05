package tn.esprit.autoloc.Services.Impls;

import org.springframework.stereotype.Service;
import tn.esprit.autoloc.Repository.IAgenceRepository;
import tn.esprit.autoloc.Repository.IVehiculeRepository;
import tn.esprit.autoloc.Services.IAgenceServices;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Vehicule;

import java.util.List;

@Service
public class AgenceServices implements IAgenceServices {
    private final IAgenceRepository agenceRepository;
    private final IVehiculeRepository vehiculeRepository;

    public AgenceServices(IAgenceRepository agenceRepository, IVehiculeRepository vehiculeRepository) {
        this.agenceRepository = agenceRepository;
        this.vehiculeRepository = vehiculeRepository;
    }

    @Override
    public Agence addAgence(Agence agence) {
        return agenceRepository.save(agence);
    }

    @Override
    public Agence updateAgence(Agence agence) {
        return null;
    }

    @Override
    public void deleteAgence(Long id) {

    }

    @Override
    public Agence getAgenceById(Long id) {
        return null;
    }

    @Override
    public List<Agence> getAllAgences() {
        return List.of();
    }
}
