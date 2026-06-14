package com.example.collectealimentaire.model;

import com.example.collectealimentaire.enums.TypeDonateur;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "donateur")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)  // FIX #1 (suite)
public class Donateur extends Utilisateur {

    @Enumerated(EnumType.STRING)
    @Column(name = "donateur_type", length = 50)
    private TypeDonateur typeDonateur;

    @OneToMany(mappedBy = "donateur", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Don> dons = new ArrayList<>(); // FIX #2: initialisation pour éviter NPE

    // FIX #4: La FK association_id est déclarée en Donateur mais n'existait pas en DB sans cette annotation
    // La relation est optionnelle (un donateur peut être indépendant)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "association_id")
    @JsonIgnore  // FIX #5: évite boucle JSON Donateur → Association → Donateur
    private Association association;

    public Don publierDon(Don don) {
        don.setDonateur(this);
        return don;
    }

    public void modifierDon(Don don, String typeAliment, double quantiteKg, String description) {
        don.setTypeAliment(typeAliment);
        don.setQuantiteKg(quantiteKg);
        don.setDescription(description);
    }

    public void annulerDon(Don don) {
        don.setStatut(com.example.collectealimentaire.enums.StatutDon.ANNULE);
    }

    public List<Don> consulterHistorique(List<Don> dons) {
        return dons;
    }
}
