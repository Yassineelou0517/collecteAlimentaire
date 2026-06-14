package com.example.collectealimentaire.controller;

import com.example.collectealimentaire.model.Stock;
import com.example.collectealimentaire.service.StockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stocks")
@CrossOrigin(origins = "http://localhost:5175")
public class StockController {

    @Autowired
    private StockService service;

    // ─────────────────────────────────────────────
    //  CRÉER
    // ─────────────────────────────────────────────
    @PostMapping("/creer/{idAssociation}")
    public ResponseEntity<?> creer(
            @PathVariable int idAssociation,
            @RequestBody Stock stock) {
        try {
            return ResponseEntity.ok(service.creer(idAssociation, stock));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────
    //  RÉCUPÉRER TOUS
    // ─────────────────────────────────────────────
    @GetMapping
    public ResponseEntity<List<Stock>> recupererTous() {
        return ResponseEntity.ok(service.recupererTous());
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
    //  PAR ASSOCIATION
    // ─────────────────────────────────────────────
    @GetMapping("/association/{idAssociation}")
    public ResponseEntity<List<Stock>> recupererParAssociation(@PathVariable int idAssociation) {
        return ResponseEntity.ok(service.recupererParAssociation(idAssociation));
    }

    // ─────────────────────────────────────────────
    //  PAR TYPE ALIMENT
    // ─────────────────────────────────────────────
    @GetMapping("/aliment/{typeAliment}")
    public ResponseEntity<List<Stock>> recupererParTypeAliment(@PathVariable String typeAliment) {
        return ResponseEntity.ok(service.recupererParTypeAliment(typeAliment));
    }

    // ─────────────────────────────────────────────
    //  METTRE À JOUR QUANTITÉ
    // ─────────────────────────────────────────────
    @PatchMapping("/majQuantite/{id}")
    public ResponseEntity<?> mettreAJour(
            @PathVariable int id,
            @RequestParam double quantite) {
        try {
            return ResponseEntity.ok(service.mettreAJour(id, quantite));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────
    //  VÉRIFIER SEUIL
    // ─────────────────────────────────────────────
    @GetMapping("/seuil/{id}")
    public ResponseEntity<?> verifierSeuil(@PathVariable int id) {
        try {
            boolean enAlerte = service.verifierSeuil(id);
            return ResponseEntity.ok(Map.of(
                    "enAlerte", enAlerte,
                    "message", enAlerte
                            ? "⚠️ Stock en dessous du seuil d'alerte !"
                            : "✅ Stock suffisant."
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────
    //  QUANTITÉ DISPONIBLE
    // ─────────────────────────────────────────────
    @GetMapping("/quantite/{id}")
    public ResponseEntity<?> getQuantite(@PathVariable int id) {
        try {
            return ResponseEntity.ok(Map.of("quantiteKg", service.getQuantite(id)));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────
    //  STOCKS EN ALERTE
    // ─────────────────────────────────────────────
    @GetMapping("/alertes")
    public ResponseEntity<List<Stock>> stocksEnAlerte() {
        return ResponseEntity.ok(service.stocksEnAlerte());
    }

    // ─────────────────────────────────────────────
    //  MODIFIER SEUIL
    // ─────────────────────────────────────────────
    @PatchMapping("/seuil/{id}")
    public ResponseEntity<?> modifierSeuil(
            @PathVariable int id,
            @RequestParam double seuil) {
        try {
            return ResponseEntity.ok(service.modifierSeuil(id, seuil));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────
    //  SUPPRIMER
    // ─────────────────────────────────────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimer(@PathVariable int id) {
        try {
            service.supprimer(id);
            return ResponseEntity.ok(Map.of("message", "Stock supprimé."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }
}