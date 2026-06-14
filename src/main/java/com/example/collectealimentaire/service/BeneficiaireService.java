package com.example.collectealimentaire.service;

import com.example.collectealimentaire.model.*;
import com.example.collectealimentaire.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BeneficiaireService {

    @Autowired
    private BeneficiaireRepository beneficiaireRepository;

    @Autowired
    private BesoinRepository besoinRepository;

    @Autowired
    private AideAlimentaireRepository aideAlimentaireRepository;

    public List<Beneficiaire> recupererTous() {
        return beneficiaireRepository.findAll();
    }

    public Beneficiaire recupererParId(int id) {
        return beneficiaireRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bénéficiaire non trouvé avec id : " + id));
    }

    public List<Beneficiaire> recupererParAssociation(int idAssociation) {
        return beneficiaireRepository.findByAssociation_IdUtilisateur(idAssociation);
    }

    public List<Beneficiaire> recupererParPriorite() {
        return beneficiaireRepository.findAllByOrderByScorePrioriteDesc();
    }

    @Transactional
    public Besoin saisirBesoin(int idBeneficiaire, Besoin besoin) {
        Beneficiaire beneficiaire = recupererParId(idBeneficiaire);
        besoin.setBeneficiaire(beneficiaire);
        return besoinRepository.save(besoin);
    }

    public List<AideAlimentaire> consulterAides(int idBeneficiaire) {
        recupererParId(idBeneficiaire);
        return aideAlimentaireRepository.findByBeneficiaire_IdUtilisateur(idBeneficiaire);
    }

    @Transactional
    public AideAlimentaire confirmerReception(int idBeneficiaire, int idAide) {
        AideAlimentaire aide = aideAlimentaireRepository.findById(idAide)
                .orElseThrow(() -> new RuntimeException("Aide non trouvée avec id : " + idAide));

        // FIX #27: Comparaison d'Integer avec != est fausse pour les valeurs > 127 (boxing).
        // Remplacer par .equals() ou .intValue() !=
        if (!aide.getBeneficiaire().getIdUtilisateur().equals(idBeneficiaire)) {
            throw new RuntimeException("Cette aide ne vous est pas destinée.");
        }

        aide.confirmerReception();
        return aideAlimentaireRepository.save(aide);
    }

    @Transactional
    public void supprimer(int id) {
        if (!beneficiaireRepository.existsById(id)) {
            throw new RuntimeException("Bénéficiaire introuvable pour suppression.");
        }
        beneficiaireRepository.deleteById(id);
    }
}
