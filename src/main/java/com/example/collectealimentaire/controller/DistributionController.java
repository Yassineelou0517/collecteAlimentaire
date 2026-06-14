package com.example.collectealimentaire.controller;

import com.example.collectealimentaire.enums.StatutDistribution;
import com.example.collectealimentaire.model.Distribution;
import com.example.collectealimentaire.service.DistributionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/distributions")
@CrossOrigin(origins = "*")
public class DistributionController {

    @Autowired
    private DistributionService service;

    /** Flux officiel : depuis une collecte terminée */
    @PostMapping("/creer/{idAssociation}/{idCollecte}")
    public ResponseEntity<?> creer(
            @PathVariable int idAssociation,
            @PathVariable int idCollecte,
            @RequestBody Distribution distribution) {
        try {
            return ResponseEntity.ok(service.creer(idAssociation, idCollecte, distribution));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    /**
     * Flux manuel : depuis un stock saisi à la main (sans collecte).
     * Body attendu : { quantiteDistribueeKg, typeAliment, idStock }
     */
    @PostMapping("/creerManuel/{idAssociation}")
    public ResponseEntity<?> creerManuel(
            @PathVariable int idAssociation,
            @RequestBody Map<String, Object> body) {
        try {
            double quantite   = Double.parseDouble(body.get("quantiteDistribueeKg").toString());
            String typeAliment = body.getOrDefault("typeAliment", "").toString();
            Integer idStock   = body.containsKey("idStock") && body.get("idStock") != null
                                ? Integer.parseInt(body.get("idStock").toString()) : null;

            Distribution dist = service.creerManuel(idAssociation, quantite, typeAliment, idStock);
            return ResponseEntity.ok(dist);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    @PatchMapping("/{id}/beneficiaires")
    public ResponseEntity<?> ajouterBeneficiaires(
            @PathVariable int id,
            @RequestBody List<Integer> idsBeneficiaires) {
        try {
            return ResponseEntity.ok(service.ajouterBeneficiaires(id, idsBeneficiaires));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    @PatchMapping("/livrer/{id}")
    public ResponseEntity<?> livrer(@PathVariable int id) {
        try {
            return ResponseEntity.ok(service.livrer(id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    @PatchMapping("/confirmer/{id}")
    public ResponseEntity<?> confirmer(@PathVariable int id) {
        try {
            return ResponseEntity.ok(service.confirmer(id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    /**
     * Livreur marque la livraison effectuée : EN_COURS → LIVREE
     * Retourne le statut + info sur la confirmation bénéficiaire
     * PATCH /api/distributions/marquerLivre/{id}
     */
    @PatchMapping("/marquerLivre/{id}")
    public ResponseEntity<?> marquerLivre(@PathVariable int id) {
        try {
            return ResponseEntity.ok(service.marquerLivre(id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    @GetMapping("/association/{idAssociation}")
    public ResponseEntity<List<Distribution>> recupererParAssociation(@PathVariable int idAssociation) {
        return ResponseEntity.ok(service.recupererParAssociation(idAssociation));
    }

    @GetMapping("/beneficiaire/{idUtilisateur}")
    public ResponseEntity<List<Distribution>> recupererParBeneficiaire(@PathVariable int idUtilisateur) {
        return ResponseEntity.ok(service.recupererParBeneficiaire(idUtilisateur));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> recupererParId(@PathVariable int id) {
        try {
            return ResponseEntity.ok(service.recupererParId(id));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // CORRECTIF — Route appelée par AdminPage pour le Suivi Flux
    @GetMapping("/toutes")
    public ResponseEntity<List<Distribution>> recupererToutes() {
        return ResponseEntity.ok(service.recupererToutes());
    }

    @GetMapping
    public ResponseEntity<List<Distribution>> recupererToutesAlias() {
        return ResponseEntity.ok(service.recupererToutes());
    }

    @GetMapping("/statut/{statut}")
    public ResponseEntity<List<Distribution>> recupererParStatut(@PathVariable StatutDistribution statut) {
        return ResponseEntity.ok(service.recupererParStatut(statut));
    }
}
