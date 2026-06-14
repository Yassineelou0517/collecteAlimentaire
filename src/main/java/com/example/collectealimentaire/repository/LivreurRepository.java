package com.example.collectealimentaire.repository;

import com.example.collectealimentaire.model.Livreur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LivreurRepository extends JpaRepository<Livreur, Integer> {

    List<Livreur> findByDisponible(boolean disponible);

    List<Livreur> findAllByOrderByChargeTravailAsc();

    List<Livreur> findByCapaciteKgGreaterThanEqual(double capacite);
}