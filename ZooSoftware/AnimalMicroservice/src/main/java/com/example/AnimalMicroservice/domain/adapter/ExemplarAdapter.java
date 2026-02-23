package com.example.AnimalMicroservice.domain.adapter;

import com.example.AnimalMicroservice.domain.Exemplar;
import com.example.AnimalMicroservice.domain.dto.ExemplarDto;
import org.springframework.stereotype.Component;

@Component
public class ExemplarAdapter implements EntityAdaper<Exemplar, ExemplarDto> {
    @Override
    public Exemplar toEntity(ExemplarDto dto) {
        Exemplar exemplar = new Exemplar();
        exemplar.setNume(dto.getNume());
        exemplar.setGreutate(dto.getGreutate());
        exemplar.setVarsta(dto.getVarsta());
        exemplar.setLocatie(dto.getLocatie());
        return exemplar;
    }

    @Override
    public ExemplarDto toDto(Exemplar exemplar) {
        ExemplarDto dto = new ExemplarDto();
        dto.setId(exemplar.getId());
        dto.setNume(exemplar.getNume());
        dto.setGreutate(exemplar.getGreutate());
        dto.setVarsta(exemplar.getVarsta());
        dto.setLocatie(exemplar.getLocatie());
        dto.setSpecieId(exemplar.getSpecie() != null ? exemplar.getSpecie().getId() : null);
        return dto;
    }
}
