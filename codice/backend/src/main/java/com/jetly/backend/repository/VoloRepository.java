package com.jetly.backend.repository;

import com.jetly.backend.model.Jet;
import com.jetly.backend.model.Volo;
import com.jetly.backend.model.Utente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface VoloRepository extends JpaRepository<Volo, String> {
    List<Volo> findByJetAndDataBetween(Jet jet, LocalDateTime start, LocalDateTime end);
    List<Volo> findByJet(Jet jet);
    List<Volo> findByUtente(Utente utente);
}
