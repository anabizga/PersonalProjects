package com.example.AnimalMicroservice.domain.dto;

import com.example.AnimalMicroservice.domain.Exemplar;
import com.example.AnimalMicroservice.domain.Specie;

public class ExemplarExportDto {
    private String numeExemplar;
    private Integer varsta;
    private Float greutate;
    private String locatie;

    private String numeSpecie;
    private String categorie;
    private String alimentatie;
    private String habitat;

    public ExemplarExportDto(Exemplar exemplar, Specie specie) {
        this.numeExemplar = exemplar.getNume();
        this.varsta = exemplar.getVarsta();
        this.greutate = exemplar.getGreutate();
        this.locatie = exemplar.getLocatie();

        this.numeSpecie = specie.getNume();
        this.categorie = specie.getCategorie();
        this.alimentatie = specie.getAlimentatie();
        this.habitat = specie.getHabitat();
    }

    public String getNumeExemplar() {
        return numeExemplar;
    }

    public void setNumeExemplar(String numeExemplar) {
        this.numeExemplar = numeExemplar;
    }

    public Integer getVarsta() {
        return varsta;
    }

    public void setVarsta(Integer varsta) {
        this.varsta = varsta;
    }

    public Float getGreutate() {
        return greutate;
    }

    public void setGreutate(Float greutate) {
        this.greutate = greutate;
    }

    public String getLocatie() {
        return locatie;
    }

    public void setLocatie(String locatie) {
        this.locatie = locatie;
    }

    public String getNumeSpecie() {
        return numeSpecie;
    }

    public void setNumeSpecie(String numeSpecie) {
        this.numeSpecie = numeSpecie;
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
}
