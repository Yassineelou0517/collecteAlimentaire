package com.example.collectealimentaire.config;

import com.example.collectealimentaire.enums.StatutCompte;
import com.example.collectealimentaire.enums.TypeUtilisateur;
import com.example.collectealimentaire.model.Administrateur;
import com.example.collectealimentaire.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UtilisateurRepository repository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (repository.findByEmail("admin@test.com").isEmpty()) {
            Administrateur admin = new Administrateur();
            admin.setNom("Admin");
            admin.setPrenom("Système");
            admin.setEmail("admin@test.com");
            admin.setMotDePasse(passwordEncoder.encode("root"));
            admin.setStatutCompte(StatutCompte.VALIDE);
            admin.setTypeUtilisateur(TypeUtilisateur.ADMINISTRATEUR);
            admin.setNiveauAcces(1);  // FIX #23: niveauAcces était null → NPE possible

            repository.save(admin);
            // FIX #24: Le message disait "admin123" mais le mot de passe est "root"
            System.out.println("✅ Compte Admin créé : admin@test.com / root");
        }
    }
}
