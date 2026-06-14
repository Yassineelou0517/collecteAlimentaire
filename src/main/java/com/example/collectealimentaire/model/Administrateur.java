package com.example.collectealimentaire.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;

@Entity
@Table(name = "administrateur")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)  // FIX #1 (suite): propagation correcte de equals/hashCode
public class Administrateur extends Utilisateur {

    @Column(name = "administrateur_niveau_acces")
    private Integer niveauAcces;

    public void validerCompte(Utilisateur u) {
        u.setStatutCompte(com.example.collectealimentaire.enums.StatutCompte.VALIDE);
    }

    public void refuserCompte(Utilisateur u) {
        u.setStatutCompte(com.example.collectealimentaire.enums.StatutCompte.REFUSE);
    }

    public void suspendreCompte(Utilisateur u) {
        u.setStatutCompte(com.example.collectealimentaire.enums.StatutCompte.SUSPENDU);
    }

    public Rapport genererRapport(Rapport rapport) {
        rapport.setDateGeneration(new java.util.Date());
        return rapport;
    }
}
