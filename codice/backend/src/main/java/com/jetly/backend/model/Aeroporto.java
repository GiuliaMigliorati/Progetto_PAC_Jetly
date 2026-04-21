package com.jetly.backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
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
@Table(name = "AEROPORTI")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Aeroporto {
    @Id
    String codiceIATA;
    String nome;
    Double latitudine;
    Double longitudine;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "citta", referencedColumnName = "nome")
    @JsonIgnore
    private Citta citta;

    @OneToMany(mappedBy = "aeroportoBase", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @ToString.Exclude
    @JsonIgnore
    private List<Jet> jets;

    @OneToMany(mappedBy = "IATApartenza", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @ToString.Exclude
    @JsonIgnore
    private List<Volo> voliPartenza;

    @OneToMany(mappedBy = "IATAarrivo", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @ToString.Exclude
    @JsonIgnore
    private List<Volo> voliArrivo;

}