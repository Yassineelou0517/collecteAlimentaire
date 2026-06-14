package com.example.collectealimentaire.service;

import com.example.collectealimentaire.model.Collecte;
import com.example.collectealimentaire.model.Livreur;
import com.example.collectealimentaire.repository.CollecteRepository;
import com.example.collectealimentaire.repository.LivreurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LivreurService {

    @Autowired
    private LivreurRepository livreurRepository;

    @Autowired
    private CollecteRepository collecteRepository;

    // ─────────────────────────────────────────────
    //  RÉCUPÉRER LES MISSIONS DISPONIBLES
    // ─────────────────────────────────────────────

    /**
     * Récupère toutes les collectes qui n'ont pas encore de livreur assigné.
     */
    public List<Collecte> recupererMissionsDisponibles() {
        return collecteRepository.findByLivreurIsNull();
    }

    /**
     * ✅ CORRIGÉ : Filtre les missions sans livreur par la ville du Don rattaché.
     * Cette version correspond à la méthode 'Don_Localisation' de ton Repository.
     */
    public List<Collecte> recupererMissionsParVille(String ville) {
        if (ville == null || ville.isEmpty()) {
            return recupererMissionsDisponibles();
        }
        return collecteRepository.findByLivreurIsNullAndDon_LocalisationContainingIgnoreCase(ville);
    }

    // ─────────────────────────────────────────────
    //  GESTION DES MISSIONS PERSONNELLES
    // ─────────────────────────────────────────────

    public List<Collecte> consulterMissions(int idLivreur) {
        recupererParId(idLivreur); // Vérifie que le livreur existe
        return collecteRepository.findByLivreur_IdUtilisateur(idLivreur);
    }

    @Transactional
    public Collecte accepterMission(int idLivreur, int idCollecte) {
        Livreur livreur = recupererParId(idLivreur);
        Collecte collecte = collecteRepository.findById(idCollecte)
                .orElseThrow(() -> new RuntimeException("Collecte introuvable."));

        if (collecte.getLivreur() != null) {
            throw new RuntimeException("Cette mission est déjà prise par un autre livreur.");
        }

        if (livreur.getDisponible() == null || !livreur.getDisponible()) {
            throw new RuntimeException("Vous devez être marqué comme 'Disponible' pour accepter une mission.");
        }

        // Met à jour le statut et lie le livreur (Logique métier du modèle)
        livreur.accepterMission(collecte);

        livreurRepository.save(livreur);
        return collecteRepository.save(collecte);
    }

    @Transactional
    public Collecte confirmerLivraison(int idLivreur, int idCollecte) {
        Livreur livreur = recupererParId(idLivreur);
        Collecte collecte = collecteRepository.findById(idCollecte)
                .orElseThrow(() -> new RuntimeException("Collecte introuvable."));

        // Logique métier pour terminer la collecte
        livreur.confirmerLivraison(collecte);

        livreurRepository.save(livreur);
        return collecteRepository.save(collecte);
    }

    // ─────────────────────────────────────────────
    //  GESTION DU PROFIL LIVREUR
    // ─────────────────────────────────────────────

    public List<Livreur> recupererTous() {
        return livreurRepository.findAll();
    }

    public Livreur recupererParId(int id) {
        return livreurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Livreur non trouvé."));
    }

    public List<Livreur> recupererDisponibles() {
        return livreurRepository.findByDisponible(true);
    }

    public List<Livreur> recupererParChargeTravail() {
        return livreurRepository.findAllByOrderByChargeTravailAsc();
    }

    public Livreur mettreAJourPosition(int idLivreur, String nouvellePosition) {
        Livreur l = recupererParId(idLivreur);
        l.setPositionActuelle(nouvellePosition);
        return livreurRepository.save(l);
    }

    @Transactional
    public void supprimer(int id) {
        Livreur l = recupererParId(id);
        List<Collecte> missions = collecteRepository.findByLivreur_IdUtilisateur(id);
        if (!missions.isEmpty()) {
            throw new RuntimeException("Action impossible : le livreur a des missions rattachées.");
        }
        livreurRepository.delete(l);
    }
}