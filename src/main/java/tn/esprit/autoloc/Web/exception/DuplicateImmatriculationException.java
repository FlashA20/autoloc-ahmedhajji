package tn.esprit.autoloc.Web.exception;

public class DuplicateImmatriculationException extends RuntimeException {
    public DuplicateImmatriculationException(String immatriculation) {
        super("Un véhicule avec l'immatriculation " + immatriculation + " existe déjà");
    }
}
