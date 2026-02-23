package com.example.AnimalMicroservice.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "imagine")
public class Imagine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    private String url;

    @ManyToOne
    @JoinColumn(name = "id_exemplar")
    private Exemplar exemplar;

    public Imagine(int id, String url, Exemplar exemplar) {
        this.id = id;
        this.url = url;
        this.exemplar = exemplar;
    }

    public Imagine() {

    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public Exemplar getExemplar() {
        return exemplar;
    }

    public void setExemplar(Exemplar exemplar) {
        this.exemplar = exemplar;
    }
}