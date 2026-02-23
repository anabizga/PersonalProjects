package com.example.AnimalMicroservice.domain.SortStrategy;

import com.example.AnimalMicroservice.domain.dto.SpecieDto;

import java.util.List;

public interface SpecieSortStrategy {
    List<SpecieDto> sort(List<SpecieDto> list);
}
