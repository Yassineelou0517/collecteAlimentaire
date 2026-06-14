package com.example.collectealimentaire.repository;

import com.example.collectealimentaire.enums.StatutDon;
import com.example.collectealimentaire.model.Don;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DonRepository extends JpaRepository<Don, Integer> {

    List<Don> findByDonateur_IdUtilisateur(int idDonateur);

    List<Don> findByStatut(StatutDon statut);

    List<Don> findByTypeAliment(String typeAliment);

    // Dons triés par urgence décroissante
    List<Don> findAllByOrderByScoreUrgenceDesc();
}