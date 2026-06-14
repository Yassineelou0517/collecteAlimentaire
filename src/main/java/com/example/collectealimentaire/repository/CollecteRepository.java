package com.example.collectealimentaire.repository;

import com.example.collectealimentaire.enums.StatutCollecte;
import com.example.collectealimentaire.model.Collecte;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CollecteRepository extends JpaRepository<Collecte, Integer> {

    List<Collecte> findByStatut(StatutCollecte statut);

    List<Collecte> findByLivreurIsNull();

    List<Collecte> findByLivreur_IdUtilisateur(int idLivreur);

    List<Collecte> findByLivreurIsNullAndDon_LocalisationContainingIgnoreCase(String ville);

    /**
     * Missions de livraison sans don lié (créées par DistributionService.livrer() pour stocks manuels).
     * On les identifie par le fait qu'elles sont PLANIFIEE, sans livreur, et sans don.
     */
    @Query("SELECT c FROM Collecte c WHERE c.livreur IS NULL AND c.don IS NULL AND c.statut = 'PLANIFIEE'")
    List<Collecte> findMissionsLivraisonSansDon();

    Optional<Collecte> findByDon_IdDon(int idDon);
}