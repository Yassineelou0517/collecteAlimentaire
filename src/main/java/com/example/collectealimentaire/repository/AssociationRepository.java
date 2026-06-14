package com.example.collectealimentaire.repository;

import com.example.collectealimentaire.model.Association;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AssociationRepository extends JpaRepository<Association, Integer> {

    List<Association> findByZoneAction(String zoneAction);

    List<Association> findByNomAssociationContaining(String nom);
}