package com.example.collectealimentaire.service;

import com.example.collectealimentaire.enums.TypeDonateur;
import com.example.collectealimentaire.model.Don;
import com.example.collectealimentaire.model.Donateur;
import com.example.collectealimentaire.repository.DonateurRepository;
import com.example.collectealimentaire.repository.DonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DonateurService {

    @Autowired
    private DonateurRepository donateurRepository;

    @Autowired
    private DonRepository donRepository;

    public List<Donateur> recupererTous() {
        return donateurRepository.findAll();
    }

    public Donateur recupererParId(int id) {
        return donateurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Donateur non trouvé avec id : " + id));
    }

    public List<Donateur> recupererParType(TypeDonateur type) {
        return donateurRepository.findByTypeDonateur(type);
    }

    public Don publierDon(int idDonateur, Don don) {
        Donateur donateur = recupererParId(idDonateur);
        Don donPublie = donateur.publierDon(don);
        return donRepository.save(donPublie);
    }

    public Don modifierDon(int idDonateur, int idDon,
                           String typeAliment, double quantiteKg, String description) {
        Donateur donateur = recupererParId(idDonateur);
        Don don = donRepository.findById(idDon)
                .orElseThrow(() -> new RuntimeException("Don non trouvé avec id : " + idDon));

        // FIX #27 (suite): Integer != int → utiliser .equals() ou comparaison .intValue()
        if (!don.getDonateur().getIdUtilisateur().equals(idDonateur)) {
            throw new RuntimeException("Ce don n'appartient pas à ce donateur.");
        }

        donateur.modifierDon(don, typeAliment, quantiteKg, description);
        return donRepository.save(don);
    }

    public void annulerDon(int idDonateur, int idDon) {
        Donateur donateur = recupererParId(idDonateur);
        Don don = donRepository.findById(idDon)
                .orElseThrow(() -> new RuntimeException("Don non trouvé avec id : " + idDon));

        // FIX #27 (suite)
        if (!don.getDonateur().getIdUtilisateur().equals(idDonateur)) {
            throw new RuntimeException("Ce don n'appartient pas à ce donateur.");
        }

        donateur.annulerDon(don);
        donRepository.save(don);
    }

    public List<Don> consulterHistorique(int idDonateur) {
        recupererParId(idDonateur); // Vérifie l'existence
        List<Don> dons = donRepository.findByDonateur_IdUtilisateur(idDonateur);
        Donateur donateur = recupererParId(idDonateur);
        return donateur.consulterHistorique(dons);
    }

    public void supprimer(int id) {
        donateurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Donateur non trouvé avec id : " + id));
        donateurRepository.deleteById(id);
    }
}
