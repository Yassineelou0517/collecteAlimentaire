package com.example.collectealimentaire.service;

import com.example.collectealimentaire.enums.StatutCollecte;
import com.example.collectealimentaire.enums.StatutDon;
import com.example.collectealimentaire.model.Collecte;
import com.example.collectealimentaire.model.Don;
import com.example.collectealimentaire.model.Livreur;
import com.example.collectealimentaire.repository.CollecteRepository;
import com.example.collectealimentaire.repository.DonRepository;
import com.example.collectealimentaire.repository.LivreurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CollecteService {

    @Autowired
    private CollecteRepository collecteRepository;

    @Autowired
    private DonRepository donRepository;

    @Autowired
    private LivreurRepository livreurRepository;

    // AMÉLIORATION IA — Injection du service de scoring
    @Autowired
    private LivreurScoringService scoringService;

    // ─────────────────────────────────────────────
    //  RÉCUPÉRER MISSIONS DISPONIBLES
    // ─────────────────────────────────────────────

    public List<Collecte> recupererMissionsDisponibles(String ville) {
        List<Collecte> missions;

        if (ville == null || ville.trim().isEmpty()) {
            missions = collecteRepository.findByLivreurIsNull();
        } else {
            missions = collecteRepository.findByLivreurIsNullAndDon_LocalisationContainingIgnoreCase(ville.trim());
        }

        List<Collecte> result = missions.stream()
                .filter(c -> c.getStatut() == StatutCollecte.PLANIFIEE)
                .collect(Collectors.toList());

        List<Collecte> missionsSansDon = collecteRepository.findMissionsLivraisonSansDon();
        for (Collecte c : missionsSansDon) {
            if (result.stream().noneMatch(r -> r.getIdCollecte().equals(c.getIdCollecte()))) {
                result.add(c);
            }
        }

        return result;
    }

    // ─────────────────────────────────────────────
    //  PLANIFIER (Association)
    // ─────────────────────────────────────────────

    @Transactional
    public Collecte planifier(int idDon, Collecte collecte) {
        Don don = donRepository.findById(idDon)
                .orElseThrow(() -> new RuntimeException("Don non trouvé avec id : " + idDon));

        if (don.getStatut() != StatutDon.PUBLIE) {
            throw new RuntimeException("Le don doit être publié pour planifier une collecte.");
        }

        collecteRepository.findByDon_IdDon(idDon).ifPresent(c -> {
            throw new RuntimeException("Une collecte existe déjà pour ce don.");
        });

        collecte.setDon(don);
        collecte.planifier();

        don.setStatut(StatutDon.PLANIFIE);
        donRepository.save(don);

        return collecteRepository.save(collecte);
    }

    // ─────────────────────────────────────────────
    //  AFFECTER MANUELLEMENT (Livreur choisi)
    // ─────────────────────────────────────────────

    @Transactional
    public Collecte affecterLivreur(int idCollecte, int idLivreur) {
        Collecte collecte = recupererParId(idCollecte);
        Livreur livreur = livreurRepository.findById(idLivreur)
                .orElseThrow(() -> new RuntimeException("Livreur non trouvé."));

        if (collecte.getLivreur() != null) {
            throw new RuntimeException("Cette mission est déjà prise.");
        }

        if (livreur.getDisponible() == null || !livreur.getDisponible()) {
            throw new RuntimeException("Le livreur n'est pas disponible.");
        }

        collecte.affecterLivreur(livreur);

        livreur.setDisponible(false);
        livreur.setChargeTravail(livreur.getChargeTravail() + 1);
        livreurRepository.save(livreur);

        return collecteRepository.save(collecte);
    }

    // ─────────────────────────────────────────────
    //  AMÉLIORATION IA — Affecter le meilleur livreur automatiquement
    // ─────────────────────────────────────────────

    /**
     * Sélectionne et affecte automatiquement le meilleur livreur
     * en utilisant le scoring multi-critères du CDC (section 4) :
     * proximité, disponibilité, capacité, urgence, charge de travail.
     */
    @Transactional
    public Collecte affecterMeilleurLivreurIA(int idCollecte) {
        Collecte collecte = recupererParId(idCollecte);

        if (collecte.getStatut() != StatutCollecte.PLANIFIEE) {
            throw new RuntimeException("La collecte doit être en statut PLANIFIÉE pour l'affectation IA.");
        }

        if (collecte.getLivreur() != null) {
            throw new RuntimeException("Un livreur est déjà affecté à cette collecte.");
        }

        Don don = collecte.getDon();
        if (don == null) {
            throw new RuntimeException("Impossible d'effectuer le scoring sans don associé.");
        }

        // Déléguer la sélection au service IA
        Livreur meilleur = scoringService.trouverMeilleurLivreur(don);

        // Affecter le livreur sélectionné via la méthode existante
        return affecterLivreur(idCollecte, meilleur.getIdUtilisateur());
    }

    // ─────────────────────────────────────────────
    //  DÉMARRER ET TERMINER
    // ─────────────────────────────────────────────

    @Transactional
    public Collecte demarrer(int idCollecte) {
        Collecte collecte = recupererParId(idCollecte);
        collecte.demarrer();

        Don don = collecte.getDon();
        if (don != null) {
            don.setStatut(StatutDon.COLLECTE);
            donRepository.save(don);
        }

        return collecteRepository.save(collecte);
    }

    @Transactional
    public Collecte terminer(int idCollecte) {
        Collecte collecte = recupererParId(idCollecte);
        collecte.terminer();

        Don don = collecte.getDon();
        if (don != null) {
            don.setStatut(StatutDon.RECU);
            donRepository.save(don);
        }

        Livreur livreur = collecte.getLivreur();
        if (livreur != null) {
            livreur.setDisponible(true);
            livreur.setChargeTravail(Math.max(0, livreur.getChargeTravail() - 1));
            livreurRepository.save(livreur);
        }

        return collecteRepository.save(collecte);
    }

    // ─────────────────────────────────────────────
    //  AUTRES MÉTHODES
    // ─────────────────────────────────────────────

    public Collecte recupererParId(int id) {
        return collecteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Collecte introuvable."));
    }

    public List<Collecte> recupererParLivreur(int idLivreur) {
        return collecteRepository.findByLivreur_IdUtilisateur(idLivreur);
    }

    public List<Collecte> recupererParStatut(StatutCollecte statut) {
        if (statut == null) return collecteRepository.findAll();
        return collecteRepository.findByStatut(statut);
    }
}