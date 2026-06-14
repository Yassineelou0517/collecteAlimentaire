package com.example.collectealimentaire.service;

import com.example.collectealimentaire.enums.StatutDon;
import com.example.collectealimentaire.enums.StatutDistribution;
import com.example.collectealimentaire.model.*;
import com.example.collectealimentaire.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class AttributionDonService {

    @Autowired
    private AttributionDonRepository attributionDonRepository;

    @Autowired
    private DonRepository donRepository;

    @Autowired
    private AssociationRepository associationRepository;

    @Autowired
    private DistributionRepository distributionRepository;

    @Autowired
    private CollecteRepository collecteRepository;

    @Autowired
    private NotificationRepository notificationRepository;

    @Transactional
    public AttributionDon attribuer(int idDon, int idAssociation, double quantiteKg) {
        Don don = donRepository.findById(idDon)
                .orElseThrow(() -> new RuntimeException("Don non trouvé avec id : " + idDon));

        Association association = associationRepository.findById(idAssociation)
                .orElseThrow(() -> new RuntimeException("Association non trouvée avec id : " + idAssociation));

        if (don.getStatut() != StatutDon.PUBLIE && don.getStatut() != StatutDon.RECU) {
            throw new RuntimeException("Le don n'est pas disponible pour attribution.");
        }

        if (quantiteKg > don.getQuantiteKg()) {
            throw new RuntimeException("Quantité demandée dépasse la quantité disponible.");
        }

        AttributionDon attribution = new AttributionDon();
        attribution.setDon(don);
        attribution.setAssociation(association);
        attribution.setQuantiteAttribueeKg(quantiteKg);
        attribution.setPriorite(don.getScoreUrgence() != null ? don.getScoreUrgence() : 0);
        attribution.attribuerDon();

        don.setStatut(StatutDon.ATTRIBUE);
        donRepository.save(don);

        AttributionDon savedAttribution = attributionDonRepository.save(attribution);

        Distribution distribution = new Distribution();
        distribution.setAssociation(association);
        distribution.setStatut(StatutDistribution.PREPAREE);
        distribution.setQuantiteDistribueeKg(quantiteKg);
        distribution.setDateDistribution(new Date());

        collecteRepository.findByDon_IdDon(don.getIdDon()).ifPresent(distribution::setCollecte);

        distributionRepository.save(distribution);

        // FIX #25: association.getNom() → association.getNomAssociation()
        // Association n'a pas de méthode getNom() héritée utile ici, le nom de l'asso est nomAssociation
        creerNotification(don.getDonateur(),
                "Votre don de " + don.getTypeAliment() + " a été attribué à l'association "
                        + association.getNomAssociation() + " !");

        return savedAttribution;
    }

    @Transactional
    public List<AttributionDon> attribuerAutomatiquement() {
        List<Don> donsUrgents = donRepository.findAllByOrderByScoreUrgenceDesc()
                .stream()
                .filter(d -> d.getStatut() == StatutDon.PUBLIE)
                .toList();

        List<Association> associations = associationRepository.findAll();

        if (associations.isEmpty()) {
            throw new RuntimeException("Aucune association disponible.");
        }

        List<AttributionDon> resultats = new ArrayList<>();
        int indexAsso = 0;

        for (Don don : donsUrgents) {
            Association asso = associations.get(indexAsso % associations.size());
            resultats.add(this.attribuer(don.getIdDon(), asso.getIdUtilisateur(), don.getQuantiteKg()));
            indexAsso++;
        }

        return resultats;
    }

    private void creerNotification(Utilisateur destinataire, String message) {
        if (destinataire == null) return; // FIX #26: protection NPE si donateur null
        Notification notif = new Notification();
        notif.setDestinataire(destinataire);
        notif.setMessage(message);
        notif.setDateEnvoi(new Date());
        notif.setLue(false);
        notif.setTypeNotif("ATTRIBUTION");
        notificationRepository.save(notif);
    }

    public List<AttributionDon> recupererToutes() {
        return attributionDonRepository.findAll();
    }

    public List<AttributionDon> recupererParAssociation(int idAsso) {
        return attributionDonRepository.findByAssociation_IdUtilisateur(idAsso);
    }

    public void supprimer(int id) {
        attributionDonRepository.deleteById(id);
    }
}
