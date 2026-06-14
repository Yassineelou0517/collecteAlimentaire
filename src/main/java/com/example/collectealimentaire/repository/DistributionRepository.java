package com.example.collectealimentaire.repository;

import com.example.collectealimentaire.enums.StatutDistribution;
import com.example.collectealimentaire.model.Distribution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DistributionRepository extends JpaRepository<Distribution, Integer> {

    List<Distribution> findByAssociation_IdUtilisateur(int idAssociation);

    List<Distribution> findByStatut(StatutDistribution statut);

    @Query("SELECT d FROM Distribution d JOIN d.beneficiaires b WHERE b.idUtilisateur = :idUser")
    List<Distribution> findByBeneficiaireUtilisateurId(@Param("idUser") int idUser);


    Optional<Distribution> findByCollecte_IdCollecte(int idCollecte);

}