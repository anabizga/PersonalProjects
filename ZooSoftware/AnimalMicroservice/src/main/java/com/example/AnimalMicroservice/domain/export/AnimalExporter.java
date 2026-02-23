package com.example.AnimalMicroservice.domain.export;
import java.util.List;

public interface AnimalExporter {
    byte[] export(List<?> data);
    String getFileExtension();
}
