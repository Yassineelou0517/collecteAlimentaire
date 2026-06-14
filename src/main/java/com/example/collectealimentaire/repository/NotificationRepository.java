package com.example.collectealimentaire.repository;

import com.example.collectealimentaire.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Integer> {

    List<Notification> findByDestinataire_IdUtilisateur(int idDestinataire);

    List<Notification> findByDestinataire_IdUtilisateurAndLue(int idDestinataire, boolean lue);

    List<Notification> findByTypeNotif(String typeNotif);
}