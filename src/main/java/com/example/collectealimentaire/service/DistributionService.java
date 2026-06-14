package com.example.collectealimentaire.service;

import com.example.collectealimentaire.enums.StatutDistribution;
import com.example.collectealimentaire.enums.StatutDon;
import com.example.collectealimentaire.model.*;
import com.example.collectealimentaire.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.collectealimentaire.enums.StatutCollecte;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DistributionService {

    @Autowired private DistributionRepository distributionRepository;
    @Autowired private CollecteRepository collecteRepository;
    @Autowired private AssociationRepository associationRepository;
    @Autowired private BeneficiaireRepository beneficiaireRepository;
    @Autowired private DonRepository donRepository;
    @Autowired private StockRepository stockRepository;

    // ─────────────────────────────────────────────────────────────
    //  1. CRÉER depuis une COLLECTE (flux officiel don → collecte)
    // ─────────────────────────────────────────────────────────────
    @Transactional
    public Distribution creer(int idAssociation, int idCollecte, Distribution distribution) {
        Association association = associationRepository.findById(idAssociation)
                .orElseThrow(() -> new RuntimeException("Association non trouvée : " + idAssociation));

        Collecte collecte = collecteRepository.findById(idCollecte)
                .orElseThrow(() -> new RuntimeException("Collecte non trouvée : " + idCollecte));

        if (collecte.getStatut() != StatutCollecte.TERMINEE)
            throw new RuntimeException("La collecte doit être terminée pour créer une distribution.");

        distributionRepository.findByCollecte_IdCollecte(idCollecte).ifPresent(d -> {
            throw new RuntimeException("Une distribution existe déjà pour cette collecte.");
        });

        Don don = collecte.getDon();
        double quantite = distribution.getQuantiteDistribueeKg() != null
                ? distribution.getQuantiteDistribueeKg()
                : don.getQuantiteKg();

        retirerDuStock(association, don.getTypeAliment(), quantite);

        distribution.setAssociation(association);
        distribution.setCollecte(collecte);
        distribution.setDateDistribution(new Date());
        distribution.setStatut(StatutDistribution.PREPAREE);
        distribution.setQuantiteDistribueeKg(quantite);
        distribution.setBeneficiaires(
            beneficiaireRepository.findByAssociation_IdUtilisateur(association.getIdUtilisateur())
        );

        return distributionRepository.save(distribution);
    }

    // ─────────────────────────────────────────────────────────────
    //  2. CRÉER MANUELLEMENT (depuis un stock saisi à la main)
    //     Pas de collecte requise, pas de don lié.
    // ─────────────────────────────────────────────────────────────
    @Transactional
    public Distribution creerManuel(int idAssociation, double quantiteKg, String typeAliment, Integer idStock) {
        Association association = associationRepository.findById(idAssociation)
                .orElseThrow(() -> new RuntimeException("Association non trouvée : " + idAssociation));

        // Vérifier et déduire du stock si idStock fourni
        if (idStock != null) {
            Stock stock = stockRepository.findById(idStock)
                    .orElseThrow(() -> new RuntimeException("Stock non trouvé : " + idStock));

            if ((stock.getQuantiteDisponibleKg() == null) || stock.getQuantiteDisponibleKg() < quantiteKg)
                throw new RuntimeException("Stock insuffisant pour " + stock.getTypeAliment()
                        + " (disponible : " + (stock.getQuantiteDisponibleKg() != null ? stock.getQuantiteDisponibleKg() : 0) + ")");

            stock.setQuantiteDisponibleKg(stock.getQuantiteDisponibleKg() - quantiteKg);
            stock.setDateMAJ(new Date());
            stockRepository.save(stock);
        } else {
            // Pas d'idStock fourni → chercher par type d'aliment
            retirerDuStock(association, typeAliment, quantiteKg);
        }

        Distribution distribution = new Distribution();
        distribution.setAssociation(association);
        distribution.setCollecte(null);   // Aucune collecte liée
        distribution.setDateDistribution(new Date());
        distribution.setStatut(StatutDistribution.PREPAREE);
        distribution.setQuantiteDistribueeKg(quantiteKg);
        distribution.setBeneficiaires(
            beneficiaireRepository.findByAssociation_IdUtilisateur(association.getIdUtilisateur())
        );

        return distributionRepository.save(distribution);
    }

    // ─────────────────────────────────────────────────────────────
    //  3. LANCER L'EXPÉDITION (PREPAREE → EN_COURS)
    // ─────────────────────────────────────────────────────────────
    @Transactional
    public Distribution livrer(int idDistribution) {
        Distribution distribution = recupererParId(idDistribution);
        distribution.livrer();

        // Créer une mission de transport seulement si une collecte est liée
        if (distribution.getCollecte() != null && distribution.getCollecte().getDon() != null) {
            Collecte missionTransport = new Collecte();
            missionTransport.setDon(distribution.getCollecte().getDon());
            missionTransport.setStatut(StatutCollecte.PLANIFIEE);
            missionTransport.setItineraire("Livraison de ressources à domicile");
            missionTransport.setDatePrevue(new Date());
            collecteRepository.save(missionTransport);
        }

        return distributionRepository.save(distribution);
    }

    // ─────────────────────────────────────────────────────────────
    //  4b. LIVREUR MARQUE LA LIVRAISON EFFECTUÉE (EN_COURS → LIVREE)
    // ─────────────────────────────────────────────────────────────
    @Transactional
    public Map<String, Object> marquerLivre(int idDistribution) {
        Distribution distribution = recupererParId(idDistribution);
        distribution.marquerLivre();
        distributionRepository.save(distribution);

        // Informer le livreur de l'état de la confirmation bénéficiaire
        Map<String, Object> reponse = new java.util.HashMap<>();
        reponse.put("idDistribution", idDistribution);
        reponse.put("statut", "LIVREE");
        reponse.put("message", "Livraison marquée comme effectuée.");

        if (distribution.getBeneficiaires() != null && !distribution.getBeneficiaires().isEmpty()) {
            List<String> noms = distribution.getBeneficiaires().stream()
                .map(b -> b.getNom() + " " + b.getPrenom())
                .collect(Collectors.toList());
            reponse.put("beneficiaires", noms);
            reponse.put("receptionConfirmee", false);
            reponse.put("infoReception", "En attente de confirmation de réception par : " + String.join(", ", noms));
        } else {
            reponse.put("beneficiaires", List.of());
            reponse.put("receptionConfirmee", false);
            reponse.put("infoReception", "En attente de confirmation du foyer rattaché.");
        }

        return reponse;
    }

    // ─────────────────────────────────────────────────────────────
    //  5. CONFIRMER LA RÉCEPTION (LIVREE → CONFIRMEE) — bénéficiaire
    // ─────────────────────────────────────────────────────────────
    @Transactional
    public Distribution confirmer(int idDistribution) {
        Distribution distribution = recupererParId(idDistribution);
        distribution.confirmer();

        // Marquer le don comme DISTRIBUE seulement si lié à une collecte
        if (distribution.getCollecte() != null && distribution.getCollecte().getDon() != null) {
            Don don = distribution.getCollecte().getDon();
            don.setStatut(StatutDon.DISTRIBUE);
            donRepository.save(don);
        }

        return distributionRepository.save(distribution);
    }

    // ─────────────────────────────────────────────────────────────
    //  5. AJOUTER DES BÉNÉFICIAIRES À UNE DISTRIBUTION
    // ─────────────────────────────────────────────────────────────
    @Transactional
    public Distribution ajouterBeneficiaires(int idDistribution, List<Integer> idsBeneficiaires) {
        Distribution distribution = recupererParId(idDistribution);
        List<Beneficiaire> beneficiaires = beneficiaireRepository.findAllById(idsBeneficiaires);
        distribution.getBeneficiaires().addAll(beneficiaires);
        return distributionRepository.save(distribution);
    }

    // ─────────────────────────────────────────────────────────────
    //  HELPERS
    // ─────────────────────────────────────────────────────────────
    private void retirerDuStock(Association association, String typeAliment, double quantite) {
        Stock stock = stockRepository.findByTypeAlimentAndAssociation_IdUtilisateur(
                typeAliment, association.getIdUtilisateur());

        if (stock == null || stock.getQuantiteDisponibleKg() == null
                || stock.getQuantiteDisponibleKg() < quantite)
            throw new RuntimeException("Stock insuffisant ou inexistant pour : " + typeAliment);

        stock.setQuantiteDisponibleKg(stock.getQuantiteDisponibleKg() - quantite);
        stock.setDateMAJ(new Date());
        stockRepository.save(stock);
    }

    public Distribution recupererParId(int id) {
        return distributionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Distribution non trouvée : " + id));
    }

    public List<Distribution> recupererParAssociation(int idAssociation) {
        return distributionRepository.findByAssociation_IdUtilisateur(idAssociation);
    }

    public List<Distribution> recupererParBeneficiaire(int idUtilisateur) {
        return distributionRepository.findByBeneficiaireUtilisateurId(idUtilisateur);
    }

    public List<Distribution> recupererParStatut(StatutDistribution statut) {
        return distributionRepository.findByStatut(statut);
    }

    public List<Distribution> recupererToutes() {
        return distributionRepository.findAll();
    }
}
