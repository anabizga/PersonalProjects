package com.example.UserMicroservice.domain;

import jakarta.persistence.*;
import lombok.Builder;

@Entity
@Table(name = "utilizator")
@Builder
public class Utilizator {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idUtilizator;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String parola;

    @Column(nullable = false)
    private String tipUtilizator;

    @Column(nullable = false)
    private String nume;

    @Column(nullable = false)
    private String prenume;

    public Utilizator(Integer idUtilizator, String username, String parola, String tipUtilizator, String nume, String prenume) {
        this.idUtilizator = idUtilizator;
        this.username = username;
        this.parola = parola;
        this.tipUtilizator = tipUtilizator;
        this.nume = nume;
        this.prenume = prenume;
    }

    public Utilizator(String username, String parola, String tipUtilizator, String nume, String prenume) {
        this.username = username;
        this.parola = parola;
        this.tipUtilizator = tipUtilizator;
        this.nume = nume;
        this.prenume = prenume;
    }

    public Utilizator() {

    }

    public Integer getIdUtilizator() {
        return idUtilizator;
    }

    public void setIdUtilizator(Integer idUtilizator) {
        this.idUtilizator = idUtilizator;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getParola() {
        return parola;
    }

    public void setParola(String parola) {
        this.parola = parola;
    }

    public String getTipUtilizator() {
        return tipUtilizator;
    }

    public void setTipUtilizator(String tipUtilizator) {
        this.tipUtilizator = tipUtilizator;
    }

    public String getNume() {
        return nume;
    }

    public void setNume(String nume) {
        this.nume = nume;
    }

    public String getPrenume() {
        return prenume;
    }

    public void setPrenume(String prenume) {
        this.prenume = prenume;
    }
}
