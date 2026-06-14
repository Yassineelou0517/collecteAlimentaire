package com.example.collectealimentaire.controller;

import com.example.collectealimentaire.model.Collecte;
import com.example.collectealimentaire.model.Livreur;
import com.example.collectealimentaire.service.LivreurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/livreurs")
@CrossOrigin(origins = "http://localhost:5175")
public class LivreurController {

    @Autowired
    private LivreurService service;

    // ─────────────────────────────────────────────
    //  LECTURE DES LIVREURS
    // ─────────────────────────────────────────────

    @GetMapping
    public ResponseEntity<List<Livreur>> recupererTous() {
        return ResponseEntity.ok(service.recupererTous());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> recupererParId(@PathVariable int id) {
        try {
            return ResponseEntity.ok(service.recupererParId(id));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/disponibles")
    public ResponseEntity<List<Livreur>> recupererDisponibles() {
        return ResponseEntity.ok(service.recupererDisponibles());
    }

    @GetMapping("/chargeTravail")
    public ResponseEntity<List<Livreur>> recupererParChargeTravail() {
        return ResponseEntity.ok(service.recupererParChargeTravail());
    }

    // ─────────────────────────────────────────────
    //  GESTION DES MISSIONS (COLLECTES)
    // ─────────────────────────────────────────────

    /**
     * ✅ NOUVEAU : Récupère les missions que personne n'a encore prises.
     * C'est la route qui alimente l'écran "Missions Disponibles".
     */
    @GetMapping("/missions/disponibles")
    public ResponseEntity<List<Collecte>> recupererMissionsDisponibles(
            @RequestParam(required = false) String ville) {
        // Si une ville est fournie via le champ "Mettre à jour" du frontend
        if (ville != null && !ville.isEmpty()) {
            return ResponseEntity.ok(service.recupererMissionsParVille(ville));
        }
        return ResponseEntity.ok(service.recupererMissionsDisponibles());
    }

    /**
     * Récupère les missions déjà acceptées par un livreur spécifique.
     */
    @GetMapping("/missions/{idLivreur}")
    public ResponseEntity<List<Collecte>> consulterMissions(@PathVariable int idLivreur) {
        return ResponseEntity.ok(service.consulterMissions(idLivreur));
    }

    @PatchMapping("/accepterMission/{idLivreur}/{idCollecte}")
    public ResponseEntity<?> accepterMission(
            @PathVariable int idLivreur,
            @PathVariable int idCollecte) {
        try {
            return ResponseEntity.ok(service.accepterMission(idLivreur, idCollecte));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    @PatchMapping("/confirmerLivraison/{idLivreur}/{idCollecte}")
    public ResponseEntity<?> confirmerLivraison(
            @PathVariable int idLivreur,
            @PathVariable int idCollecte) {
        try {
            return ResponseEntity.ok(service.confirmerLivraison(idLivreur, idCollecte));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────
    //  MISE À JOUR PROFIL
    // ─────────────────────────────────────────────

    @PatchMapping("/position/{idLivreur}")
    public ResponseEntity<?> mettreAJourPosition(
            @PathVariable int idLivreur,
            @RequestParam String position) {
        try {
            return ResponseEntity.ok(service.mettreAJourPosition(idLivreur, position));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimer(@PathVariable int id) {
        try {
            service.supprimer(id);
            return ResponseEntity.ok(Map.of("message", "Livreur supprimé avec succès."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }
}