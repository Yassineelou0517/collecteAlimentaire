package com.example.collectealimentaire.repository;

import com.example.collectealimentaire.model.AideAlimentaire;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AideAlimentaireRepository extends JpaRepository<AideAlimentaire, Integer> {

    List<AideAlimentaire> findByBeneficiaire_IdUtilisateur(int idBeneficiaire);

    List<AideAlimentaire> findByDistribution_IdDistribution(int idDistribution);

    List<AideAlimentaire> findByConfirmationReception(boolean confirmationReception);

    List<AideAlimentaire> findByBeneficiaire_IdUtilisateurOrderByDateLivraisonDesc(int idBeneficiaire);
}