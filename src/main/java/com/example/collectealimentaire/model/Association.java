package com.example.collectealimentaire.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "association")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)  // FIX #1 (suite)
public class Association extends Utilisateur {

    @Column(name = "association_nom", nullable = false)
    private String nomAssociation;

    @Column(name = "association_zone_action")
    private String zoneAction;

    @Column(name = "association_capacite_stockage_kg")
    private Double capaciteStockageKg;

    @OneToMany(mappedBy = "association", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Beneficiaire> beneficiaires = new ArrayList<>(); // FIX #2: initialisation pour éviter NPE

    @OneToMany(mappedBy = "association", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Stock> stocks = new ArrayList<>(); // FIX #2: initialisation pour éviter NPE

    // FIX #3: Ajout de la relation inverse des donateurs rattachés (cohérence avec Donateur.association)
    @OneToMany(mappedBy = "association")
    @JsonIgnore
    private List<Donateur> donateurs = new ArrayList<>();

    public void validerReceptionDon(Don don) {
        don.setStatut(com.example.collectealimentaire.enums.StatutDon.RECU);
    }

    public List<Beneficiaire> gererBeneficiaires() {
        return this.beneficiaires;
    }

    public void planifierDistribution(Distribution distribution) {
        distribution.setStatut(com.example.collectealimentaire.enums.StatutDistribution.PREPAREE);
    }

    public List<Stock> consulterStock() {
        return this.stocks;
    }

    public void confirmerDistribution(Distribution distribution) {
        distribution.setStatut(com.example.collectealimentaire.enums.StatutDistribution.CONFIRMEE);
    }
}
