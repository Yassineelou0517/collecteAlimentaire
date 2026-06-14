package com.example.collectealimentaire.service;

import com.example.collectealimentaire.model.*;
import com.example.collectealimentaire.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class AideAlimentaireService {

    @Autowired
    private AideAlimentaireRepository aideAlimentaireRepository;

    @Autowired
    private DistributionRepository distributionRepository;

    @Autowired
    private BeneficiaireRepository beneficiaireRepository;

    @Autowired
    private StockRepository stockRepository;

    // ─────────────────────────────────────────────
    //  CRÉER UNE AIDE
    // ─────────────────────────────────────────────
    public AideAlimentaire creer(int idDistribution, int idBeneficiaire, double quantiteKg) {
        Distribution distribution = distributionRepository.findById(idDistribution)
                .orElseThrow(() -> new RuntimeException("Distribution non trouvée avec id : " + idDistribution));

        Beneficiaire beneficiaire = beneficiaireRepository.findById(idBeneficiaire)
                .orElseThrow(() -> new RuntimeException("Bénéficiaire non trouvé avec id : " + idBeneficiaire));

        // Vérifier que le bénéficiaire appartient à la distribution
        if (!distribution.getBeneficiaires().contains(beneficiaire)) {
            throw new RuntimeException("Ce bénéficiaire ne fait pas partie de cette distribution.");
        }

        // Vérifier que la quantité ne dépasse pas celle de la distribution
        double totalDejaAttribue = aideAlimentaireRepository
                .findByDistribution_IdDistribution(idDistribution)
                .stream()
                .mapToDouble(AideAlimentaire::getQuantiteLivreeKg)
                .sum();

        if (totalDejaAttribue + quantiteKg > distribution.getQuantiteDistribueeKg()) {
            throw new RuntimeException("Quantité demandée dépasse la quantité disponible dans la distribution.");
        }

        AideAlimentaire aide = new AideAlimentaire();
        aide.setDistribution(distribution);
        aide.setBeneficiaire(beneficiaire);
        aide.setQuantiteLivreeKg(quantiteKg);
        aide.setConfirmationReception(false);
        aide.setDateLivraison(new Date());

        return aideAlimentaireRepository.save(aide);
    }

    // ─────────────────────────────────────────────
    //  CONFIRMER RÉCEPTION
    // ─────────────────────────────────────────────
    public AideAlimentaire confirmerReception(Integer idAide) { // Utilise Integer pour l'ID
        AideAlimentaire aide = recupererParId(idAide);

        // Sécurité contre le déjà confirmé
        if (Boolean.TRUE.equals(aide.getConfirmationReception())) {
            throw new RuntimeException("La réception a déjà été confirmée.");
        }

        // Appel de la méthode métier (qui met à jour le Boolean et la Date)
        aide.confirmerReception();

        // Récupération sécurisée des données de la chaîne
        Distribution distribution = aide.getDistribution();
        if (distribution == null || distribution.getCollecte() == null) {
            throw new RuntimeException("Données de distribution incomplètes.");
        }

        Association association = distribution.getAssociation();
        String typeAliment = distribution.getCollecte().getDon().getTypeAliment();

        // Déduire du stock de l'association
        stockRepository.findByAssociation_IdUtilisateur(association.getIdUtilisateur())
                .stream()
                .filter(s -> s.getTypeAliment().equalsIgnoreCase(typeAliment))
                .findFirst()
                .ifPresent(stock -> {
                    // Utilisation de Double pour éviter les problèmes de types primitifs
                    Double quantiteActuelle = stock.getQuantiteDisponibleKg() != null ? stock.getQuantiteDisponibleKg() : 0.0;
                    Double quantiteALivrer = aide.getQuantiteLivreeKg() != null ? aide.getQuantiteLivreeKg() : 0.0;

                    double nouvelleQuantite = quantiteActuelle - quantiteALivrer;

                    stock.setQuantiteDisponibleKg(Math.max(0, nouvelleQuantite));
                    stock.setDateMAJ(new Date());
                    stockRepository.save(stock);
                });

        return aideAlimentaireRepository.save(aide);
    }

    // ─────────────────────────────────────────────
    //  RÉCUPÉRER PAR ID
    // ─────────────────────────────────────────────
    public AideAlimentaire recupererParId(int id) {
        return aideAlimentaireRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Aide alimentaire non trouvée avec id : " + id));
    }

    // ─────────────────────────────────────────────
    //  RÉCUPÉRER PAR BÉNÉFICIAIRE
    // ─────────────────────────────────────────────
    public List<AideAlimentaire> recupererParBeneficiaire(int idBeneficiaire) {
        return aideAlimentaireRepository.findByBeneficiaire_IdUtilisateur(idBeneficiaire);
    }

    // ─────────────────────────────────────────────
    //  HISTORIQUE PAR BÉNÉFICIAIRE (trié par date)
    // ─────────────────────────────────────────────
    public List<AideAlimentaire> historiqueParBeneficiaire(int idBeneficiaire) {
        return aideAlimentaireRepository
                .findByBeneficiaire_IdUtilisateurOrderByDateLivraisonDesc(idBeneficiaire);
    }

    // ─────────────────────────────────────────────
    //  RÉCUPÉRER PAR DISTRIBUTION
    // ─────────────────────────────────────────────
    public List<AideAlimentaire> recupererParDistribution(int idDistribution) {
        return aideAlimentaireRepository.findByDistribution_IdDistribution(idDistribution);
    }

    // ─────────────────────────────────────────────
    //  AIDES NON CONFIRMÉES
    // ─────────────────────────────────────────────
    public List<AideAlimentaire> recupererNonConfirmees() {
        return aideAlimentaireRepository.findByConfirmationReception(false);
    }

    // ─────────────────────────────────────────────
    //  TOUTES LES AIDES
    // ─────────────────────────────────────────────
    public List<AideAlimentaire> recupererToutes() {
        return aideAlimentaireRepository.findAll();
    }

    // ─────────────────────────────────────────────
    //  SUPPRIMER
    // ─────────────────────────────────────────────
    public void supprimer(int id) {
        aideAlimentaireRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Aide alimentaire non trouvée avec id : " + id));
        aideAlimentaireRepository.deleteById(id);
    }
}