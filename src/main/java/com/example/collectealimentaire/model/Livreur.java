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
@Table(name = "livreur")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)  // FIX #1 (suite)
public class Livreur extends Utilisateur {

    @Column(name = "livreur_type_vehicule")
    private String typeVehicule;

    @Column(name = "livreur_disponible")
    private Boolean disponible;

    @Column(name = "livreur_capacite_kg")
    private Double capaciteKg;

    @Column(name = "livreur_position_actuelle")
    private String positionActuelle;

    // FIX #7: Valeur par défaut 0 pour éviter NullPointerException lors du chargeTravail++
    @Column(name = "livreur_charge_travail")
    private Integer chargeTravail = 0;

    @OneToMany(mappedBy = "livreur", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Collecte> missions = new ArrayList<>(); // FIX #2: initialisation

    public List<Collecte> consulterMission(List<Collecte> collectes) {
        return collectes;
    }

    public void accepterMission(Collecte collecte) {
        collecte.setStatut(com.example.collectealimentaire.enums.StatutCollecte.ASSIGNEE);
        collecte.setLivreur(this);  // FIX #8: lier le livreur à la collecte (manquait dans la version originale)
        this.disponible = false;
        // FIX #7: protection NPE sur chargeTravail
        this.chargeTravail = (this.chargeTravail == null ? 0 : this.chargeTravail) + 1;
    }

    public void mettreAJourPosition(String nouvellePosition) {
        this.positionActuelle = nouvellePosition;
    }

    public void confirmerLivraison(Collecte collecte) {
        collecte.setStatut(com.example.collectealimentaire.enums.StatutCollecte.TERMINEE);
        this.disponible = true;
        // FIX #7: protection NPE
        this.chargeTravail = Math.max(0, (this.chargeTravail == null ? 0 : this.chargeTravail) - 1);
    }
}
