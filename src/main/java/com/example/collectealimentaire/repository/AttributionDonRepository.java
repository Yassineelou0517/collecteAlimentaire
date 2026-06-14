package com.example.collectealimentaire.repository;

import com.example.collectealimentaire.model.AttributionDon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AttributionDonRepository extends JpaRepository<AttributionDon, Integer> {

    List<AttributionDon> findByDon_IdDon(int idDon);

    List<AttributionDon> findByAssociation_IdUtilisateur(int idAssociation);

    // Attributions triées par priorité décroissante
    List<AttributionDon> findAllByOrderByPrioriteDesc();

    // Vérifier si un don est déjà attribué à une association
    boolean existsByDon_IdDonAndAssociation_IdUtilisateur(int idDon, int idAssociation);
}