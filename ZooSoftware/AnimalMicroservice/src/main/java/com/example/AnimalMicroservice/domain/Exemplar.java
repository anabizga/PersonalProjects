package com.example.AnimalMicroservice.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "exemplar")
public class Exemplar {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String nume;
    private Float greutate;
    private Integer varsta;
    private String locatie;

    @ManyToOne
    @JoinColumn(name = "ID_specie")
    private Specie specie;

    public Exemplar(int id, String nume, Float greutate, Integer varsta, String locatie, Specie specie) {
        this.id = id;
        this.nume = nume;
        this.greutate = greutate;
        this.varsta = varsta;
        this.locatie = locatie;
        this.specie = specie;
    }

    public Exemplar() {

    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNume() {
        return nume;
    }

    public void setNume(String nume) {
        this.nume = nume;
    }

    public Float getGreutate() {
        return greutate;
    }

    public void setGreutate(Float greutate) {
        this.greutate = greutate;
    }

    public Integer getVarsta() {
        return varsta;
    }

    public void setVarsta(Integer varsta) {
        this.varsta = varsta;
    }

    public String getLocatie() {
        return locatie;
    }

    public void setLocatie(String locatie) {
        this.locatie = locatie;
    }

    public Specie getSpecie() {
        return specie;
    }

    public void setSpecie(Specie specie) {
        this.specie = specie;
    }
}
