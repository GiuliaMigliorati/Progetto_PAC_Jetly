package com.jetly.backend.repository;

import com.jetly.backend.model.Aeroporto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AeroportoRepository extends JpaRepository<Aeroporto, String> {
    java.util.List<Aeroporto> findByCittaNomeIgnoreCase(String cityName);
}
