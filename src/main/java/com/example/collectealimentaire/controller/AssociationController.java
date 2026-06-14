package com.example.collectealimentaire.controller;

import com.example.collectealimentaire.model.*;
import com.example.collectealimentaire.service.AssociationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/associations")
@CrossOrigin(origins = "http://localhost:5175")
public class AssociationController {

    @Autowired
    private AssociationService service;

    @GetMapping
    public ResponseEntity<List<Association>> recupererToutes() {
        return ResponseEntity.ok(service.recupererToutes());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> recupererParId(@PathVariable int id) {
        try {
            return ResponseEntity.ok(service.recupererParId(id));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/zone/{zoneAction}")
    public ResponseEntity<List<Association>> recupererParZone(@PathVariable String zoneAction) {
        return ResponseEntity.ok(service.recupererParZone(zoneAction));
    }

    @PatchMapping("/validerDon/{idAssociation}/{idDon}")
    public ResponseEntity<?> validerReceptionDon(
            @PathVariable int idAssociation,
            @PathVariable int idDon) {
        try {
            return ResponseEntity.ok(service.validerReceptionDon(idAssociation, idDon));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    @GetMapping("/beneficiaires/{idAssociation}")
    public ResponseEntity<List<Beneficiaire>> gererBeneficiaires(@PathVariable int idAssociation) {
        return ResponseEntity.ok(service.gererBeneficiaires(idAssociation));
    }

    @PatchMapping("/planifierDistribution/{idAssociation}/{idDistribution}")
    public ResponseEntity<?> planifierDistribution(
            @PathVariable int idAssociation,
            @PathVariable int idDistribution) {
        try {
            return ResponseEntity.ok(service.planifierDistribution(idAssociation, idDistribution));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    @GetMapping("/stock/{idAssociation}")
    public ResponseEntity<List<Stock>> consulterStock(@PathVariable int idAssociation) {
        return ResponseEntity.ok(service.consulterStock(idAssociation));
    }

    @PatchMapping("/confirmerDistribution/{idAssociation}/{idDistribution}")
    public ResponseEntity<?> confirmerDistribution(
            @PathVariable int idAssociation,
            @PathVariable int idDistribution) {
        try {
            return ResponseEntity.ok(service.confirmerDistribution(idAssociation, idDistribution));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimer(@PathVariable int id) {
        try {
            service.supprimer(id);
            return ResponseEntity.ok(Map.of("message", "Association supprimée."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }
}