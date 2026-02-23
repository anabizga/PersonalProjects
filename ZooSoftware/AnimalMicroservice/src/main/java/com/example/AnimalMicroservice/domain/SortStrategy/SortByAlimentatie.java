package com.example.AnimalMicroservice.domain.SortStrategy;

import com.example.AnimalMicroservice.domain.dto.SpecieDto;

import java.util.List;
import java.util.Comparator;
import java.util.stream.Collectors;

public class SortByAlimentatie implements SpecieSortStrategy {
    @Override
    public List<SpecieDto> sort(List<SpecieDto> list) {
        return list.stream()
                .sorted(Comparator.comparing(SpecieDto::getAlimentatie))
                .collect(Collectors.toList());
    }
}

