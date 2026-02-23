package com.example.AnimalMicroservice.domain.export;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;

public class JsonAnimalExporter implements AnimalExporter {
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public byte[] export(List<?> data) {
        try {
            return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(data);
        } catch (Exception e) {
            throw new RuntimeException("Eroare la export JSON", e);
        }
    }

    @Override
    public String getFileExtension() {
        return ".json";
    }
}