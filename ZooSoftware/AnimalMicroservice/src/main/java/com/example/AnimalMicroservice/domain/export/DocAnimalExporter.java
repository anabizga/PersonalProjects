package com.example.AnimalMicroservice.domain.export;

import java.nio.charset.StandardCharsets;
import java.util.List;

public class DocAnimalExporter implements AnimalExporter {
    @Override
    public byte[] export(List<?> data) {
        if (data == null || data.isEmpty()) return new byte[0];

        StringBuilder sb = new StringBuilder();
        sb.append("ANIMALE EXPORTATE\n====================\n\n");

        for (Object obj : data) {
            var fields = obj.getClass().getDeclaredFields();
            for (var field : fields) {
                field.setAccessible(true);
                try {
                    Object value = field.get(obj);
                    sb.append(field.getName()).append(": ")
                            .append(value != null ? value.toString() : "").append("\n");
                } catch (Exception e) {
                    sb.append(field.getName()).append(": ERROR\n");
                }
            }
            sb.append("\n--------------------\n\n");
        }

        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public String getFileExtension() {
        return ".docx";
    }
}
