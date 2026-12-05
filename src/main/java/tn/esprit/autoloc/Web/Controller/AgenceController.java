package tn.esprit.autoloc.Web.Controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.Services.IAgenceServices;
import tn.esprit.autoloc.domain.Agence;

@Tag(name = "AgenceController", description = "Gestion des agences")
@RestController
@RequiredArgsConstructor
@RequestMapping("Agences")
public class AgenceController {
    private final IAgenceServices agenceServices;

    @Operation(summary = "Ajouter une agence", description = "Cette méthode permet d'ajouter une agence")
    @PostMapping("add")
    public Agence createAgence(@RequestBody Agence agence) {
        return agenceServices.addAgence(agence);
    }
}
