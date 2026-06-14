package com.example.collectealimentaire.controller;

import com.example.collectealimentaire.model.Besoin;
import com.example.collectealimentaire.service.BesoinService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/besoins")
@CrossOrigin(origins = "http://localhost:5175")
public class BesoinController {

    @Autowired
    private BesoinService service;

    // ─────────────────────────────────────────────
    //  AJOUTER
    // ─────────────────────────────────────────────
    @PostMapping("/ajouter/{idBeneficiaire}")
    public ResponseEntity<?> ajouter(
            @PathVariable int idBeneficiaire,
            @RequestBody Besoin besoin) {
        try {
            return ResponseEntity.ok(service.ajouter(idBeneficiaire, besoin));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────
    //  MODIFIER
    // ─────────────────────────────────────────────
    @PutMapping("/modifier/{id}")
    public ResponseEntity<?> modifier(
            @PathVariable int id,
            @RequestBody Besoin besoin) {
        try {
            return ResponseEntity.ok(service.modifier(id, besoin));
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
            return ResponseEntity.ok(Map.of("message", "Besoin supprimé avec succès."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────
    //  RÉCUPÉRER TOUS
    // ─────────────────────────────────────────────
    @GetMapping
    public ResponseEntity<List<Besoin>> recupererTous() {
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
    //  PAR BÉNÉFICIAIRE
    // ─────────────────────────────────────────────
    @GetMapping("/beneficiaire/{idBeneficiaire}")
    public ResponseEntity<List<Besoin>> recupererParBeneficiaire(@PathVariable int idBeneficiaire) {
        return ResponseEntity.ok(service.recupererParBeneficiaire(idBeneficiaire));
    }

    // ─────────────────────────────────────────────
    //  PAR TYPE ALIMENT
    // ─────────────────────────────────────────────
    @GetMapping("/aliment/{typeAliment}")
    public ResponseEntity<List<Besoin>> recupererParTypeAliment(@PathVariable String typeAliment) {
        return ResponseEntity.ok(service.recupererParTypeAliment(typeAliment));
    }

    // ─────────────────────────────────────────────
    //  PAR URGENCE
    // ─────────────────────────────────────────────
    @GetMapping("/urgence")
    public ResponseEntity<List<Besoin>> recupererParUrgence() {
        return ResponseEntity.ok(service.recupererParUrgence());
    }
}