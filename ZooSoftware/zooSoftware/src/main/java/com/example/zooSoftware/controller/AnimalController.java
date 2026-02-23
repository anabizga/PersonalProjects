package com.example.zooSoftware.controller;

import com.example.zooSoftware.model.ImagineDto;
import com.example.zooSoftware.model.SpecieDto;
import com.example.zooSoftware.model.ExemplarDto;
import com.example.zooSoftware.model.StatisticaDto;
import com.example.zooSoftware.controller.service.AnimalService;
import org.apache.poi.util.Units;
import org.apache.poi.xwpf.usermodel.Document;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Base64;
import java.util.List;

@RestController
@RequestMapping("/animals")
public class AnimalController {

    private final AnimalService animalService;

    public AnimalController(AnimalService animalService) {
        this.animalService = animalService;
    }

    @GetMapping("/specii")
    public List<SpecieDto> getSpecii(@RequestParam(required = false) String sortBy
    ) {
        boolean noFilters = (sortBy == null || sortBy.isEmpty());

        if (noFilters) {
            return animalService.getAllSpecii();
        } else {
            return animalService.getSortedSpecii(sortBy);
        }
    }

    @PostMapping("/specii")
    public SpecieDto addSpecie(@RequestBody SpecieDto specieDto) {
        return animalService.addSpecie(specieDto);
    }

    @DeleteMapping("/specii/{id}")
    public void deleteSpecie(@PathVariable int id) {
        animalService.deleteSpecie(id);
    }

    @GetMapping("/exemplare")
    public List<ExemplarDto> getAllExemplare() {
        return animalService.getAllExemplare();
    }

    @PostMapping("/exemplare")
    public ExemplarDto addExemplar(@RequestBody ExemplarDto exemplarDto) {
        return animalService.addExemplar(exemplarDto);
    }

    @DeleteMapping("/exemplare/{id}")
    public void deleteExemplar(@PathVariable int id) {
        animalService.deleteExemplar(id);
    }

    @GetMapping("/specii/{id}")
    public SpecieDto getSpecieById(@PathVariable int id) {
        return animalService.getSpecieById(id);
    }

    @GetMapping("/imagini/by-exemplar-id")
    public List<ImagineDto> getImaginiByExemplarId(@RequestParam Long exemplarId) {
        return animalService.getImaginiByExemplarId(exemplarId);
    }

    @GetMapping("/specii/filtrate")
    public List<SpecieDto> filterSpecii(
            @RequestParam(required = false) String nume,
            @RequestParam(required = false) String categorie,
            @RequestParam(required = false) String alimentatie,
            @RequestParam(required = false) String habitat
    ) {
        return animalService.filterSpecii(nume, categorie, alimentatie, habitat);
    }

    @GetMapping("/specii/cautare")
    public List<SpecieDto> searchSpecii(@RequestParam String keyword) {
        return animalService.searchSpecii(keyword);
    }

    @PutMapping("/specii/{id}")
    public SpecieDto updateSpecie(@PathVariable int id, @RequestBody SpecieDto specieDto) {
        return animalService.updateSpecie(id, specieDto);
    }

    @PutMapping("/exemplare/{id}")
    public ExemplarDto updateExemplar(@PathVariable int id, @RequestBody ExemplarDto exemplarDto) {
        return animalService.updateExemplar(id, exemplarDto);
    }

    @PostMapping("/imagini")
    public ImagineDto addImagine(@RequestBody ImagineDto dto) {
        return animalService.saveImagine(dto.getUrl(), dto.getExemplarId());
    }

    @DeleteMapping("/imagini/{id}")
    public void deleteImagine(@PathVariable Long id) {
        animalService.deleteImagine(id);
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportExemplare(@RequestParam String format) {
        byte[] data = animalService.exportExemplareWithSpecii(format);
        String extension = switch (format.toLowerCase()) {
            case "csv" -> ".csv";
            case "doc" -> ".doc";
            case "json" -> ".json";
            case "xml" -> ".xml";
            default -> "";
        };
        String filename = "exemplare" + extension;
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }


    @GetMapping("/statistici")
    public ResponseEntity<List<StatisticaDto>> getStatistici() {
        return ResponseEntity.ok(animalService.getAllStatistici());
    }

    @PostMapping("/statistici/export-imagini")
    public ResponseEntity<byte[]> exportStatisticiCuImagini(@RequestBody List<String> base64Images) {
        try (XWPFDocument doc = new XWPFDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            for (String base64 : base64Images) {
                byte[] imgBytes = Base64.getDecoder().decode(base64.split(",")[1]);
                XWPFParagraph p = doc.createParagraph();
                XWPFRun run = p.createRun();
                try (InputStream is = new ByteArrayInputStream(imgBytes)) {
                    run.addPicture(is, Document.PICTURE_TYPE_PNG, "chart.png", Units.toEMU(400), Units.toEMU(300));
                }
            }
            doc.write(out);
            return ResponseEntity.ok()
                    .header("Content-Disposition", "attachment; filename=statistici.docx")
                    .body(out.toByteArray());
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }


}
