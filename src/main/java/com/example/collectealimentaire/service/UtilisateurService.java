package com.example.collectealimentaire.service;

import com.example.collectealimentaire.enums.StatutCompte;
import com.example.collectealimentaire.enums.TypeUtilisateur;
import com.example.collectealimentaire.model.*;
import com.example.collectealimentaire.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class UtilisateurService {

    @Autowired
    private UtilisateurRepository repository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public Utilisateur inscrire(Utilisateur u) {
        // FIX #29: Vérifier si l'email est déjà pris avant d'insérer (unicité email)
        if (repository.findByEmail(u.getEmail()).isPresent()) {
            throw new RuntimeException("Un compte avec cet email existe déjà.");
        }

        u.setDateCreation(new Date());
        u.setStatutCompte(StatutCompte.EN_ATTENTE);
        u.setMotDePasse(passwordEncoder.encode(u.getMotDePasse()));

        TypeUtilisateur type = u.getTypeUtilisateur();

        if (type == null) {
            throw new RuntimeException("Le type d'utilisateur est obligatoire.");
        }

        switch (type) {

            case BENEFICIAIRE -> {
                Beneficiaire b = new Beneficiaire();
                copierChampsCommuns(u, b);
                if (u instanceof Beneficiaire benef) {
                    b.setNombrePersonnes(benef.getNombrePersonnes());
                    b.setIdSocial(benef.getIdSocial());
                    // FIX #30: Protection NPE si nombrePersonnes est null
                    b.setScorePriorite(benef.getNombrePersonnes() != null ? benef.getNombrePersonnes() * 10 : 0);
                }
                return repository.save(b);
            }

            case ASSOCIATION -> {
                Association a = new Association();
                copierChampsCommuns(u, a);
                if (u instanceof Association assoc) {
                    a.setNomAssociation(assoc.getNomAssociation());
                    a.setZoneAction(assoc.getZoneAction());
                    a.setCapaciteStockageKg(assoc.getCapaciteStockageKg());
                }
                return repository.save(a);
            }

            case DONATEUR -> {
                Donateur d = new Donateur();
                copierChampsCommuns(u, d);
                if (u instanceof Donateur don) {
                    d.setTypeDonateur(don.getTypeDonateur());
                }
                return repository.save(d);
            }

            case LIVREUR -> {
                Livreur l = new Livreur();
                copierChampsCommuns(u, l);
                if (u instanceof Livreur liv) {
                    l.setTypeVehicule(liv.getTypeVehicule());
                    l.setCapaciteKg(liv.getCapaciteKg());
                    l.setDisponible(true);
                    l.setChargeTravail(0);
                }
                return repository.save(l);
            }

            case ADMINISTRATEUR -> {
                Administrateur admin = new Administrateur();
                copierChampsCommuns(u, admin);
                if (u instanceof Administrateur a) {
                    admin.setNiveauAcces(a.getNiveauAcces());
                }
                return repository.save(admin);
            }

            default -> throw new RuntimeException("Type d'utilisateur inconnu : " + type);
        }
    }

    public Utilisateur seConnecter(String email, String mdp) {
        Utilisateur u = repository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Email introuvable."));

        if (u.getStatutCompte() != StatutCompte.VALIDE) {
            throw new RuntimeException("Compte non validé. Statut : " + u.getStatutCompte());
        }

        if (!passwordEncoder.matches(mdp, u.getMotDePasse())) {
            throw new RuntimeException("Mot de passe incorrect.");
        }

        // FIX #31: Ordre important — vérifier les sous-classes AVANT la classe mère.
        // Sinon Utilisateur ne matchera jamais les instanceof suivants.
        if (u instanceof Administrateur) u.setTypeUtilisateur(TypeUtilisateur.ADMINISTRATEUR);
        else if (u instanceof Donateur) u.setTypeUtilisateur(TypeUtilisateur.DONATEUR);
        else if (u instanceof Beneficiaire) u.setTypeUtilisateur(TypeUtilisateur.BENEFICIAIRE);
        else if (u instanceof Livreur) u.setTypeUtilisateur(TypeUtilisateur.LIVREUR);
        else if (u instanceof Association) u.setTypeUtilisateur(TypeUtilisateur.ASSOCIATION);

        return u;
    }

    public Utilisateur modifierProfilComplet(int id, String nom, String prenom, String email,
                                             String tel, String adresse,
                                             String ancienMdp, String nouveauMdp) {
        Utilisateur u = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec id : " + id));

        if (nom     != null && !nom.isBlank())     u.setNom(nom);
        if (prenom  != null && !prenom.isBlank())  u.setPrenom(prenom);
        if (email   != null && !email.isBlank()) {
            // FIX #29 (suite): Vérifier que le nouvel email n'est pas déjà utilisé par un autre utilisateur
            Optional<Utilisateur> existing = repository.findByEmail(email);
            if (existing.isPresent() && !existing.get().getIdUtilisateur().equals(id)) {
                throw new RuntimeException("Cet email est déjà utilisé par un autre compte.");
            }
            u.setEmail(email);
        }
        if (tel     != null && !tel.isBlank())     u.setTelephone(tel);
        if (adresse != null && !adresse.isBlank()) u.setAdresse(adresse);

        if (nouveauMdp != null && !nouveauMdp.isBlank()) {
            if (ancienMdp == null || !passwordEncoder.matches(ancienMdp, u.getMotDePasse())) {
                throw new RuntimeException("L'ancien mot de passe est incorrect.");
            }
            u.setMotDePasse(passwordEncoder.encode(nouveauMdp));
        }

        return repository.save(u);
    }

    public List<Utilisateur> recupererTous() {
        return repository.findAll();
    }

    public Optional<Utilisateur> recupererParId(int id) {
        return repository.findById(id);
    }

    public void changerStatut(int id, StatutCompte nouveauStatut) {
        Utilisateur u = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec id : " + id));
        u.setStatutCompte(nouveauStatut);
        repository.save(u);
    }

    public void seDeconnecter(int id) {
        // Gestion côté frontend (suppression du token JWT)
    }

    public void supprimerUtilisateur(int id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Utilisateur non trouvé avec id : " + id);
        }
        repository.deleteById(id);
    }

    private void copierChampsCommuns(Utilisateur source, Utilisateur cible) {
        cible.setNom(source.getNom());
        cible.setPrenom(source.getPrenom());
        cible.setEmail(source.getEmail());
        cible.setMotDePasse(source.getMotDePasse());
        cible.setTelephone(source.getTelephone());
        cible.setAdresse(source.getAdresse());
        cible.setTypeUtilisateur(source.getTypeUtilisateur());
        cible.setDateCreation(source.getDateCreation());
        cible.setStatutCompte(source.getStatutCompte());
    }
}
