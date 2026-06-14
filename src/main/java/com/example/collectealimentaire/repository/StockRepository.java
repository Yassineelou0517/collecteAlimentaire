package com.example.collectealimentaire.repository;

import com.example.collectealimentaire.model.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockRepository extends JpaRepository<Stock, Integer> {

    List<Stock> findByAssociation_IdUtilisateur(int idAssociation);

    List<Stock> findByTypeAliment(String typeAliment);

    List<Stock> findByQuantiteDisponibleKgLessThanEqual(double seuil);

    List<Stock> findByAssociation_IdUtilisateurAndTypeAliment(int idAssociation, String typeAliment);

    Stock findByTypeAlimentAndAssociation_IdUtilisateur(String typeAliment, int idAssociation);
}