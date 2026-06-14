package com.example.collectealimentaire.controller;

import com.example.collectealimentaire.model.AttributionDon;
import com.example.collectealimentaire.service.AttributionDonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/attributions")
@CrossOrigin(origins = "http://localhost:5175")
public class AttributionDonController {

    @Autowired
    private AttributionDonService service;

    // ─────────────────────────────────────────────
    //  ATTRIBUER MANUELLEMENT
    // ─────────────────────────────────────────────
    @PostMapping("/ajouter")
    public ResponseEntity<?> attribuer(@RequestBody Map<String, Object> payload) {
        try {
            // Extraction sécurisée des données envoyées par React
            int idDon = Integer.parseInt(payload.get("idDon").toString());
            int idAssociation = Integer.parseInt(payload.get("idAssociation").toString());
            double quantiteKg = Double.parseDouble(payload.get("quantiteKg").toString());

            AttributionDon result = service.attribuer(idDon, idAssociation, quantiteKg);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────
    //  ATTRIBUER AUTOMATIQUEMENT (IA)
    // ─────────────────────────────────────────────
    @PostMapping("/automatique")
    public ResponseEntity<?> attribuerAutomatiquement() {
        try {
            List<AttributionDon> attributions = service.attribuerAutomatiquement();
            return ResponseEntity.ok(Map.of(
                    "message", attributions.size() + " don(s) attribué(s) avec succès par l'IA.",
                    "attributions", attributions
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────
    //  RÉCUPÉRER TOUTES (Historique Admin)
    // ─────────────────────────────────────────────
    @GetMapping("/toutes")
    public ResponseEntity<List<AttributionDon>> recupererToutes() {
        return ResponseEntity.ok(service.recupererToutes());
    }

    // ─────────────────────────────────────────────
    //  RÉCUPÉRER PAR ASSOCIATION
    // ─────────────────────────────────────────────
    @GetMapping("/association/{id}")
    public ResponseEntity<List<AttributionDon>> recupererParAssociation(@PathVariable Integer id) {
        return ResponseEntity.ok(service.recupererParAssociation(id));
    }

    // ─────────────────────────────────────────────
    //  SUPPRIMER / ANNULER
    // ─────────────────────────────────────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimer(@PathVariable Integer id) {
        try {
            service.supprimer(id);
            return ResponseEntity.ok(Map.of("message", "Attribution annulée avec succès."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }
}