package com.example.collectealimentaire.controller;

import com.example.collectealimentaire.model.Rapport;
import com.example.collectealimentaire.service.RapportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rapports")
@CrossOrigin(origins = "http://localhost:5175")
public class RapportController {

    @Autowired
    private RapportService service;

    /**
     * Génère un rapport ET retourne directement le fichier PDF/XLSX en téléchargement.
     * Le rapport est aussi sauvegardé en base pour l'historique.
     */
    @PostMapping("/generer/{idAdministrateur}")
    public ResponseEntity<?> generer(
            @PathVariable int idAdministrateur,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date periodeDebut,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date periodeFin,
            @RequestParam String typeRapport) {
        try {
            if (typeRapport.equalsIgnoreCase("PDF")) {
                byte[] pdfBytes = service.genererPDF(idAdministrateur, periodeDebut, periodeFin);
                return ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_DISPOSITION,
                                "attachment; filename=\"rapport_" + System.currentTimeMillis() + ".pdf\"")
                        .contentType(MediaType.APPLICATION_PDF)
                        .body(pdfBytes);
            } else {
                // Pour EXCEL, on garde le JSON (à étendre si besoin)
                Rapport r = service.generer(idAdministrateur, periodeDebut, periodeFin, typeRapport);
                return ResponseEntity.ok(r);
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<Rapport>> recupererTous() {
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

    @GetMapping("/admin/{idAdministrateur}")
    public ResponseEntity<List<Rapport>> recupererParAdministrateur(@PathVariable int idAdministrateur) {
        return ResponseEntity.ok(service.recupererParAdministrateur(idAdministrateur));
    }

    @GetMapping("/type/{typeRapport}")
    public ResponseEntity<List<Rapport>> recupererParType(@PathVariable String typeRapport) {
        return ResponseEntity.ok(service.recupererParType(typeRapport));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimer(@PathVariable int id) {
        try {
            service.supprimer(id);
            return ResponseEntity.ok(Map.of("message", "Rapport supprimé."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("erreur", e.getMessage()));
        }
    }
}
