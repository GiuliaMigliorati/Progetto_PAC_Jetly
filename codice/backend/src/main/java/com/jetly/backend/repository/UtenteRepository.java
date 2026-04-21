package com.jetly.backend.repository;

import com.jetly.backend.model.Utente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UtenteRepository extends JpaRepository<Utente, String> {
    java.util.Optional<Utente> findByMail(String mail);
}
