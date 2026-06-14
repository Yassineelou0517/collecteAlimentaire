package com.example.collectealimentaire.service;

import com.example.collectealimentaire.model.*;
import com.example.collectealimentaire.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AdministrateurService {

    @Autowired
    private AdministrateurRepository administrateurRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private RapportRepository rapportRepository;

    @Autowired
    private DonRepository donRepository;

    @Autowired
    private CollecteRepository collecteRepository;

    @Autowired
    private DistributionRepository distributionRepository;

    // ─────────────────────────────────────────────
    //  RÉCUPÉRER PAR ID
    // ─────────────────────────────────────────────
    public Administrateur recupererParId(int id) {
        return administrateurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Administrateur non trouvé avec id : " + id));
    }

    @Transactional
    public void rattacherAssociation(int idBenef, int idAssoc) {
        Utilisateur uBenef = utilisateurRepository.findById(idBenef)
                .orElseThrow(() -> new RuntimeException("Bénéficiaire non trouvé"));

        Utilisateur uAssoc = utilisateurRepository.findById(idAssoc)
                .orElseThrow(() -> new RuntimeException("Association non trouvée"));

        if (!(uBenef instanceof Beneficiaire) || !(uAssoc instanceof Association)) {
            throw new RuntimeException("Les types d'utilisateurs ne correspondent pas au rattachement");
        }

        Beneficiaire benef = (Beneficiaire) uBenef;
        Association assoc = (Association) uAssoc;

        benef.setAssociation(assoc);

        utilisateurRepository.saveAndFlush(benef);

        System.out.println("Rattachement réussi : " + benef.getNom() + " -> " + assoc.getNomAssociation());
    }

    @Transactional
    public void detacherAssociation(int idBenef) {
        Utilisateur uBenef = utilisateurRepository.findById(idBenef)
                .orElseThrow(() -> new RuntimeException("Bénéficiaire non trouvé"));

        if (!(uBenef instanceof Beneficiaire)) {
            throw new RuntimeException("L'utilisateur n'est pas un bénéficiaire");
        }

        Beneficiaire benef = (Beneficiaire) uBenef;
        benef.setAssociation(null); // 🔓 On casse le lien

        utilisateurRepository.saveAndFlush(benef);
        System.out.println("Débranchement réussi pour le bénéficiaire : " + benef.getNom());
    }

    // ─────────────────────────────────────────────
    //  VALIDER COMPTE
    // ─────────────────────────────────────────────
    public Utilisateur validerCompte(int idAdmin, int idUtilisateur) {
        Administrateur admin = recupererParId(idAdmin);
        Utilisateur u = utilisateurRepository.findById(idUtilisateur)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec id : " + idUtilisateur));
        admin.validerCompte(u);
        return utilisateurRepository.save(u);
    }

    // ─────────────────────────────────────────────
    //  REFUSER COMPTE
    // ─────────────────────────────────────────────
    public Utilisateur refuserCompte(int idAdmin, int idUtilisateur) {
        Administrateur admin = recupererParId(idAdmin);
        Utilisateur u = utilisateurRepository.findById(idUtilisateur)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec id : " + idUtilisateur));
        admin.refuserCompte(u);
        return utilisateurRepository.save(u);
    }

    // ─────────────────────────────────────────────
    //  SUSPENDRE COMPTE
    // ─────────────────────────────────────────────
    public Utilisateur suspendreCompte(int idAdmin, int idUtilisateur) {
        Administrateur admin = recupererParId(idAdmin);
        Utilisateur u = utilisateurRepository.findById(idUtilisateur)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec id : " + idUtilisateur));
        admin.suspendreCompte(u);
        return utilisateurRepository.save(u);
    }

    // ─────────────────────────────────────────────
    //  GÉNÉRER RAPPORT
    // ─────────────────────────────────────────────
    public Rapport genererRapport(int idAdmin, Rapport rapport) {
        Administrateur admin = recupererParId(idAdmin);
        rapport.setAdministrateur(admin);
        Rapport rapportGenere = admin.genererRapport(rapport);
        return rapportRepository.save(rapportGenere);
    }

    // ─────────────────────────────────────────────
    //  CONSULTER STATISTIQUES
    // ─────────────────────────────────────────────
    public java.util.Map<String, Object> consulterStatistiques() {
        long totalUtilisateurs  = utilisateurRepository.count();
        long totalDons          = donRepository.count();
        long totalCollectes     = collecteRepository.count();
        long totalDistributions = distributionRepository.count();

        double totalCollecteKg = collecteRepository.findAll()
                .stream()
                .mapToDouble(c -> c.getDon().getQuantiteKg())
                .sum();

        double totalDistribueKg = distributionRepository.findAll()
                .stream()
                .mapToDouble(Distribution::getQuantiteDistribueeKg)
                .sum();

        return java.util.Map.of(
                "totalUtilisateurs",  totalUtilisateurs,
                "totalDons",          totalDons,
                "totalCollectes",     totalCollectes,
                "totalDistributions", totalDistributions,
                "totalCollecteKg",    totalCollecteKg,
                "totalDistribueKg",   totalDistribueKg
        );
    }

    // ─────────────────────────────────────────────
    //  TOUS LES ADMINISTRATEURS
    // ─────────────────────────────────────────────
    public List<Administrateur> recupererTous() {
        return administrateurRepository.findAll();
    }
}