package com.example.AnimalMicroservice.service;

import com.example.AnimalMicroservice.domain.adapter.EntityAdaper;
import com.example.AnimalMicroservice.domain.Exemplar;
import com.example.AnimalMicroservice.domain.Specie;
import com.example.AnimalMicroservice.domain.dto.ExemplarDto;
import com.example.AnimalMicroservice.repository.ExemplarRepository;
import com.example.AnimalMicroservice.repository.SpecieRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ExemplarService {
    private final ExemplarRepository repository;
    private final SpecieRepository specieRepository;
    private final EntityAdaper<Exemplar, ExemplarDto> exemplarAdapter;

    public ExemplarService(ExemplarRepository repository, SpecieRepository specieRepository, EntityAdaper<Exemplar, ExemplarDto> exemplarAdapter) {
        this.repository = repository;
        this.specieRepository = specieRepository;
        this.exemplarAdapter = exemplarAdapter;
    }

    public List<ExemplarDto> getAllExemplare() {
        return repository.findAll().stream()
                .map(exemplarAdapter::toDto)
                .collect(Collectors.toList());
    }

    public ExemplarDto getExemplarById(int id) {
        return repository.findById(id)
                .map(exemplarAdapter::toDto)
                .orElseThrow(() -> new IllegalArgumentException("Exemplarul nu există."));
    }

    public ExemplarDto addExemplar(ExemplarDto dto) {
        Exemplar entity = exemplarAdapter.toEntity(dto);

        if (dto.getSpecieId() != null) {
            Specie specie = specieRepository.findById(dto.getSpecieId())
                    .orElseThrow(() -> new RuntimeException("Specia nu a fost găsită"));
            entity.setSpecie(specie);
        } else {
            throw new IllegalArgumentException("SpecieId nu poate fi null la adăugare.");
        }

        Exemplar saved = repository.save(entity);
        return exemplarAdapter.toDto(saved);
    }


    public void deleteExemplar(int id) {
        if (!repository.existsById(id)) {
            throw new IllegalArgumentException("Exemplarul nu există.");
        }
        repository.deleteById(id);
    }

    public List<ExemplarDto> getExemplareBySpecieId(Long specieId) {
        return repository.findBySpecieId(specieId).stream()
                .map(exemplarAdapter::toDto)
                .collect(Collectors.toList());
    }

    public List<ExemplarDto> getExemplareBySpecieCategorie(String categorie) {
        return repository.findBySpecieCategorie(categorie).stream()
                .map(exemplarAdapter::toDto)
                .collect(Collectors.toList());
    }

    public List<ExemplarDto> getExemplareBySpecieNume(String numeSpecie) {
        return repository.findBySpecieNume(numeSpecie).stream()
                .map(exemplarAdapter::toDto)
                .collect(Collectors.toList());
    }

    public ExemplarDto updateExemplar(int id, ExemplarDto dto) {
        Optional<Exemplar> optional = repository.findById(id);
        if (optional.isEmpty()) {
            throw new RuntimeException("Exemplarul cu ID-ul " + id + " nu a fost găsit.");
        }

        Exemplar exemplar = optional.get();
        Specie specie = specieRepository.findById(dto.getSpecieId())
                .orElseThrow(() -> new RuntimeException("Specia nu a fost găsită"));
        exemplar.setNume(dto.getNume());
        exemplar.setSpecie(specie);
        exemplar.setVarsta(dto.getVarsta());
        exemplar.setGreutate(dto.getGreutate());
        exemplar.setLocatie(dto.getLocatie());

        Exemplar updated = repository.save(exemplar);
        return exemplarAdapter.toDto(updated);
    }

}