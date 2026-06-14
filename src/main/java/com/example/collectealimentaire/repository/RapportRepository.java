package com.example.collectealimentaire.repository;

import com.example.collectealimentaire.model.Rapport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface RapportRepository extends JpaRepository<Rapport, Integer> {

    List<Rapport> findByAdministrateur_IdUtilisateur(int idAdministrateur);

    List<Rapport> findByTypeRapport(String typeRapport);

    List<Rapport> findByPeriodeDebutGreaterThanEqualAndPeriodeFinLessThanEqual(
            Date debut, Date fin);
}