package com.example.AnimalMicroservice.service;

import com.example.AnimalMicroservice.domain.Exemplar;
import com.example.AnimalMicroservice.domain.dto.ExemplarExportDto;
import com.example.AnimalMicroservice.domain.dto.SpecieDto;
import com.example.AnimalMicroservice.domain.adapter.EntityAdaper;
import com.example.AnimalMicroservice.domain.export.ExporterFactory;
import com.example.AnimalMicroservice.repository.ExemplarRepository;
import com.example.AnimalMicroservice.repository.SpecieRepository;
import com.example.AnimalMicroservice.domain.Specie;
import org.springframework.stereotype.Service;

import java.util.List;

import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class SpecieService {
    private final SpecieRepository specieRepository;
    private final ExemplarRepository exemplarRepository;
    private final EntityAdaper<Specie, SpecieDto> specieFactory;

    public SpecieService(SpecieRepository repository, ExemplarRepository exemplarRepository, EntityAdaper<Specie, SpecieDto> specieFactory) {
        this.specieRepository = repository;
        this.exemplarRepository = exemplarRepository;
        this.specieFactory = specieFactory;
    }

    public List<SpecieDto> getAllSpecii() {
        return specieRepository.findAll().stream()
                .map(specieFactory::toDto)
                .collect(Collectors.toList());
    }

    public SpecieDto getSpecieById(int id) {
        return specieRepository.findById(id)
                .map(specieFactory::toDto)
                .orElseThrow(() -> new IllegalArgumentException("Specia nu există."));
    }

    public SpecieDto addSpecie(SpecieDto dto) {
        Specie entity = specieFactory.toEntity(dto);
        return specieFactory.toDto(specieRepository.save(entity));
    }

    public void deleteSpecie(int id) {
        if (!specieRepository.existsById(id)) {
            throw new IllegalArgumentException("Specia nu există.");
        }
        specieRepository.deleteById(id);
    }

    public List<SpecieDto> filterSpecii(String criteriu, String valoare) {
        List<Specie> specii;
        switch (criteriu.toLowerCase()) {
            case "specie":
                specii = specieRepository.findByNume(valoare);
                break;
            case "alimentatie":
                specii = specieRepository.findByAlimentatie(valoare);
                break;
            case "habitat":
                specii = specieRepository.findByHabitat(valoare);
                break;
            default:
                throw new IllegalArgumentException("Criteriu invalid.");
        }
        return specii.stream()
                .map(specieFactory::toDto)
                .collect(Collectors.toList());
    }

    public List<SpecieDto> sortSpecii(String column) {
        List<Specie> specii;
        switch (column.toLowerCase()) {
            case "nume", "name", "nombre":
                specii = specieRepository.findAllByOrderByNumeAsc();
                break;
            case "alimentatie", "alimentación", "diet":
                specii = specieRepository.findAllByOrderByAlimentatieAsc();
                break;
            default:
                throw new IllegalArgumentException("Coloana invalidă.");
        }
        return specii.stream()
                .map(specieFactory::toDto)
                .collect(Collectors.toList());
    }

    public byte[] exportExemplareWithSpecii(String format) {
        List<Exemplar> exemplare = exemplarRepository.findAll();
        List<Specie> specii = specieRepository.findAll();

        List<ExemplarExportDto> exportDtos = exemplare.stream()
                .map(exemplar -> {
                    Specie specie = specii.stream()
                            .filter(s -> s.getId() == exemplar.getSpecie().getId())
                            .findFirst()
                            .orElse(new Specie());
                    return new ExemplarExportDto(exemplar, specie);
                })
                .collect(Collectors.toList());

        return ExporterFactory.getExporter(format).export(exportDtos);
    }

    public boolean existsByName(String nume) {
        return specieRepository.existsByNume(nume);
    }

    public SpecieDto updateSpecie(int id, SpecieDto dto) {
        Optional<Specie> optional = specieRepository.findById(id);
        if (optional.isEmpty()) {
            throw new RuntimeException("Specia cu ID-ul " + id + " nu a fost găsită.");
        }

        Specie specie = optional.get();
        specie.setNume(dto.getNume());
        specie.setCategorie(dto.getCategorie());
        specie.setAlimentatie(dto.getAlimentatie());
        specie.setHabitat(dto.getHabitat());
        specie.setVarsta_medie(dto.getVarstaMedie());

        Specie updated = specieRepository.save(specie);
        return specieFactory.toDto(updated);
    }

}
