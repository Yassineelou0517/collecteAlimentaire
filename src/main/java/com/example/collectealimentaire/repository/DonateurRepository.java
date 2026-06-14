package com.example.collectealimentaire.repository;

import com.example.collectealimentaire.enums.TypeDonateur;
import com.example.collectealimentaire.model.Donateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DonateurRepository extends JpaRepository<Donateur, Integer> {

    List<Donateur> findByTypeDonateur(TypeDonateur typeDonateur);
}