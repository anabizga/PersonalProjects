package com.example.zooSoftware.model;

public class ImagineDto {
    private int id;
    private String url;
    private int exemplarId;

    public ImagineDto(int id, String url, int exemplarId) {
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

    public int getExemplarId() {
        return exemplarId;
    }

    public void setExemplarId(int exemplarId) {
        this.exemplarId = exemplarId;
    }
}
