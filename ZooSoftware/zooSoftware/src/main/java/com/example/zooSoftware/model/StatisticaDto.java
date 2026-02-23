package com.example.zooSoftware.model;

public class StatisticaDto {
    private String nume;
    private Number valoare;

    public StatisticaDto(String nume, Number valoare) {
        this.nume = nume;
        this.valoare = valoare;
    }

    public String getNume() {
        return nume;
    }

    public void setNume(String nume) {
        this.nume = nume;
    }

    public Number getValoare() {
        return valoare;
    }

    public void setValoare(Number valoare) {
        this.valoare = valoare;
    }

    @Override
    public String toString() {
        return nume + ": " + valoare;
    }
}

