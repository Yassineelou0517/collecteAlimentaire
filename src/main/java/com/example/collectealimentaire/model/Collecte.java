package com.example.collectealimentaire.model;

import com.example.collectealimentaire.enums.StatutCollecte;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.Date;

@Entity
@Table(name = "collecte")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Collecte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "collecte_id")
    private Integer idCollecte;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "collecte_date_prevue")
    private Date datePrevue;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "collecte_date_reelle")
    private Date dateReelle;

    @Column(name = "collecte_itineraire")
    private String itineraire;

    @Column(name = "collecte_distance_km")
    private Double distanceKm;

    @Enumerated(EnumType.STRING)
    @Column(name = "collecte_statut", length = 50)
    private StatutCollecte statut;

    // nullable = true : les missions de livraison créées par DistributionService.livrer()
    // n'ont pas forcément de don lié (distributions manuelles depuis stock)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "don_id", nullable = true)
    @JsonIgnoreProperties({"donateur", "motDePasse"})
    private Don don;

    // FIX #11: Ajout de @JsonIgnoreProperties pour éviter boucle Collecte → Livreur → missions → Collecte
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "livreur_id")
    @JsonIgnoreProperties({"missions", "motDePasse"})
    private Livreur livreur;

    public void planifier() {
        this.statut = StatutCollecte.PLANIFIEE;
    }

    public void affecterLivreur(Livreur livreur) {
        this.livreur = livreur;
        this.statut = StatutCollecte.ASSIGNEE;
    }

    public void demarrer() {
        if (this.statut == StatutCollecte.TERMINEE) {
            throw new RuntimeException("Cette mission est déjà terminée.");
        }
        this.statut = StatutCollecte.EN_COURS;
        this.dateReelle = new Date();
    }

    public void terminer() {
        if (this.statut != StatutCollecte.EN_COURS) {
            throw new RuntimeException("La collecte doit être en cours pour être terminée.");
        }
        this.statut = StatutCollecte.TERMINEE;
        this.dateReelle = new Date();
    }
}
