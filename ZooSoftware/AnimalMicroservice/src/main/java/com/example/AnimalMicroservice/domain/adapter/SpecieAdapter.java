package com.example.AnimalMicroservice.domain.adapter;

import com.example.AnimalMicroservice.domain.Specie;
import com.example.AnimalMicroservice.domain.dto.SpecieDto;
import org.springframework.stereotype.Component;

@Component
public class SpecieAdapter implements EntityAdaper<Specie, SpecieDto> {
    @Override
    public Specie toEntity(SpecieDto dto) {
        Specie specie = new Specie();
        specie.setNume(dto.getNume());
        specie.setCategorie(dto.getCategorie());
        specie.setAlimentatie(dto.getAlimentatie());
        specie.setHabitat(dto.getHabitat());
        specie.setVarsta_medie(dto.getVarstaMedie());
        return specie;
    }

    @Override
    public SpecieDto toDto(Specie specie) {
        SpecieDto dto = new SpecieDto();
        dto.setId(specie.getId());
        dto.setNume(specie.getNume());
        dto.setCategorie(specie.getCategorie());
        dto.setAlimentatie(specie.getAlimentatie());
        dto.setHabitat(specie.getHabitat());
        dto.setVarstaMedie(specie.getVarsta_medie());
        return dto;
    }
}