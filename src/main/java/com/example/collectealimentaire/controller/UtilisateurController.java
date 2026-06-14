package com.example.collectealimentaire.controller;

import com.example.collectealimentaire.enums.StatutCompte;
import com.example.collectealimentaire.model.Utilisateur;
import com.example.collectealimentaire.service.UtilisateurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/utilisateurs")
@CrossOrigin(origins = "http://localhost:5175")
public class UtilisateurController {

    @Autowired
    private UtilisateurService service;

    // ─────────────────────────────────────────────
    //  INSCRIPTION
    // ─────────────────────────────────────────────
    @PostMapping("/inscrire")
    public ResponseEntity<?> inscrire(@RequestBody Utilisateur u) {
        try {
            Utilisateur saved = service.inscrire(u);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────
    //  CONNEXION
    // ─────────────────────────────────────────────
    @PostMapping("/connexion")
    public ResponseEntity<?> seConnecter(@RequestBody Map<String, String> body) {
        try {
            String email = body.get("email");
            String mdp   = body.get("motDePasse");
            Utilisateur u = service.seConnecter(email, mdp);
            return ResponseEntity.ok(u);
        } catch (Exception e) {
            return ResponseEntity.status(401).body(Map.of("erreur", e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────
    //  DÉCONNEXION
    // ─────────────────────────────────────────────
    @PostMapping("/deconnexion/{id}")
    public ResponseEntity<?> seDeconnecter(@PathVariable int id) {
        service.seDeconnecter(id);
        return ResponseEntity.ok(Map.of("message", "Déconnexion réussie."));
    }

    // ─────────────────────────────────────────────
    //  RÉCUPÉRER TOUS
    // ─────────────────────────────────────────────
    @GetMapping
    public ResponseEntity<List<Utilisateur>> recupererTous() {
        return ResponseEntity.ok(service.recupererTous());
    }

    // ─────────────────────────────────────────────
    //  RÉCUPÉRER PAR ID
    // ─────────────────────────────────────────────
    @GetMapping("/{id}")
    public ResponseEntity<?> recupererParId(@PathVariable int id) {
        return service.recupererParId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ─────────────────────────────────────────────
    //  MODIFIER PROFIL
    // ─────────────────────────────────────────────
    @PutMapping("/modifier/{id}")
    public ResponseEntity<?> modifierProfil(
            @PathVariable int id,
            @RequestBody Map<String, String> body) {
        try {
            Utilisateur u = service.modifierProfilComplet(
                    id,
                    body.get("nom"),
                    body.get("prenom"),
                    body.get("email"),
                    body.get("telephone"),
                    body.get("adresse"),
                    body.get("ancienMotDePasse"),
                    body.get("nouveauMotDePasse")
            );
            return ResponseEntity.ok(u);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────
    //  CHANGER STATUT (Admin)
    // ─────────────────────────────────────────────
    @PatchMapping("/statut/{id}")
    public ResponseEntity<?> changerStatut(
            @PathVariable int id,
            @RequestParam StatutCompte statut) {
        try {
            service.changerStatut(id, statut);
            return ResponseEntity.ok(Map.of("message", "Statut mis à jour : " + statut));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────
    //  SUPPRIMER (Admin)
    // ─────────────────────────────────────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimer(@PathVariable int id) {
        try {
            service.supprimerUtilisateur(id);
            return ResponseEntity.ok(Map.of("message", "Utilisateur supprimé."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }
}