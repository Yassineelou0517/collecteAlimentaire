package com.example.collectealimentaire.model;

import com.example.collectealimentaire.enums.StatutDistribution;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "distribution")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Distribution {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "distribution_id")
    private Integer idDistribution;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "distribution_date")
    private Date dateDistribution;

    @Column(name = "distribution_quantite_kg")
    private Double quantiteDistribueeKg;

    @Enumerated(EnumType.STRING)
    @Column(name = "distribution_statut", length = 50)
    private StatutDistribution statut;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "association_id", nullable = false)
    @JsonIgnoreProperties({"beneficiaires", "stocks", "donateurs"})
    private Association association;

    // FIX #12: nullable = true est explicite et correct (une distribution peut ne pas avoir de collecte directe)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "collecte_id", nullable = true)
    @JsonIgnoreProperties({"don", "livreur"})
    private Collecte collecte;

    // FIX #13: Initialisation de la liste pour éviter NPE dans ajouterBeneficiaires()
    @ManyToMany
    @JoinTable(
            name = "distribution_beneficiaire",
            joinColumns = @JoinColumn(name = "distribution_id"),
            inverseJoinColumns = @JoinColumn(name = "beneficiaire_id")
    )
    @JsonIgnoreProperties({"besoins", "aides", "association"})
    private List<Beneficiaire> beneficiaires = new ArrayList<>();

    public void livrer() {
        if (this.statut != StatutDistribution.PREPAREE) {
            throw new RuntimeException("La distribution doit être préparée avant d'être livrée.");
        }
        this.statut = StatutDistribution.EN_COURS;
    }

    /** Livreur marque la livraison comme effectuée : EN_COURS → LIVREE */
    public void marquerLivre() {
        if (this.statut != StatutDistribution.EN_COURS) {
            throw new RuntimeException("La distribution doit être EN_COURS pour être marquée livrée.");
        }
        this.statut = StatutDistribution.LIVREE;
    }

    public void confirmer() {
        if (this.statut != StatutDistribution.EN_COURS &&
                this.statut != StatutDistribution.LIVREE) {
            throw new RuntimeException("La distribution doit être en cours ou livrée pour être confirmée.");
        }
        this.statut = StatutDistribution.CONFIRMEE;
    }
}
