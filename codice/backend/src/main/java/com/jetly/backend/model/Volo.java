package com.jetly.backend.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "VOLI")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Volo {
    @Id
    String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "iata_partenza", referencedColumnName = "codiceIATA")
    Aeroporto IATApartenza;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "iata_arrivo", referencedColumnName = "codiceIATA")
    Aeroporto IATAarrivo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "jet_id", referencedColumnName = "id")
    Jet jet;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    Utente utente;

    @Column(name = "data")
    LocalDateTime data;

    @Column(name = "durata")
    double durata;

    @Column(name = "costo")
    double costo;

    @Column(name = "posti")
    int posti;
}