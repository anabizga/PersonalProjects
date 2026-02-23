package com.example.AnimalMicroservice.domain.adapter;

import com.example.AnimalMicroservice.domain.Imagine;
import com.example.AnimalMicroservice.domain.dto.ImagineDto;
import org.springframework.stereotype.Component;

@Component
public class ImagineAdapter implements EntityAdaper<Imagine, ImagineDto> {
    @Override
    public Imagine toEntity(ImagineDto dto) {
        Imagine imagine = new Imagine();
        imagine.setUrl(dto.getUrl());
        return imagine;
    }

    @Override
    public ImagineDto toDto(Imagine imagine) {
        ImagineDto dto = new ImagineDto();
        dto.setId(imagine.getId());
        dto.setUrl(imagine.getUrl());
        dto.setExemplarId(imagine.getExemplar() != null ? imagine.getExemplar().getId() : null);
        return dto;
    }
}
