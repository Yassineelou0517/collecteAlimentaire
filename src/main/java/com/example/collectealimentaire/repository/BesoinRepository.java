package com.example.collectealimentaire.repository;

import com.example.collectealimentaire.model.Besoin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BesoinRepository extends JpaRepository<Besoin, Integer> {

    List<Besoin> findByBeneficiaire_IdUtilisateur(int idBeneficiaire);

    List<Besoin> findByTypeAliment(String typeAliment);

    // Besoins triés par urgence décroissante
    List<Besoin> findAllByOrderByUrgenceDesc();
}