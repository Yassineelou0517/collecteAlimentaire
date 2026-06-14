package com.example.collectealimentaire.service;

import com.example.collectealimentaire.model.Don;
import com.example.collectealimentaire.model.Livreur;
import com.example.collectealimentaire.repository.LivreurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * ─────────────────────────────────────────────────────────────────
 *  SERVICE IA — Attribution intelligente du meilleur livreur
 *
 *  Critères pondérés (conforme au CDC section 4) :
 *    1. Proximité géographique   → 30 pts
 *    2. Disponibilité            → 25 pts  (éliminatoire si false)
 *    3. Capacité de transport    → 20 pts
 *    4. Urgence du don           → 15 pts
 *    5. Charge de travail        → 10 pts
 *
 *  Score total /100 → le livreur avec le score le plus élevé est sélectionné.
 * ─────────────────────────────────────────────────────────────────
 */
@Service
public class LivreurScoringService {

    @Autowired
    private LivreurRepository livreurRepository;

    // ─────────────────────────────────────────────
    //  POINT D'ENTRÉE PRINCIPAL
    // ─────────────────────────────────────────────

    /**
     * Retourne le meilleur livreur pour un don donné.
     */
    public Livreur trouverMeilleurLivreur(Don don) {
        List<Livreur> candidats = livreurRepository.findByDisponible(true);

        if (candidats.isEmpty()) {
            throw new RuntimeException("Aucun livreur disponible pour le moment.");
        }

        return candidats.stream()
                .map(l -> new AbstractMap.SimpleEntry<>(l, calculerScore(l, don)))
                .max(Comparator.comparingDouble(Map.Entry::getValue))
                .map(Map.Entry::getKey)
                .orElseThrow(() -> new RuntimeException("Impossible de sélectionner un livreur."));
    }

    /**
     * Retourne le classement complet de tous les livreurs disponibles avec leur score détaillé.
     */
    public List<LivreurScore> classerLivreurs(Don don) {
        List<Livreur> candidats = livreurRepository.findByDisponible(true);

        return candidats.stream()
                .map(l -> {
                    double score = calculerScore(l, don);
                    Map<String, Double> detail = detaillerScore(l, don);
                    return new LivreurScore(l, score, detail);
                })
                .sorted(Comparator.comparingDouble(LivreurScore::getScore).reversed())
                .collect(Collectors.toList());
    }

    // ─────────────────────────────────────────────
    //  CALCUL DU SCORE GLOBAL
    // ─────────────────────────────────────────────

    public double calculerScore(Livreur livreur, Don don) {
        if (livreur.getDisponible() == null || !livreur.getDisponible()) {
            return 0.0;
        }
        double score = 0.0;
        score += scoreProximite(livreur, don);
        score += scoreDisponibilite(livreur);
        score += scoreCapacite(livreur, don);
        score += scoreUrgence(don);
        score += scoreChargeTravail(livreur);
        return Math.min(score, 100.0);
    }

    private Map<String, Double> detaillerScore(Livreur livreur, Don don) {
        Map<String, Double> detail = new LinkedHashMap<>();
        detail.put("proximite",     scoreProximite(livreur, don));
        detail.put("disponibilite", scoreDisponibilite(livreur));
        detail.put("capacite",      scoreCapacite(livreur, don));
        detail.put("urgence",       scoreUrgence(don));
        detail.put("chargeTravail", scoreChargeTravail(livreur));
        return detail;
    }

    // ─────────────────────────────────────────────
    //  CRITÈRE 1 — Proximité géographique (30 pts)
    // ─────────────────────────────────────────────

    private double scoreProximite(Livreur livreur, Don don) {
        String posLivreur = normaliser(livreur.getPositionActuelle());
        String locDon     = normaliser(don.getLocalisation());

        if (posLivreur.isEmpty() || locDon.isEmpty()) return 10.0;

        String villeLivreur = extraireVille(posLivreur);
        String villeDon     = extraireVille(locDon);

        if (!villeLivreur.isEmpty() && villeLivreur.equals(villeDon)) return 30.0;
        if (posLivreur.contains(villeDon) || locDon.contains(villeLivreur)) return 15.0;
        return 5.0;
    }

    // ─────────────────────────────────────────────
    //  CRITÈRE 2 — Disponibilité (25 pts)
    // ─────────────────────────────────────────────

    private double scoreDisponibilite(Livreur livreur) {
        int charge = livreur.getChargeTravail() == null ? 0 : livreur.getChargeTravail();
        if (charge == 0) return 25.0;
        if (charge == 1) return 18.0;
        if (charge == 2) return 10.0;
        return 3.0;
    }

    // ─────────────────────────────────────────────
    //  CRITÈRE 3 — Capacité de transport (20 pts)
    // ─────────────────────────────────────────────

    private double scoreCapacite(Livreur livreur, Don don) {
        if (livreur.getCapaciteKg() == null) return 8.0;

        double capacite = livreur.getCapaciteKg();
        double quantite = don.getQuantiteKg() != null ? don.getQuantiteKg() : 0.0;

        if (quantite <= 0) return 15.0;

        if (capacite < quantite) {
            double ratio = capacite / quantite;
            return ratio * 10.0;
        }

        double ratio = quantite / capacite;
        return 12.0 + (ratio * 8.0);
    }

    // ─────────────────────────────────────────────
    //  CRITÈRE 4 — Urgence du don (15 pts)
    // ─────────────────────────────────────────────

    private double scoreUrgence(Don don) {
        if (don.getScoreUrgence() == null) {
            don.calculerUrgence();
        }
        int urgence = don.getScoreUrgence() != null ? don.getScoreUrgence() : 0;
        return (urgence / 100.0) * 15.0;
    }

    // ─────────────────────────────────────────────
    //  CRITÈRE 5 — Charge de travail (10 pts)
    // ─────────────────────────────────────────────

    private double scoreChargeTravail(Livreur livreur) {
        int charge = livreur.getChargeTravail() == null ? 0 : livreur.getChargeTravail();
        if (charge == 0) return 10.0;
        if (charge == 1) return 7.0;
        if (charge == 2) return 4.0;
        if (charge == 3) return 2.0;
        return 0.0;
    }

    // ─────────────────────────────────────────────
    //  UTILITAIRES
    // ─────────────────────────────────────────────

    private String normaliser(String s) {
        if (s == null) return "";
        return s.trim().toLowerCase()
                .replace("é", "e").replace("è", "e").replace("ê", "e")
                .replace("â", "a").replace("à", "a")
                .replace("ô", "o").replace("û", "u");
    }

    private String extraireVille(String localisation) {
        if (localisation.isEmpty()) return "";
        String[] parts = localisation.split("[,\\-/]");
        return parts[0].trim();
    }

    // ─────────────────────────────────────────────
    //  DTO RÉSULTAT DU SCORING
    // ─────────────────────────────────────────────

    public static class LivreurScore {
        private final Livreur livreur;
        private final double score;
        private final Map<String, Double> detailCriteres;

        public LivreurScore(Livreur livreur, double score, Map<String, Double> detailCriteres) {
            this.livreur = livreur;
            this.score = score;
            this.detailCriteres = detailCriteres;
        }

        public Livreur getLivreur() { return livreur; }
        public double getScore() { return score; }
        public Map<String, Double> getDetailCriteres() { return detailCriteres; }
        public double getScoreArrondi() { return Math.round(score * 10.0) / 10.0; }
    }
}