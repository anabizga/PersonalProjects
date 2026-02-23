package com.example.AnimalMicroservice.domain.dto;

public class ImagineDto {
    private int id;
    private String url;
    private Integer exemplarId;

    public ImagineDto(int id, String url, Integer exemplarId) {
        this.id = id;
        this.url = url;
        this.exemplarId = exemplarId;
    }

    public ImagineDto() {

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

    public Integer getExemplarId() {
        return exemplarId;
    }

    public void setExemplarId(Integer exemplarId) {
        this.exemplarId = exemplarId;
    }
}
