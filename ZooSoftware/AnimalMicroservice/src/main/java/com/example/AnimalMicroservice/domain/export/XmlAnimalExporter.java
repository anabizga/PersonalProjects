package com.example.AnimalMicroservice.domain.export;

import java.nio.charset.StandardCharsets;
import java.util.List;

public class XmlAnimalExporter implements AnimalExporter {
    @Override
    public byte[] export(List<?> data) {
        if (data == null || data.isEmpty()) return new byte[0];

        StringBuilder sb = new StringBuilder();
        sb.append("<items>\n");
        for (Object obj : data) {
            sb.append("  <item>\n");
            var fields = obj.getClass().getDeclaredFields();
            for (var field : fields) {
                field.setAccessible(true);
                try {
                    Object value = field.get(obj);
                    sb.append("    <").append(field.getName()).append(">")
                            .append(value != null ? value.toString() : "")
                            .append("</").append(field.getName()).append(">\n");
                } catch (Exception e) {
                    sb.append("    <").append(field.getName()).append(">ERROR</").append(field.getName()).append(">\n");
                }
            }
            sb.append("  </item>\n");
        }
        sb.append("</items>");
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    @Override
    public String getFileExtension() {
        return ".xml";
    }
}
