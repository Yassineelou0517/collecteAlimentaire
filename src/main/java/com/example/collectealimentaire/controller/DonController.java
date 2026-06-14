package com.example.collectealimentaire.controller;

import com.example.collectealimentaire.enums.StatutDon;
import com.example.collectealimentaire.model.Don;
import com.example.collectealimentaire.service.DonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dons")
@CrossOrigin(origins = "http://localhost:5175")
public class DonController {

    @Autowired
    private DonService service;

    @GetMapping("/disponibles")
    public ResponseEntity<List<Don>> recupererDisponibles() {
        // On récupère uniquement les dons avec le statut PUBLIE
        List<Don> disponibles = service.recupererParStatut(StatutDon.PUBLIE);
        return ResponseEntity.ok(disponibles);
    }

    @GetMapping("/statut/{statut}")
    public ResponseEntity<List<Don>> recupererParStatut(@PathVariable String statut) {
        try {
            // On convertit la String reçue (ex: "DISPONIBLE") en Enum StatutDon
            StatutDon s = StatutDon.valueOf(statut.toUpperCase());
            return ResponseEntity.ok(service.recupererParStatut(s));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // ─────────────────────────────────────────────
    //  PUBLIER UN DON (Version Corrigée)
    // ─────────────────────────────────────────────
    @PostMapping("/publier/{idDonateur}")
    public ResponseEntity<?> publier(@PathVariable int idDonateur, @RequestBody Don don) {
        try {
            // Vérification de sécurité pour éviter l'erreur montrée dans image_560486.png
            if (don.getDateExpiration() == null) {
                // On définit une date par défaut (ex: 31/12/2099) pour les ressources non-périssables
                java.util.Calendar cal = java.util.Calendar.getInstance();
                cal.set(2099, java.util.Calendar.DECEMBER, 31);
                don.setDateExpiration(cal.getTime());
            }

            return ResponseEntity.ok(service.publier(idDonateur, don));
        } catch (Exception e) {
            // Renvoie le message d'erreur JSON capturé par votre frontend
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────
    //  MODIFIER UN DON
    // ─────────────────────────────────────────────
    @PutMapping("/modifier/{id}")
    public ResponseEntity<?> modifier(@PathVariable int id, @RequestBody Don don) {
        try {
            return ResponseEntity.ok(service.modifier(id, don));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────
    //  ANNULER UN DON
    // ─────────────────────────────────────────────
    @PatchMapping("/annuler/{id}")
    public ResponseEntity<?> annuler(@PathVariable int id) {
        try {
            service.annuler(id);
            return ResponseEntity.ok(Map.of("message", "Don annulé avec succès."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────
    //  VALIDER LA RÉCEPTION ET TRANSFERT AU STOCK
    // ─────────────────────────────────────────────
    @PostMapping("/{id}/recevoir/{idAssoc}")
    public ResponseEntity<?> confirmerReception(@PathVariable int id, @PathVariable int idAssoc) {
        try {
            // Appelle la méthode de service mise à jour avec l'ID de l'association connectée
            service.confirmerReception(id, idAssoc);
            return ResponseEntity.ok(Map.of(
                    "message", "Ressource récupérée et ajoutée à votre inventaire !"
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of(
                    "erreur", "Impossible de réceptionner le don : " + e.getMessage()
            ));
        }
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
    //  HISTORIQUE PAR DONATEUR
    // ─────────────────────────────────────────────
    @GetMapping("/donateur/{idDonateur}")
    public ResponseEntity<List<Don>> recupererParDonateur(@PathVariable int idDonateur) {
        return ResponseEntity.ok(service.recupererParDonateur(idDonateur));
    }

    // ─────────────────────────────────────────────
    //  PAR URGENCE
    // ─────────────────────────────────────────────
    @GetMapping("/urgence")
    public ResponseEntity<List<Don>> recupererParUrgence() {
        return ResponseEntity.ok(service.recupererParUrgence());
    }

    // ─────────────────────────────────────────────
    //  TOUS LES DONS (Admin Log)
    // ─────────────────────────────────────────────
    @GetMapping
    public ResponseEntity<List<Don>> recupererTous() {
        return ResponseEntity.ok(service.recupererTous());
    }
}