package com.example.collectealimentaire.model;

import com.example.collectealimentaire.enums.StatutDon;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.Date;

@Entity
@Table(name = "don")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Don {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "don_id")
    private Integer idDon;

    @Column(name = "don_type_aliment", nullable = false)
    private String typeAliment;

    @Column(name = "don_description")
    private String description;

    @Column(name = "don_quantite_kg", nullable = false)
    private Double quantiteKg;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "don_date_publication")
    private Date datePublication;

    @Temporal(TemporalType.DATE)
    @Column(name = "don_date_expiration", nullable = false)
    private Date dateExpiration;

    @Column(name = "don_localisation")
    private String localisation;

    // AMÉLIORATION GÉOLOCALISATION — Coordonnées GPS du point de collecte
    // Remplies automatiquement quand le donateur utilise le bouton 📍
    // Migration SQL :
    //   ALTER TABLE don ADD COLUMN don_latitude DOUBLE NULL;
    //   ALTER TABLE don ADD COLUMN don_longitude DOUBLE NULL;
    @Column(name = "don_latitude")
    private Double latitude;

    @Column(name = "don_longitude")
    private Double longitude;

    @Column(name = "don_photo", columnDefinition = "LONGTEXT")
    private String photo;

    @Enumerated(EnumType.STRING)
    @Column(name = "don_statut", length = 50)
    private StatutDon statut;

    @Column(name = "don_score_urgence")
    private Integer scoreUrgence;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "donateur_id", nullable = false)
    @JsonIgnoreProperties({"dons", "association", "motDePasse"})
    private Donateur donateur;

    public boolean verifierExpiration() {
        return new Date().after(this.dateExpiration);
    }

    public void changerStatut(StatutDon nouveauStatut) {
        this.statut = nouveauStatut;
    }

    public int calculerUrgence() {
        if (this.dateExpiration == null) {
            this.scoreUrgence = 0;
            return 0;
        }
        long diff = this.dateExpiration.getTime() - new Date().getTime();
        long joursRestants = diff / (1000 * 60 * 60 * 24);

        if (joursRestants <= 1)       this.scoreUrgence = 100;
        else if (joursRestants <= 3)  this.scoreUrgence = 75;
        else if (joursRestants <= 7)  this.scoreUrgence = 50;
        else                          this.scoreUrgence = 25;

        return this.scoreUrgence;
    }
}