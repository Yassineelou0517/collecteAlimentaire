package com.example.collectealimentaire.controller;

import com.example.collectealimentaire.enums.StatutCollecte;
import com.example.collectealimentaire.model.Collecte;
import com.example.collectealimentaire.model.Don;
import com.example.collectealimentaire.service.CollecteService;
import com.example.collectealimentaire.service.DonService;
import com.example.collectealimentaire.service.LivreurScoringService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/collectes")
@CrossOrigin(origins = "http://localhost:5175")
public class CollecteController {

    @Autowired
    private CollecteService service;

    // AMÉLIORATION IA — Injection des services nécessaires aux nouveaux endpoints
    @Autowired
    private LivreurScoringService scoringService;

    @Autowired
    private DonService donService;

    // ─────────────────────────────────────────────
    //  MISSIONS DISPONIBLES (POUR LE LIVREUR)
    // ─────────────────────────────────────────────

    @GetMapping("/disponibles")
    public ResponseEntity<List<Collecte>> recupererMissionsDisponibles(
            @RequestParam(required = false) String ville) {
        return ResponseEntity.ok(service.recupererMissionsDisponibles(ville));
    }

    // ─────────────────────────────────────────────
    //  FLUX DE TRAVAIL (ACTIONS)
    // ─────────────────────────────────────────────

    @PostMapping("/planifier/{idDon}")
    public ResponseEntity<?> planifier(@PathVariable int idDon, @RequestBody Collecte collecte) {
        try {
            return ResponseEntity.ok(service.planifier(idDon, collecte));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    @PatchMapping("/accepter/{idCollecte}/{idLivreur}")
    public ResponseEntity<?> accepterMission(@PathVariable int idCollecte, @PathVariable int idLivreur) {
        try {
            return ResponseEntity.ok(service.affecterLivreur(idCollecte, idLivreur));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    @PatchMapping("/demarrer/{id}")
    public ResponseEntity<?> demarrer(@PathVariable int id) {
        try {
            return ResponseEntity.ok(service.demarrer(id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    @PatchMapping("/terminer/{id}")
    public ResponseEntity<?> terminer(@PathVariable int id) {
        try {
            return ResponseEntity.ok(service.terminer(id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────
    //  AMÉLIORATION IA — Attribution automatique
    // ─────────────────────────────────────────────

    /**
     * Sélectionne et affecte automatiquement le meilleur livreur
     * selon les 5 critères IA du CDC (proximité, disponibilité,
     * capacité, urgence, charge de travail).
     *
     * Appelé par le bouton "🤖 Attribuer par IA" de l'interface Association.
     */
    @PatchMapping("/affecter-ia/{idCollecte}")
    public ResponseEntity<?> affecterMeilleurLivreurIA(@PathVariable int idCollecte) {
        try {
            Collecte result = service.affecterMeilleurLivreurIA(idCollecte);
            return ResponseEntity.ok(Map.of(
                    "collecte", result,
                    "message", "Livreur sélectionné par IA : "
                            + result.getLivreur().getNom()
                            + " " + result.getLivreur().getPrenom()
                            + " (score calculé selon 5 critères)"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    /**
     * Retourne le classement de tous les livreurs disponibles
     * avec leur score détaillé pour un don donné.
     * Utile pour afficher le top 3 dans l'interface Association.
     */
    @GetMapping("/scoring/{idDon}")
    public ResponseEntity<?> getScoringLivreurs(@PathVariable int idDon) {
        try {
            Don don = donService.recupererParId(idDon);
            List<LivreurScoringService.LivreurScore> classement = scoringService.classerLivreurs(don);

            List<Map<String, Object>> resultats = classement.stream().map(ls -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("idLivreur",  ls.getLivreur().getIdUtilisateur());
                m.put("nom",        ls.getLivreur().getNom() + " " + ls.getLivreur().getPrenom());
                m.put("score",      ls.getScoreArrondi());
                m.put("detail",     ls.getDetailCriteres());
                m.put("vehicule",   ls.getLivreur().getTypeVehicule());
                m.put("capaciteKg", ls.getLivreur().getCapaciteKg());
                return m;
            }).collect(Collectors.toList());

            return ResponseEntity.ok(resultats);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    // ─────────────────────────────────────────────
    //  CONSULTATION & HISTORIQUE
    // ─────────────────────────────────────────────

    @GetMapping
    public ResponseEntity<List<Collecte>> recupererToutesAdmin() {
        return ResponseEntity.ok(service.recupererParStatut(null));
    }

    @GetMapping("/toutes")
    public ResponseEntity<List<Collecte>> recupererToutes() {
        return ResponseEntity.ok(service.recupererParStatut(null));
    }

    @GetMapping("/statut/{statut}")
    public ResponseEntity<List<Collecte>> recupererParStatut(@PathVariable StatutCollecte statut) {
        return ResponseEntity.ok(service.recupererParStatut(statut));
    }

    @GetMapping("/livreur/{idLivreur}")
    public ResponseEntity<List<Collecte>> recupererParLivreur(@PathVariable int idLivreur) {
        return ResponseEntity.ok(service.recupererParLivreur(idLivreur));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> recupererParId(@PathVariable int id) {
        try {
            return ResponseEntity.ok(service.recupererParId(id));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}