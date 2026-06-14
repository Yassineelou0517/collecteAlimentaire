package com.example.collectealimentaire.service;

import com.example.collectealimentaire.enums.StatutDon;
import com.example.collectealimentaire.model.*;
import com.example.collectealimentaire.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class DonService {

    @Autowired private DonRepository donRepository;
    @Autowired private DonateurRepository donateurRepository;
    @Autowired private CollecteRepository collecteRepository;
    @Autowired private StockRepository stockRepository;
    @Autowired private AssociationRepository associationRepository;

    // ─────────────────────────────────────────────
    //  PUBLIER UN DON
    // ─────────────────────────────────────────────
    public Don publier(int idDonateur, Don don) {
        Donateur donateur = donateurRepository.findById(idDonateur)
                .orElseThrow(() -> new RuntimeException("Donateur non trouvé avec id : " + idDonateur));

        don.setDonateur(donateur);
        don.setDatePublication(new Date());
        don.setStatut(StatutDon.PUBLIE);
        don.calculerUrgence();

        return donRepository.save(don);
    }

    // ─────────────────────────────────────────────
    //  CONFIRMER RÉCEPTION (CORRIGÉ)
    // ─────────────────────────────────────────────
    @Transactional // Ajouté pour garantir l'atomicité de l'opération
    public void confirmerReception(int idDon, int idAssoc) {
        Don don = donRepository.findById(idDon)
                .orElseThrow(() -> new RuntimeException("Don non trouvé"));

        // 1. On cherche la collecte de manière optionnelle pour éviter le crash
        Optional<Collecte> collecteOpt = collecteRepository.findByDon_IdDon(idDon);
        Integer idCollecteValide = collecteOpt.map(Collecte::getIdCollecte).orElse(null);

        // 2. Mise à jour du statut du don
        don.setStatut(StatutDon.RECU);
        donRepository.save(don);

        // 3. Gestion du Stock
        Stock articleEnStock = stockRepository.findByTypeAlimentAndAssociation_IdUtilisateur(
                don.getTypeAliment(),
                idAssoc
        );

        if (articleEnStock != null) {
            // Mise à jour stock existant
            articleEnStock.setQuantiteDisponibleKg(articleEnStock.getQuantiteDisponibleKg() + don.getQuantiteKg());
            articleEnStock.setIdCollecte(idCollecteValide); // Peut être null si pas de collecte
            articleEnStock.setDateMAJ(new Date());
            stockRepository.save(articleEnStock);
        } else {
            // Création d'un nouveau stock
            Stock nouveauStock = new Stock();
            nouveauStock.setTypeAliment(don.getTypeAliment());
            nouveauStock.setQuantiteDisponibleKg(don.getQuantiteKg());
            nouveauStock.setSeuilAlerte(5.0);
            nouveauStock.setDateMAJ(new Date());
            nouveauStock.setIdCollecte(idCollecteValide); // Peut être null

            Association assoc = associationRepository.findById(idAssoc)
                    .orElseThrow(() -> new RuntimeException("Association non trouvée"));

            nouveauStock.setAssociation(assoc);
            stockRepository.save(nouveauStock);
        }
    }

    // ─────────────────────────────────────────────
    //  MODIFIER UN DON
    // ─────────────────────────────────────────────
    public Don modifier(int id, Don donModifie) {
        Don don = recupererParId(id);

        if (don.getStatut() != StatutDon.PUBLIE) {
            throw new RuntimeException("Impossible de modifier un don déjà traité.");
        }

        if (donModifie.getTypeAliment() != null) don.setTypeAliment(donModifie.getTypeAliment());
        if (donModifie.getDescription() != null) don.setDescription(donModifie.getDescription());
        if (donModifie.getLocalisation() != null) don.setLocalisation(donModifie.getLocalisation());
        if (donModifie.getQuantiteKg() > 0) don.setQuantiteKg(donModifie.getQuantiteKg());
        if (donModifie.getDateExpiration() != null) {
            don.setDateExpiration(donModifie.getDateExpiration());
            don.calculerUrgence();
        }

        return donRepository.save(don);
    }

    // ─────────────────────────────────────────────
    //  AUTRES MÉTHODES
    // ─────────────────────────────────────────────
    public void annuler(int id) {
        Don don = recupererParId(id);
        if (don.getStatut() == StatutDon.COLLECTE || don.getStatut() == StatutDon.DISTRIBUE) {
            throw new RuntimeException("Impossible d'annuler un don déjà collecté.");
        }
        don.setStatut(StatutDon.ANNULE);
        donRepository.save(don);
    }

    public Don recupererParId(int id) {
        return donRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Don non trouvé avec id : " + id));
    }

    public List<Don> recupererParDonateur(int idDonateur) {
        return donRepository.findByDonateur_IdUtilisateur(idDonateur);
    }

    public List<Don> recupererParStatut(StatutDon statut) {
        return donRepository.findByStatut(statut);
    }

    public List<Don> recupererParUrgence() {
        return donRepository.findAllByOrderByScoreUrgenceDesc();
    }

    public void verifierExpirations() {
        List<Don> dons = donRepository.findByStatut(StatutDon.PUBLIE);
        for (Don don : dons) {
            if (don.verifierExpiration()) {
                don.setStatut(StatutDon.EXPIRE);
                donRepository.save(don);
            }
        }
    }

    public List<Don> recupererTous() {
        return donRepository.findAll();
    }
}