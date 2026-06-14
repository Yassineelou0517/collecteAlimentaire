package com.example.collectealimentaire.service;

import com.example.collectealimentaire.model.Beneficiaire;
import com.example.collectealimentaire.model.Besoin;
import com.example.collectealimentaire.repository.BeneficiaireRepository;
import com.example.collectealimentaire.repository.BesoinRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BesoinService {

    @Autowired
    private BesoinRepository besoinRepository;

    @Autowired
    private BeneficiaireRepository beneficiaireRepository;

    // ─────────────────────────────────────────────
    //  AJOUTER UN BESOIN
    // ─────────────────────────────────────────────
    public Besoin ajouter(int idBeneficiaire, Besoin besoin) {
        Beneficiaire beneficiaire = beneficiaireRepository.findById(idBeneficiaire)
                .orElseThrow(() -> new RuntimeException("Bénéficiaire non trouvé avec id : " + idBeneficiaire));

        besoin.setBeneficiaire(beneficiaire);
        besoin.ajouter();
        besoin.prioriser();

        return besoinRepository.save(besoin);
    }

    // ─────────────────────────────────────────────
    //  MODIFIER UN BESOIN
    // ─────────────────────────────────────────────
    public Besoin modifier(int id, Besoin besoinModifie) {
        Besoin besoin = recupererParId(id);

        if (besoinModifie.getTypeAliment()        != null) besoin.setTypeAliment(besoinModifie.getTypeAliment());
        if (besoinModifie.getQuantiteSouhaiteeKg() > 0)    besoin.setQuantiteSouhaiteeKg(besoinModifie.getQuantiteSouhaiteeKg());
        if (besoinModifie.getUrgence()             > 0)    besoin.setUrgence(besoinModifie.getUrgence());

        // Recalculer la priorité après modification
        besoin.prioriser();

        return besoinRepository.save(besoin);
    }

    // ─────────────────────────────────────────────
    //  SUPPRIMER UN BESOIN
    // ─────────────────────────────────────────────
    public void supprimer(int id) {
        besoinRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Besoin non trouvé avec id : " + id));
        besoinRepository.deleteById(id);
    }

    // ─────────────────────────────────────────────
    //  RÉCUPÉRER PAR ID
    // ─────────────────────────────────────────────
    public Besoin recupererParId(int id) {
        return besoinRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Besoin non trouvé avec id : " + id));
    }

    // ─────────────────────────────────────────────
    //  RÉCUPÉRER PAR BÉNÉFICIAIRE
    // ─────────────────────────────────────────────
    public List<Besoin> recupererParBeneficiaire(int idBeneficiaire) {
        return besoinRepository.findByBeneficiaire_IdUtilisateur(idBeneficiaire);
    }

    // ─────────────────────────────────────────────
    //  RÉCUPÉRER PAR TYPE ALIMENT
    // ─────────────────────────────────────────────
    public List<Besoin> recupererParTypeAliment(String typeAliment) {
        return besoinRepository.findByTypeAliment(typeAliment);
    }

    // ─────────────────────────────────────────────
    //  RÉCUPÉRER PAR URGENCE
    // ─────────────────────────────────────────────
    public List<Besoin> recupererParUrgence() {
        return besoinRepository.findAllByOrderByUrgenceDesc();
    }

    // ─────────────────────────────────────────────
    //  TOUS LES BESOINS
    // ─────────────────────────────────────────────
    public List<Besoin> recupererTous() {
        return besoinRepository.findAll();
    }
}