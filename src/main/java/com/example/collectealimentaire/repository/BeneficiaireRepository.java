package com.example.collectealimentaire.repository;

import com.example.collectealimentaire.model.Beneficiaire;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BeneficiaireRepository extends JpaRepository<Beneficiaire, Integer> {

    List<Beneficiaire> findByAssociation_IdUtilisateur(int idAssociation);

    List<Beneficiaire> findAllByOrderByScorePrioriteDesc();
}