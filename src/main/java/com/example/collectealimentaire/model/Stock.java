package com.example.collectealimentaire.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.Date;

@Entity
@Table(name = "stock")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "stock_id")
    private Integer idStock;

    @Column(name = "stock_type_aliment", nullable = false)
    private String typeAliment;

    // FIX #14: Valeur par défaut 0.0 pour éviter NPE lors de mettreAJour()
    @Column(name = "stock_quantite_disponible_kg")
    private Double quantiteDisponibleKg = 0.0;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "stock_date_maj")
    private Date dateMAJ;

    @Column(name = "stock_seuil_alerte")
    private Double seuilAlerte;

    // FIX #15: idCollecte était une colonne "fantôme" sans relation JPA déclarée.
    // Remplacé par une vraie relation @ManyToOne vers Collecte (nullable car le stock
    // peut exister sans collecte associée - ex. stock initial manuel).
    // Si vous préférez garder juste l'ID entier, commentez le @ManyToOne et décommentez le @Column.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "collecte_id", nullable = true)
    @JsonIgnoreProperties({"don", "livreur"})
    private Collecte collecte;

    // -- Méthode de compatibilité pour le service existant qui utilise setIdCollecte(Integer) --
    // Permet de ne pas modifier DonService.confirmerReception() en profondeur.
    public void setIdCollecte(Integer idCollecte) {
        // No-op si null, sinon crée une Collecte fantôme avec juste l'ID pour la FK
        if (idCollecte != null) {
            Collecte c = new Collecte();
            c.setIdCollecte(idCollecte);
            this.collecte = c;
        } else {
            this.collecte = null;
        }
    }

    public Integer getIdCollecte() {
        return collecte != null ? collecte.getIdCollecte() : null;
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "association_id", nullable = false)
    @JsonIgnoreProperties({"beneficiaires", "stocks", "donateurs"})
    private Association association;

    public void mettreAJour(double quantite) {
        // FIX #14: protection NPE
        if (this.quantiteDisponibleKg == null) this.quantiteDisponibleKg = 0.0;
        this.quantiteDisponibleKg += quantite;
        this.dateMAJ = new Date();
    }

    public boolean verifierSeuil() {
        // FIX #14: protection NPE
        if (this.quantiteDisponibleKg == null || this.seuilAlerte == null) return false;
        return this.quantiteDisponibleKg <= this.seuilAlerte;
    }

    public double getQuantite() {
        return this.quantiteDisponibleKg != null ? this.quantiteDisponibleKg : 0.0;
    }
}
