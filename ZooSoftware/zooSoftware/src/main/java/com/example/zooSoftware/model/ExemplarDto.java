package com.example.zooSoftware.model;

public class ExemplarDto {
    private int id;
    private String nume;
    private Float greutate;
    private Integer varsta;
    private String locatie;
    private int specieId;

    public ExemplarDto(int id, String nume, Float greutate, Integer varsta, String locatie, int specieId) {
        this.id = id;
        this.nume = nume;
        this.greutate = greutate;
        this.varsta = varsta;
        this.locatie = locatie;
        this.specieId = specieId;
    }

    public ExemplarDto() {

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

    public int getSpecieId() {
        return specieId;
    }

    public void setSpecieId(int specieId) {
        this.specieId = specieId;
    }
}
