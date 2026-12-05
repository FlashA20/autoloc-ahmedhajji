package tn.esprit.autoloc.Services;

import tn.esprit.autoloc.domain.Agence;

import java.util.List;

public interface IAgenceServices {
    Agence addAgence(Agence agence);
    Agence updateAgence(Agence agence);
    void deleteAgence(Long id);
    Agence getAgenceById(Long id);
    List<Agence> getAllAgences();
}
