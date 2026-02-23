package com.example.AnimalMicroservice.controller;

import com.example.AnimalMicroservice.domain.dto.SpecieDto;
import com.example.AnimalMicroservice.domain.export.ExporterFactory;
import com.example.AnimalMicroservice.service.SpecieService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/specii")
public class SpecieController {

    private final SpecieService specieService;

    public SpecieController(SpecieService specieService) {
        this.specieService = specieService;
    }

    @GetMapping
    public List<SpecieDto> getAllSpecii() {
        return specieService.getAllSpecii();
    }

    @GetMapping("/{id}")
    public SpecieDto getSpecieById(@PathVariable int id) {
        return specieService.getSpecieById(id);
    }

    @PostMapping
    public SpecieDto addSpecie(@RequestBody SpecieDto dto) {
        return specieService.addSpecie(dto);
    }

    @DeleteMapping("/{id}")
    public void deleteSpecie(@PathVariable int id) {
        specieService.deleteSpecie(id);
    }

    @GetMapping("/filter")
    public List<SpecieDto> filterSpecii(@RequestParam String criteriu, @RequestParam String valoare) {
        return specieService.filterSpecii(criteriu, valoare);
    }

    @GetMapping("/sort")
    public List<SpecieDto> sortSpecii(@RequestParam String column) {
        return specieService.sortSpecii(column);
    }

    @PutMapping("/{id}")
    public SpecieDto updateSpecie(@PathVariable int id, @RequestBody SpecieDto dto) {
        return specieService.updateSpecie(id, dto);
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportExemplare(@RequestParam String format) {
        byte[] data = specieService.exportExemplareWithSpecii(format);
        String filename = "exemplare" + ExporterFactory.getExporter(format).getFileExtension();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(data);
    }

}
