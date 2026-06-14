package com.example.collectealimentaire.service;

import com.example.collectealimentaire.model.*;
import com.example.collectealimentaire.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AssociationService {

    @Autowired
    private AssociationRepository associationRepository;

    @Autowired
    private DonRepository donRepository;

    @Autowired
    private DistributionRepository distributionRepository;

    // ─────────────────────────────────────────────
    //  RÉCUPÉRER TOUS
    // ─────────────────────────────────────────────
    public List<Association> recupererToutes() {
        return associationRepository.findAll();
    }

    // ─────────────────────────────────────────────
    //  RÉCUPÉRER PAR ID
    // ─────────────────────────────────────────────
    public Association recupererParId(int id) {
        return associationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Association non trouvée avec id : " + id));
    }

    // ─────────────────────────────────────────────
    //  RÉCUPÉRER PAR ZONE
    // ─────────────────────────────────────────────
    public List<Association> recupererParZone(String zoneAction) {
        return associationRepository.findByZoneAction(zoneAction);
    }

    // ─────────────────────────────────────────────
    //  VALIDER RÉCEPTION DON
    // ─────────────────────────────────────────────
    public Don validerReceptionDon(int idAssociation, int idDon) {
        Association association = recupererParId(idAssociation);
        Don don = donRepository.findById(idDon)
                .orElseThrow(() -> new RuntimeException("Don non trouvé avec id : " + idDon));
        association.validerReceptionDon(don);
        return donRepository.save(don);
    }

    // ─────────────────────────────────────────────
    //  GÉRER BÉNÉFICIAIRES
    // ─────────────────────────────────────────────
    public List<Beneficiaire> gererBeneficiaires(int idAssociation) {
        Association association = recupererParId(idAssociation);
        return association.gererBeneficiaires();
    }

    // ─────────────────────────────────────────────
    //  PLANIFIER DISTRIBUTION
    // ─────────────────────────────────────────────
    public Distribution planifierDistribution(int idAssociation, int idDistribution) {
        Association association = recupererParId(idAssociation);
        Distribution distribution = distributionRepository.findById(idDistribution)
                .orElseThrow(() -> new RuntimeException("Distribution non trouvée avec id : " + idDistribution));
        association.planifierDistribution(distribution);
        return distributionRepository.save(distribution);
    }

    // ─────────────────────────────────────────────
    //  CONSULTER STOCK
    // ─────────────────────────────────────────────
    public List<Stock> consulterStock(int idAssociation) {
        Association association = recupererParId(idAssociation);
        return association.consulterStock();
    }

    // ─────────────────────────────────────────────
    //  CONFIRMER DISTRIBUTION
    // ─────────────────────────────────────────────
    public Distribution confirmerDistribution(int idAssociation, int idDistribution) {
        Association association = recupererParId(idAssociation);
        Distribution distribution = distributionRepository.findById(idDistribution)
                .orElseThrow(() -> new RuntimeException("Distribution non trouvée avec id : " + idDistribution));
        association.confirmerDistribution(distribution);
        return distributionRepository.save(distribution);
    }

    // ─────────────────────────────────────────────
    //  SUPPRIMER
    // ─────────────────────────────────────────────
    public void supprimer(int id) {
        associationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Association non trouvée avec id : " + id));
        associationRepository.deleteById(id);
    }
}