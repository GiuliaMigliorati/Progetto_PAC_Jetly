package com.jetly.backend.repository;

import com.jetly.backend.model.ModelloJet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ModelloJetRepository extends JpaRepository<ModelloJet, String> {
}
