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
@Table(name = "JETS")
public class Jet {
    @Id
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_proprietario", referencedColumnName = "id")
    private Utente idProprietario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "modello_nome", referencedColumnName = "nome")
    private ModelloJet modello;

    @Column(name = "paga_pilota")
    private Double pagaPilota;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aeroporto_base", referencedColumnName = "codiceIATA")
    private Aeroporto aeroportoBase;

    @Column(name = "status")
    private String status = "AVAILABLE";

    @OneToMany(mappedBy = "jet", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @ToString.Exclude
    @JsonIgnore
    private List<Volo> voli;
}
