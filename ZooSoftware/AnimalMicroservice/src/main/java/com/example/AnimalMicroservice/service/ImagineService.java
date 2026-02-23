package com.example.AnimalMicroservice.service;

import com.example.AnimalMicroservice.domain.adapter.EntityAdaper;
import com.example.AnimalMicroservice.domain.Exemplar;
import com.example.AnimalMicroservice.domain.Imagine;
import com.example.AnimalMicroservice.domain.dto.ImagineDto;
import com.example.AnimalMicroservice.repository.ExemplarRepository;
import com.example.AnimalMicroservice.repository.ImagineRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.stream.Collectors;
import java.util.List;

@Service
public class ImagineService {
    private final ImagineRepository repository;
    private final ExemplarRepository exemplarRepository;
    private final EntityAdaper<Imagine, ImagineDto> imagineAdapter;

    public ImagineService(ImagineRepository repository, ExemplarRepository exemplarRepository, EntityAdaper<Imagine, ImagineDto> imagineAdapter) {
        this.repository = repository;
        this.exemplarRepository = exemplarRepository;
        this.imagineAdapter = imagineAdapter;
    }

    public List<ImagineDto> getAllImagini() {
        return repository.findAll().stream()
                .map(imagineAdapter::toDto)
                .collect(Collectors.toList());
    }

    public ImagineDto getImagineById(int id) {
        return repository.findById(id)
                .map(imagineAdapter::toDto)
                .orElseThrow(() -> new IllegalArgumentException("Imaginea nu există."));
    }

    public ImagineDto addImagine(ImagineDto dto) {
        if (dto.getExemplarId() == -1) {
            throw new IllegalArgumentException("ExemplarId nu poate fi null.");
        }

        Exemplar exemplar = exemplarRepository.findById(dto.getExemplarId())
                .orElseThrow(() -> new RuntimeException("Exemplarul nu a fost găsit"));

        Imagine imagine = imagineAdapter.toEntity(dto);
        imagine.setExemplar(exemplar);

        return imagineAdapter.toDto(repository.save(imagine));
    }

    public void deleteImagine(int id) {
        if (!repository.existsById(id)) {
            throw new IllegalArgumentException("Imaginea nu există.");
        }
        repository.deleteById(id);
    }

    public List<ImagineDto> getImaginiByExemplarId(Long exemplarId) {
        return repository.findByExemplarId(exemplarId).stream()
                .map(imagineAdapter::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deleteImaginiByExemplarId(Long exemplarId) {
        repository.deleteByExemplarId(exemplarId);
    }

    public ImagineDto getImagineByUrl(String url) {
        Optional<Imagine> imagine = repository.findByUrl(url);
        return imagine.map(imagineAdapter::toDto)
                .orElseThrow(() -> new IllegalArgumentException("Imaginea nu există cu acest URL."));
    }
}
