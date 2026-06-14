package com.example.collectealimentaire.model;

import com.example.collectealimentaire.enums.StatutCompte;
import com.example.collectealimentaire.enums.TypeUtilisateur;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;

import java.util.Date;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "typeUtilisateur",
        visible = true
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = Donateur.class,       name = "DONATEUR"),
        @JsonSubTypes.Type(value = Livreur.class,        name = "LIVREUR"),
        @JsonSubTypes.Type(value = Beneficiaire.class,   name = "BENEFICIAIRE"),
        @JsonSubTypes.Type(value = Association.class,    name = "ASSOCIATION"),
        @JsonSubTypes.Type(value = Administrateur.class, name = "ADMINISTRATEUR")
})
@Entity
@Table(name = "utilisateur")
@Inheritance(strategy = InheritanceType.JOINED)
@Data
@NoArgsConstructor
@AllArgsConstructor
// FIX #1: Évite la boucle infinie de Lombok dans les hiérarchies d'héritage.
// Sans cela, equals()/hashCode() de la sous-classe appelle celui du parent
// qui re-appelle la sous-classe → StackOverflowError.
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "utilisateur_id")
    @EqualsAndHashCode.Include  // Seul l'ID compte pour l'égalité
    protected Integer idUtilisateur;

    @Column(name = "utilisateur_nom", nullable = false)
    protected String nom;

    @Column(name = "utilisateur_prenom", nullable = false)
    protected String prenom;

    @Column(name = "utilisateur_email", unique = true, nullable = false)
    protected String email;

    @Column(name = "utilisateur_mot_de_passe", nullable = false)
    protected String motDePasse;

    @Column(name = "utilisateur_telephone")
    protected String telephone;

    @Column(name = "utilisateur_adresse")
    protected String adresse;

    @Enumerated(EnumType.STRING)
    @Column(name = "utilisateur_statut_compte", length = 50)
    protected StatutCompte statutCompte;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "utilisateur_date_creation")
    protected Date dateCreation;

    @Enumerated(EnumType.STRING)
    @Column(name = "utilisateur_type", length = 50)
    protected TypeUtilisateur typeUtilisateur;

    public void seConnecter() {}
    public void seDeconnecter() {}
    public void modifierProfil() {}
    public void changerMotDePasse() {}
}
