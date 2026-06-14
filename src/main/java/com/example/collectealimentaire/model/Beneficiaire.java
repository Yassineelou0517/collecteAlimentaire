package com.example.collectealimentaire.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "beneficiaire")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)  // FIX #1 (suite)
public class Beneficiaire extends Utilisateur {

    @Column(name = "beneficiaire_id_social")
    private String idSocial;

    @Column(name = "beneficiaire_nombre_personnes")
    private Integer nombrePersonnes;

    @Column(name = "beneficiaire_score_priorite")
    private Integer scorePriorite;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "association_id")
    @JsonIgnoreProperties({"beneficiaires", "stocks", "donateurs", "collectes"})
    private Association association;

    @OneToMany(mappedBy = "beneficiaire", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Besoin> besoins = new ArrayList<>(); // FIX #2: initialisation pour éviter NPE

    // FIX #6: Ajout de la relation inverse avec AideAlimentaire pour cohérence bidirectionnelle
    @OneToMany(mappedBy = "beneficiaire", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<AideAlimentaire> aides = new ArrayList<>();

    public void saisirBesoin(Besoin besoin) {
        besoin.setBeneficiaire(this);
    }

    public List<AideAlimentaire> consulterAides(List<AideAlimentaire> aides) {
        return aides;
    }

    public void confirmerReception(AideAlimentaire aide) {
        aide.confirmerReception();
    }
}
