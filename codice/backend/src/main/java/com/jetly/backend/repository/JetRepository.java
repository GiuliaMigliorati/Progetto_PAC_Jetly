package com.jetly.backend.repository;

import com.jetly.backend.model.Aeroporto;
import com.jetly.backend.model.Jet;
import com.jetly.backend.model.Utente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JetRepository extends JpaRepository<Jet, String> {
    List<Jet> findByAeroportoBase(Aeroporto aeroportoBase);
    
    @org.springframework.data.jpa.repository.Query("SELECT j FROM Jet j WHERE j.modello.numPasseggeri >= :passengers AND j.modello.autonomia >= :distance")
    List<Jet> findSuitableJets(int passengers, double distance);

    List<Jet> findByIdProprietario(Utente utente);
}
