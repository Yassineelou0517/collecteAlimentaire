package com.example.collectealimentaire.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.Date;

@Entity
@Table(name = "besoin")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Besoin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "besoin_id")
    private Integer idBesoin;

    @Column(name = "besoin_type_aliment", nullable = false)
    private String typeAliment;

    @Column(name = "besoin_quantite_kg", nullable = false)
    private Double quantiteSouhaiteeKg;

    // FIX #16: Valeur par défaut 1 pour éviter NPE dans prioriser() (multiplication par null)
    @Column(name = "besoin_urgence")
    private Integer urgence = 1;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "besoin_date_declaration")
    private Date dateDeclaration;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "beneficiaire_id", nullable = false)
    @JsonIgnoreProperties({"besoins", "aides", "association", "motDePasse"})
    private Beneficiaire beneficiaire;

    public void ajouter() {
        this.dateDeclaration = new Date();
    }

    public int prioriser() {
        // FIX #16: protection NPE sur urgence et quantiteSouhaiteeKg
        int urgenceVal = (this.urgence != null ? this.urgence : 1);
        double qteVal  = (this.quantiteSouhaiteeKg != null ? this.quantiteSouhaiteeKg : 0.0);
        this.urgence = (int) (qteVal * urgenceVal);
        return this.urgence;
    }
}
