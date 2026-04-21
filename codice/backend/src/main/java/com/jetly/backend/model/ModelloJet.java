package com.jetly.backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "MODELLO")
public class ModelloJet {
    @Id
    private String nome;

    @Column(name = "num_passeggeri")
    private Integer numPasseggeri;

    @Column(name = "capacita_stiva")
    private Double capacitaStiva;

    @Column(name = "consumo")
    private Double consumo;

    @Column(name = "autonomia")
    private Double autonomia;

    @Column(name = "valore")
    private Double valore;

    @Column(name = "velocita")
    private Double velocita;

    @OneToMany(mappedBy = "modello", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @ToString.Exclude
    @JsonIgnore
    private List<Jet> jets;
}
