package com.example.collectealimentaire.service;

import com.example.collectealimentaire.model.Notification;
import com.example.collectealimentaire.model.Utilisateur;
import com.example.collectealimentaire.repository.NotificationRepository;
import com.example.collectealimentaire.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    // ─────────────────────────────────────────────
    //  ENVOYER UNE NOTIFICATION
    // ─────────────────────────────────────────────
    public Notification envoyer(int idDestinataire, String message, String typeNotif) {
        Utilisateur destinataire = utilisateurRepository.findById(idDestinataire)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec id : " + idDestinataire));

        Notification notification = new Notification();
        notification.setDestinataire(destinataire);
        notification.setMessage(message);
        notification.setTypeNotif(typeNotif);
        notification.envoyer();

        return notificationRepository.save(notification);
    }

    // ─────────────────────────────────────────────
    //  ENVOYER À PLUSIEURS DESTINATAIRES
    // ─────────────────────────────────────────────
    public void envoyerAilleurs(List<Integer> idsDestinataires, String message, String typeNotif) {
        for (int id : idsDestinataires) {
            try {
                envoyer(id, message, typeNotif);
            } catch (Exception e) {
                System.err.println("Erreur envoi notification à " + id + " : " + e.getMessage());
            }
        }
    }

    // ─────────────────────────────────────────────
    //  ENVOYER À TOUS LES UTILISATEURS
    // ─────────────────────────────────────────────
    public void envoyerATous(String message, String typeNotif) {
        List<Utilisateur> tous = utilisateurRepository.findAll();
        for (Utilisateur u : tous) {
            try {
                envoyer(u.getIdUtilisateur(), message, typeNotif);
            } catch (Exception e) {
                System.err.println("Erreur envoi notification à " + u.getIdUtilisateur() + " : " + e.getMessage());
            }
        }
    }

    // ─────────────────────────────────────────────
    //  MARQUER COMME LUE
    // ─────────────────────────────────────────────
    public Notification marquerCommeLue(int idNotification) {
        Notification notification = recupererParId(idNotification);
        notification.marquerCommeLue();
        return notificationRepository.save(notification);
    }

    // ─────────────────────────────────────────────
    //  MARQUER TOUTES COMME LUES
    // ─────────────────────────────────────────────
    public void marquerToutesCommeLues(int idDestinataire) {
        List<Notification> notifications = notificationRepository
                .findByDestinataire_IdUtilisateurAndLue(idDestinataire, false);
        for (Notification n : notifications) {
            n.marquerCommeLue();
            notificationRepository.save(n);
        }
    }

    // ─────────────────────────────────────────────
    //  RÉCUPÉRER PAR ID
    // ─────────────────────────────────────────────
    public Notification recupererParId(int id) {
        return notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification non trouvée avec id : " + id));
    }

    // ─────────────────────────────────────────────
    //  RÉCUPÉRER PAR DESTINATAIRE
    // ─────────────────────────────────────────────
    public List<Notification> recupererParDestinataire(int idDestinataire) {
        return notificationRepository.findByDestinataire_IdUtilisateur(idDestinataire);
    }

    // ─────────────────────────────────────────────
    //  RÉCUPÉRER NON LUES
    // ─────────────────────────────────────────────
    public List<Notification> recupererNonLues(int idDestinataire) {
        return notificationRepository.findByDestinataire_IdUtilisateurAndLue(idDestinataire, false);
    }

    // ─────────────────────────────────────────────
    //  RÉCUPÉRER PAR TYPE
    // ─────────────────────────────────────────────
    public List<Notification> recupererParType(String typeNotif) {
        return notificationRepository.findByTypeNotif(typeNotif);
    }

    // ─────────────────────────────────────────────
    //  TOUTES LES NOTIFICATIONS
    // ─────────────────────────────────────────────
    public List<Notification> recupererToutes() {
        return notificationRepository.findAll();
    }

    // ─────────────────────────────────────────────
    //  SUPPRIMER
    // ─────────────────────────────────────────────
    public void supprimer(int id) {
        notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification non trouvée avec id : " + id));
        notificationRepository.deleteById(id);
    }
}