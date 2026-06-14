package com.example.collectealimentaire.controller;

import com.example.collectealimentaire.enums.TypeDonateur;
import com.example.collectealimentaire.model.Don;
import com.example.collectealimentaire.model.Donateur;
import com.example.collectealimentaire.service.DonateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/donateurs")
@CrossOrigin(origins = "http://localhost:5175")
public class DonateurController {

    @Autowired
    private DonateurService service;

    @GetMapping
    public ResponseEntity<List<Donateur>> recupererTous() {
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

    @GetMapping("/type/{type}")
    public ResponseEntity<List<Donateur>> recupererParType(@PathVariable TypeDonateur type) {
        return ResponseEntity.ok(service.recupererParType(type));
    }

    @PostMapping("/publierDon/{idDonateur}")
    public ResponseEntity<?> publierDon(
            @PathVariable int idDonateur,
            @RequestBody Don don) {
        try {
            return ResponseEntity.ok(service.publierDon(idDonateur, don));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    @PutMapping("/modifierDon/{idDonateur}/{idDon}")
    public ResponseEntity<?> modifierDon(
            @PathVariable int idDonateur,
            @PathVariable int idDon,
            @RequestBody Map<String, String> body) {
        try {
            return ResponseEntity.ok(service.modifierDon(
                    idDonateur, idDon,
                    body.get("typeAliment"),
                    Double.parseDouble(body.get("quantiteKg")),
                    body.get("description")
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    @PatchMapping("/annulerDon/{idDonateur}/{idDon}")
    public ResponseEntity<?> annulerDon(
            @PathVariable int idDonateur,
            @PathVariable int idDon) {
        try {
            service.annulerDon(idDonateur, idDon);
            return ResponseEntity.ok(Map.of("message", "Don annulé avec succès."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    @GetMapping("/historique/{idDonateur}")
    public ResponseEntity<List<Don>> consulterHistorique(@PathVariable int idDonateur) {
        return ResponseEntity.ok(service.consulterHistorique(idDonateur));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimer(@PathVariable int id) {
        try {
            service.supprimer(id);
            return ResponseEntity.ok(Map.of("message", "Donateur supprimé."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }
}