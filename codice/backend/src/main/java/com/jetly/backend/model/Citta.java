package com.jetly.backend.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "CITTA")
public class Citta {
    @Id
    private String nome;

    @OneToMany(mappedBy = "citta", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Aeroporto> aeroporti;
}

