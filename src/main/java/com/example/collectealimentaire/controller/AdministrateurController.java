package com.example.collectealimentaire.controller;

import com.example.collectealimentaire.model.*;
import com.example.collectealimentaire.service.AdministrateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/administrateurs")
@CrossOrigin(origins = "http://localhost:5175")
public class AdministrateurController {

    @Autowired
    private AdministrateurService service;

    @GetMapping
    public ResponseEntity<List<Administrateur>> recupererTous() {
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

    @PatchMapping("/valider/{idAdmin}/{idUtilisateur}")
    public ResponseEntity<?> validerCompte(
            @PathVariable int idAdmin,
            @PathVariable int idUtilisateur) {
        try {
            return ResponseEntity.ok(service.validerCompte(idAdmin, idUtilisateur));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }


    @PatchMapping("/refuser/{idAdmin}/{idUtilisateur}")
    public ResponseEntity<?> refuserCompte(
            @PathVariable int idAdmin,
            @PathVariable int idUtilisateur) {
        try {
            return ResponseEntity.ok(service.refuserCompte(idAdmin, idUtilisateur));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }


    @PutMapping("/beneficiaires/{idBenef}/associer/{idAssoc}")
    public ResponseEntity<?> associerBeneficiaire(
            @PathVariable int idBenef,
            @PathVariable int idAssoc) {
        try {
            // Appelle le service pour mettre à jour l'association du bénéficiaire
            service.rattacherAssociation(idBenef, idAssoc);
            return ResponseEntity.ok(Map.of("message", "Rattachement effectué avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    @DeleteMapping("/beneficiaires/{idBenef}/detacher")
    public ResponseEntity<?> detacherBeneficiaire(@PathVariable int idBenef) {
        try {
            service.detacherAssociation(idBenef);
            return ResponseEntity.ok(Map.of("message", "Bénéficiaire détaché avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    @PatchMapping("/suspendre/{idAdmin}/{idUtilisateur}")
    public ResponseEntity<?> suspendreCompte(
            @PathVariable int idAdmin,
            @PathVariable int idUtilisateur) {
        try {
            return ResponseEntity.ok(service.suspendreCompte(idAdmin, idUtilisateur));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    @PostMapping("/rapport/{idAdmin}")
    public ResponseEntity<?> genererRapport(
            @PathVariable int idAdmin,
            @RequestBody Rapport rapport) {
        try {
            return ResponseEntity.ok(service.genererRapport(idAdmin, rapport));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    @GetMapping("/statistiques")
    public ResponseEntity<Map<String, Object>> consulterStatistiques() {
        return ResponseEntity.ok(service.consulterStatistiques());
    }
}