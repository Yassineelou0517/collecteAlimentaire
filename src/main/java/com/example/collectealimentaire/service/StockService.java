package com.example.collectealimentaire.service;

import com.example.collectealimentaire.model.Association;
import com.example.collectealimentaire.model.Stock;
import com.example.collectealimentaire.repository.AssociationRepository;
import com.example.collectealimentaire.repository.StockRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class StockService {

    @Autowired
    private StockRepository stockRepository;

    @Autowired
    private AssociationRepository associationRepository;

    // ─────────────────────────────────────────────
    //  CRÉER UN STOCK
    // ─────────────────────────────────────────────
    public Stock creer(int idAssociation, Stock stock) {
        Association association = associationRepository.findById(idAssociation)
                .orElseThrow(() -> new RuntimeException("Association non trouvée avec id : " + idAssociation));

        stock.setAssociation(association);
        stock.setDateMAJ(new Date());
        return stockRepository.save(stock);
    }

    // ─────────────────────────────────────────────
    //  RÉCUPÉRER PAR ID
    // ─────────────────────────────────────────────
    public Stock recupererParId(int id) {
        return stockRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Stock non trouvé avec id : " + id));
    }

    // ─────────────────────────────────────────────
    //  RÉCUPÉRER PAR ASSOCIATION
    // ─────────────────────────────────────────────
    public List<Stock> recupererParAssociation(int idAssociation) {
        return stockRepository.findByAssociation_IdUtilisateur(idAssociation);
    }

    // ─────────────────────────────────────────────
    //  RÉCUPÉRER PAR TYPE ALIMENT
    // ─────────────────────────────────────────────
    public List<Stock> recupererParTypeAliment(String typeAliment) {
        return stockRepository.findByTypeAliment(typeAliment);
    }

    // ─────────────────────────────────────────────
    //  METTRE À JOUR LA QUANTITÉ
    // ─────────────────────────────────────────────
    public Stock mettreAJour(int id, double quantite) {
        Stock stock = recupererParId(id);

        double nouvelleQuantite = stock.getQuantiteDisponibleKg() + quantite;
        if (nouvelleQuantite < 0) {
            throw new RuntimeException("Stock insuffisant. Disponible : "
                    + stock.getQuantiteDisponibleKg() + " kg");
        }

        stock.mettreAJour(quantite);
        return stockRepository.save(stock);
    }

    // ─────────────────────────────────────────────
    //  VÉRIFIER SEUIL D'ALERTE
    // ─────────────────────────────────────────────
    public boolean verifierSeuil(int id) {
        Stock stock = recupererParId(id);
        return stock.verifierSeuil();
    }

    // ─────────────────────────────────────────────
    //  RÉCUPÉRER QUANTITÉ DISPONIBLE
    // ─────────────────────────────────────────────
    public double getQuantite(int id) {
        Stock stock = recupererParId(id);
        return stock.getQuantite();
    }

    // ─────────────────────────────────────────────
    //  STOCKS EN ALERTE
    // ─────────────────────────────────────────────
    public List<Stock> stocksEnAlerte() {
        return stockRepository.findAll()
                .stream()
                .filter(Stock::verifierSeuil)
                .toList();
    }

    // ─────────────────────────────────────────────
    //  MODIFIER SEUIL D'ALERTE
    // ─────────────────────────────────────────────
    public Stock modifierSeuil(int id, double nouveauSeuil) {
        Stock stock = recupererParId(id);
        stock.setSeuilAlerte(nouveauSeuil);
        stock.setDateMAJ(new Date());
        return stockRepository.save(stock);
    }

    // ─────────────────────────────────────────────
    //  TOUS LES STOCKS
    // ─────────────────────────────────────────────
    public List<Stock> recupererTous() {
        return stockRepository.findAll();
    }

    // ─────────────────────────────────────────────
    //  SUPPRIMER
    // ─────────────────────────────────────────────
    public void supprimer(int id) {
        stockRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Stock non trouvé avec id : " + id));
        stockRepository.deleteById(id);
    }
}