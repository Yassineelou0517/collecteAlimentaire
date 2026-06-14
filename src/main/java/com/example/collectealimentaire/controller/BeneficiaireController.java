package com.example.collectealimentaire.controller;

import com.example.collectealimentaire.model.*;
import com.example.collectealimentaire.service.BeneficiaireService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/beneficiaires")
@CrossOrigin(origins = "http://localhost:5175")
public class BeneficiaireController {

    @Autowired
    private BeneficiaireService service;

    @GetMapping
    public ResponseEntity<List<Beneficiaire>> recupererTous() {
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

    @GetMapping("/association/{idAssociation}")
    public ResponseEntity<List<Beneficiaire>> recupererParAssociation(@PathVariable int idAssociation) {
        return ResponseEntity.ok(service.recupererParAssociation(idAssociation));
    }

    @GetMapping("/priorite")
    public ResponseEntity<List<Beneficiaire>> recupererParPriorite() {
        return ResponseEntity.ok(service.recupererParPriorite());
    }

    @PostMapping("/saisirBesoin/{idBeneficiaire}")
    public ResponseEntity<?> saisirBesoin(
            @PathVariable int idBeneficiaire,
            @RequestBody Besoin besoin) {
        try {
            return ResponseEntity.ok(service.saisirBesoin(idBeneficiaire, besoin));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    @GetMapping("/aides/{idBeneficiaire}")
    public ResponseEntity<List<AideAlimentaire>> consulterAides(@PathVariable int idBeneficiaire) {
        return ResponseEntity.ok(service.consulterAides(idBeneficiaire));
    }

    @PatchMapping("/confirmerReception/{idBeneficiaire}/{idAide}")
    public ResponseEntity<?> confirmerReception(
            @PathVariable int idBeneficiaire,
            @PathVariable int idAide) {
        try {
            return ResponseEntity.ok(service.confirmerReception(idBeneficiaire, idAide));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimer(@PathVariable int id) {
        try {
            service.supprimer(id);
            return ResponseEntity.ok(Map.of("message", "Bénéficiaire supprimé."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }
}