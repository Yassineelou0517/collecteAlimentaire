package com.example.collectealimentaire.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.Date;

@Entity
@Table(name = "attribution_don")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttributionDon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "attribution_id")
    private Integer idAttribution;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "attribution_date")
    private Date dateAttribution;

    @Column(name = "attribution_quantite_kg")
    private Double quantiteAttribueeKg;

    @Column(name = "attribution_priorite")
    private Integer priorite;

    // FIX #9 (suite): @JsonIgnoreProperties pour couper la boucle Don → Donateur → Don
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "don_id", nullable = false)
    @JsonIgnoreProperties({"donateur", "motDePasse"})
    private Don don;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "association_id", nullable = false)
    @JsonIgnoreProperties({"beneficiaires", "stocks", "donateurs"})
    private Association association;

    public void attribuerDon() {
        this.dateAttribution = new Date();
        if (this.don != null) {
            this.don.setStatut(com.example.collectealimentaire.enums.StatutDon.ATTRIBUE);
        }
    }
}
