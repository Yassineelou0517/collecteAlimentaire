package com.example.collectealimentaire.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.Date;

@Entity
@Table(name = "notification")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "notification_id")
    private Integer idNotification;

    @Column(name = "notification_message", nullable = false)
    private String message;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "notification_date_envoi")
    private Date dateEnvoi;

    @Column(name = "notification_lue")
    private Boolean lue = false; // FIX: valeur par défaut explicite

    @Column(name = "notification_type", length = 50)
    private String typeNotif;

    // FIX #18: Ajout de @JsonIgnoreProperties pour éviter boucle JSON
    // Notification → Utilisateur (polymorphique) → potentiellement des collections
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destinataire_id", nullable = false)
    @JsonIgnoreProperties({"motDePasse", "besoins", "dons", "missions", "beneficiaires", "stocks"})
    private Utilisateur destinataire;

    public void envoyer() {
        this.dateEnvoi = new Date();
        this.lue = false;
    }

    public void marquerCommeLue() {
        this.lue = true;
    }
}
