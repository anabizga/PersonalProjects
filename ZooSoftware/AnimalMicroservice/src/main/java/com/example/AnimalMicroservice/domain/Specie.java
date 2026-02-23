package com.example.AnimalMicroservice.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "specie")
public class Specie {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String nume;
    private String categorie;
    private String alimentatie;
    private String habitat;
    private Float varsta_medie;

    public Specie(int id, String nume, String categorie, String alimentatie, String habitat, Float varstaMedie) {
        this.id = id;
        this.nume = nume;
        this.categorie = categorie;
        this.alimentatie = alimentatie;
        this.habitat = habitat;
        this.varsta_medie = varstaMedie;
    }

    public Specie() {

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

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        this.categorie = categorie;
    }

    public String getAlimentatie() {
        return alimentatie;
    }

    public void setAlimentatie(String alimentatie) {
        this.alimentatie = alimentatie;
    }

    public String getHabitat() {
        return habitat;
    }

    public void setHabitat(String habitat) {
        this.habitat = habitat;
    }

    public Float getVarsta_medie() {
        return varsta_medie;
    }

    public void setVarsta_medie(Float varsta_medie) {
        this.varsta_medie = varsta_medie;
    }
}
