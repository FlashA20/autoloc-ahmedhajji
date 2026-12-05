package tn.esprit.autoloc.domain;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "agence")
@Getter
@Setter
@NoArgsConstructor
public class Agence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idAgence;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, length = 150)
    private String adresse;

    @Column(nullable = false, length = 80)
    private String ville;

    @Column(nullable = false, length = 30)
    private String telephone;
    @JsonManagedReference("agence-vehicules")
    @OneToMany (mappedBy = "agence")
    List<Vehicule> vehicules;
    @JsonManagedReference("agence-employes")
    @OneToMany (mappedBy = "agence")
    List<Employe> employes;
}