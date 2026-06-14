package com.example.collectealimentaire.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.Date;

@Entity
@Table(name = "rapport")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Rapport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "rapport_id")
    private Integer idRapport;

    @Column(name = "rapport_type", length = 50)
    private String typeRapport;

    @Column(name = "rapport_contenu", columnDefinition = "TEXT")
    private String contenu;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "rapport_date_generation")
    private Date dateGeneration;

    @Temporal(TemporalType.DATE)
    @Column(name = "rapport_periode_debut")
    private Date periodeDebut;

    @Temporal(TemporalType.DATE)
    @Column(name = "rapport_periode_fin")
    private Date periodeFin;

    // FIX #19: @JsonIgnoreProperties pour éviter la boucle Rapport → Administrateur (Utilisateur) → ...
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "administrateur_id", nullable = false)
    @JsonIgnoreProperties({"motDePasse"})
    private Administrateur administrateur;

    public void genererPDF() {
        this.dateGeneration = new Date();
        this.typeRapport = "PDF";
    }

    public void exporterExcel() {
        this.dateGeneration = new Date();
        this.typeRapport = "EXCEL";
    }
}
