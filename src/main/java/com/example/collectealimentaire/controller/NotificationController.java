package com.example.collectealimentaire.controller;

import com.example.collectealimentaire.model.Notification;
import com.example.collectealimentaire.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "http://localhost:5175")
public class NotificationController {

    @Autowired
    private NotificationService service;

    @PostMapping("/envoyer/{idDestinataire}")
    public ResponseEntity<?> envoyer(
            @PathVariable int idDestinataire,
            @RequestParam String message,
            @RequestParam String typeNotif) {
        try {
            return ResponseEntity.ok(service.envoyer(idDestinataire, message, typeNotif));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    @PostMapping("/envoyerAilleurs")
    public ResponseEntity<?> envoyerAilleurs(
            @RequestBody List<Integer> idsDestinataires,
            @RequestParam String message,
            @RequestParam String typeNotif) {
        try {
            service.envoyerAilleurs(idsDestinataires, message, typeNotif);
            return ResponseEntity.ok(Map.of("message", "Notifications envoyées."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    /**
     * Envoie une notification à TOUS les utilisateurs actifs (ex: nouveau don publié).
     * POST /api/notifications/envoyerATous?message=...&typeNotif=...
     */
    @PostMapping("/envoyerATous")
    public ResponseEntity<?> envoyerATous(
            @RequestParam String message,
            @RequestParam String typeNotif) {
        try {
            service.envoyerATous(message, typeNotif);
            return ResponseEntity.ok(Map.of("message", "Notifications envoyées à tous les utilisateurs."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    @PatchMapping("/lire/{id}")
    public ResponseEntity<?> marquerCommeLue(@PathVariable int id) {
        try {
            return ResponseEntity.ok(service.marquerCommeLue(id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    @PatchMapping("/lireTout/{idDestinataire}")
    public ResponseEntity<?> marquerToutesCommeLues(@PathVariable int idDestinataire) {
        try {
            service.marquerToutesCommeLues(idDestinataire);
            return ResponseEntity.ok(Map.of("message", "Toutes les notifications marquées comme lues."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<Notification>> recupererToutes() {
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

    @GetMapping("/destinataire/{idDestinataire}")
    public ResponseEntity<List<Notification>> recupererParDestinataire(@PathVariable int idDestinataire) {
        return ResponseEntity.ok(service.recupererParDestinataire(idDestinataire));
    }

    @GetMapping("/nonLues/{idDestinataire}")
    public ResponseEntity<List<Notification>> recupererNonLues(@PathVariable int idDestinataire) {
        return ResponseEntity.ok(service.recupererNonLues(idDestinataire));
    }

    @GetMapping("/type/{typeNotif}")
    public ResponseEntity<List<Notification>> recupererParType(@PathVariable String typeNotif) {
        return ResponseEntity.ok(service.recupererParType(typeNotif));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimer(@PathVariable int id) {
        try {
            service.supprimer(id);
            return ResponseEntity.ok(Map.of("message", "Notification supprimée."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }
}