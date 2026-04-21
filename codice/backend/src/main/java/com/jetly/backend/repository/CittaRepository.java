package com.jetly.backend.repository;

import com.jetly.backend.model.Citta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CittaRepository extends JpaRepository<Citta, String> {
}
