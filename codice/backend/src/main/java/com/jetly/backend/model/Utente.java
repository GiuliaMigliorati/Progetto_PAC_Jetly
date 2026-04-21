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
public class Utente {
    @Id
    String id;

    @Column(name = "tipo")
    boolean tipo;

    @Column(name = "nome")
    String nome;

    @Column(name = "cognome")
    String cognome;

    @Column(name = "mail")
    String mail;

    @Column(name = "hash")
    String hash;

    @OneToMany(mappedBy = "idProprietario", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @ToString.Exclude
    @JsonIgnore
    private List<Jet> jets;

    @OneToMany(mappedBy = "utente", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @ToString.Exclude
    @JsonIgnore
    private List<Volo> voli;
}
