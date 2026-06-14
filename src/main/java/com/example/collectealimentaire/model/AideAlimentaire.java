package com.example.collectealimentaire.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.Date;

@Entity
@Table(name = "aide_alimentaire")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AideAlimentaire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "aide_id")
    private Integer idAide;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "aide_date_livraison")
    private Date dateLivraison;

    @Column(name = "aide_quantite_livree_kg")
    private Double quantiteLivreeKg;

    @Column(name = "aide_confirmation_reception")
    private Boolean confirmationReception = false;

    // FIX #17: @JsonIgnoreProperties pour éviter boucle AideAlimentaire → Distribution → beneficiaires → aides
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "distribution_id", nullable = false)
    @JsonIgnoreProperties({"beneficiaires", "collecte", "association"})
    private Distribution distribution;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "beneficiaire_id", nullable = false)
    @JsonIgnoreProperties({"besoins", "aides", "association", "motDePasse"})
    private Beneficiaire beneficiaire;

    public void confirmerReception() {
        this.confirmationReception = true;
        this.dateLivraison = new Date();
    }
}
