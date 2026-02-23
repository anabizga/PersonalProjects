package com.example.AnimalMicroservice.controller;

import com.example.AnimalMicroservice.domain.dto.ExemplarDto;
import com.example.AnimalMicroservice.service.ExemplarService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/exemplare")
public class ExemplarController {

    private final ExemplarService exemplarService;

    public ExemplarController(ExemplarService exemplarService) {
        this.exemplarService = exemplarService;
    }

    @GetMapping
    public List<ExemplarDto> getAllExemplare() {
        return exemplarService.getAllExemplare();
    }

    @GetMapping("/{id}")
    public ExemplarDto getExemplarById(@PathVariable int id) {
        return exemplarService.getExemplarById(id);
    }

    @PostMapping
    public ExemplarDto addExemplar(@RequestBody ExemplarDto dto) {
        return exemplarService.addExemplar(dto);
    }

    @DeleteMapping("/{id}")
    public void deleteExemplar(@PathVariable int id) {
        exemplarService.deleteExemplar(id);
    }

    @GetMapping("/by-specie-id")
    public List<ExemplarDto> getExemplareBySpecieId(@RequestParam Long specieId) {
        return exemplarService.getExemplareBySpecieId(specieId);
    }

    @GetMapping("/by-specie-categorie")
    public List<ExemplarDto> getExemplareBySpecieCategorie(@RequestParam String categorie) {
        return exemplarService.getExemplareBySpecieCategorie(categorie);
    }

    @GetMapping("/by-specie-nume")
    public List<ExemplarDto> getExemplareBySpecieNume(@RequestParam String nume) {
        return exemplarService.getExemplareBySpecieNume(nume);
    }

    @PutMapping("/{id}")
    public ExemplarDto updateExemplar(@PathVariable int id, @RequestBody ExemplarDto dto) {
        return exemplarService.updateExemplar(id, dto);
    }

}
