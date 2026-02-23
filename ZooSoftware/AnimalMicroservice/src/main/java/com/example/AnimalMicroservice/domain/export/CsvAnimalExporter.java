package com.example.AnimalMicroservice.domain.export;

import java.nio.charset.StandardCharsets;
import java.util.List;

public class CsvAnimalExporter implements AnimalExporter {
    @Override
    public byte[] export(List<?> data) {
        if (data == null || data.isEmpty()) return new byte[0];

        StringBuilder sb = new StringBuilder();
        var fields = data.get(0).getClass().getDeclaredFields();

        for (var field : fields) {
            sb.append(field.getName()).append(",");
        }
        sb.deleteCharAt(sb.length() - 1).append("\n");

        for (Object obj : data) {
            for (var field : fields) {
                field.setAccessible(true);
                try {
                    Object value = field.get(obj);
                    sb.append(value != null ? value.toString() : "").append(",");
                } catch (IllegalAccessException e) {
                    sb.append("ERROR,");
                }
            }
            sb.deleteCharAt(sb.length() - 1).append("\n");
        }

        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public String getFileExtension() {
        return ".csv";
    }
}

