package com.example.collectealimentaire.controller;

import com.example.collectealimentaire.model.AideAlimentaire;
import com.example.collectealimentaire.service.AideAlimentaireService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/aides")
@CrossOrigin(origins = "http://localhost:5175")
public class AideAlimentaireController {

    @Autowired
    private AideAlimentaireService service;

    // ─────────────────────────────────────────────
    //  CRÉER
    // ─────────────────────────────────────────────
    @PostMapping("/creer/{idDistribution}/{idBeneficiaire}")
    public ResponseEntity<?> creer(
            @PathVariable int idDistribution,
            @PathVariable int idBeneficiaire,
            @RequestParam double quantiteKg) {
        try {
            return ResponseEntity.ok(service.creer(idDistribution, idBeneficiaire, quantiteKg));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────
    //  CONFIRMER RÉCEPTION
    // ─────────────────────────────────────────────
    @PatchMapping("/confirmer/{id}")
    public ResponseEntity<?> confirmerReception(@PathVariable int id) {
        try {
            return ResponseEntity.ok(service.confirmerReception(id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────
    //  RÉCUPÉRER TOUTES
    // ─────────────────────────────────────────────
    @GetMapping
    public ResponseEntity<List<AideAlimentaire>> recupererToutes() {
        return ResponseEntity.ok(service.recupererToutes());
    }

    // ─────────────────────────────────────────────
    //  RÉCUPÉRER PAR ID
    // ─────────────────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<?> recupererParId(@PathVariable int id) {
        try {
            return ResponseEntity.ok(service.recupererParId(id));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // ─────────────────────────────────────────────
    //  PAR BÉNÉFICIAIRE
    // ─────────────────────────────────────────────
    @GetMapping("/beneficiaire/{idBeneficiaire}")
    public ResponseEntity<List<AideAlimentaire>> recupererParBeneficiaire(@PathVariable int idBeneficiaire) {
        return ResponseEntity.ok(service.recupererParBeneficiaire(idBeneficiaire));
    }

    // ─────────────────────────────────────────────
    //  HISTORIQUE PAR BÉNÉFICIAIRE
    // ─────────────────────────────────────────────
    @GetMapping("/historique/{idBeneficiaire}")
    public ResponseEntity<List<AideAlimentaire>> historique(@PathVariable int idBeneficiaire) {
        return ResponseEntity.ok(service.historiqueParBeneficiaire(idBeneficiaire));
    }

    // ─────────────────────────────────────────────
    //  PAR DISTRIBUTION
    // ─────────────────────────────────────────────
    @GetMapping("/distribution/{idDistribution}")
    public ResponseEntity<List<AideAlimentaire>> recupererParDistribution(@PathVariable int idDistribution) {
        return ResponseEntity.ok(service.recupererParDistribution(idDistribution));
    }

    // ─────────────────────────────────────────────
    //  NON CONFIRMÉES
    // ─────────────────────────────────────────────
    @GetMapping("/nonConfirmees")
    public ResponseEntity<List<AideAlimentaire>> recupererNonConfirmees() {
        return ResponseEntity.ok(service.recupererNonConfirmees());
    }

    // ─────────────────────────────────────────────
    //  SUPPRIMER
    // ─────────────────────────────────────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimer(@PathVariable int id) {
        try {
            service.supprimer(id);
            return ResponseEntity.ok(Map.of("message", "Aide alimentaire supprimée."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }
}