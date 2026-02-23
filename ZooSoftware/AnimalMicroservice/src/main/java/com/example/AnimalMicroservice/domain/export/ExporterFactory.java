package com.example.AnimalMicroservice.domain.export;

public class ExporterFactory {
    public static AnimalExporter getExporter(String format) {
        return switch (format.toLowerCase()) {
            case "csv" -> new CsvAnimalExporter();
            case "json" -> new JsonAnimalExporter();
            case "xml" -> new XmlAnimalExporter();
            case "doc", "docx" -> new DocAnimalExporter();
            default -> throw new IllegalArgumentException("Format necunoscut: " + format);
        };
    }
}