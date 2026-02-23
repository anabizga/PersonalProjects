package com.example.zooSoftware.controller.service;

import com.example.zooSoftware.model.ExemplarDto;
import com.example.zooSoftware.model.ImagineDto;
import com.example.zooSoftware.model.SpecieDto;
import com.example.zooSoftware.model.StatisticaDto;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnimalService {

    private final RestTemplate restTemplate;
    private final String animalServiceUrl = "http://localhost:8081/api";

    public AnimalService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public List<SpecieDto> getAllSpecii() {
        SpecieDto[] specii = restTemplate.getForObject(animalServiceUrl + "/specii", SpecieDto[].class);
        return Arrays.asList(specii);
    }

    public SpecieDto addSpecie(SpecieDto specieDto) {
        return restTemplate.postForObject(animalServiceUrl + "/specii", specieDto, SpecieDto.class);
    }

    public void deleteSpecie(int id) {
        restTemplate.delete(animalServiceUrl + "/specii/" + id);
    }

    public List<ExemplarDto> getAllExemplare() {
        ExemplarDto[] exemplare = restTemplate.getForObject(animalServiceUrl + "/exemplare", ExemplarDto[].class);
        return Arrays.asList(exemplare);
    }

    public ExemplarDto addExemplar(ExemplarDto exemplarDto) {
        return restTemplate.postForObject(animalServiceUrl + "/exemplare", exemplarDto, ExemplarDto.class);
    }

    public void deleteExemplar(int id) {
        restTemplate.delete(animalServiceUrl + "/exemplare/" + id);
    }

    public SpecieDto getSpecieById(int id) {
        return restTemplate.getForObject(animalServiceUrl + "/specii/" + id, SpecieDto.class);
    }

    public List<ImagineDto> getImaginiByExemplarId(Long exemplarId) {
        ImagineDto[] imagini = restTemplate.getForObject(animalServiceUrl + "/imagini/by-exemplar-id?exemplarId=" + exemplarId, ImagineDto[].class);
        return Arrays.asList(imagini);
    }

    public List<SpecieDto> getSortedSpecii(String sortBy) {
        if (sortBy == null || sortBy.isBlank()) {
            return getAllSpecii();
        }

        String url = animalServiceUrl + "/specii/sort?column=" + sortBy;
        SpecieDto[] specii = restTemplate.getForObject(url, SpecieDto[].class);
        return Arrays.asList(specii);
    }


    public List<SpecieDto> filterSpecii(String nume, String categorie, String alimentatie, String habitat) {
        List<SpecieDto> specii = getAllSpecii();

        if (nume != null && !nume.isEmpty()) {
            specii = specii.stream()
                    .filter(s -> s.getNume().toLowerCase().contains(nume.toLowerCase()))
                    .toList();
        }

        if (categorie != null && !categorie.isEmpty()) {
            specii = specii.stream()
                    .filter(s -> s.getCategorie().equalsIgnoreCase(categorie))
                    .toList();
        }

        if (alimentatie != null && !alimentatie.isEmpty()) {
            specii = specii.stream()
                    .filter(s -> s.getAlimentatie().equalsIgnoreCase(alimentatie))
                    .toList();
        }

        if (habitat != null && !habitat.isEmpty()) {
            specii = specii.stream()
                    .filter(s -> s.getHabitat().equalsIgnoreCase(habitat))
                    .toList();
        }

        return specii;
    }

    public List<SpecieDto> searchSpecii(String keyword) {
        List<SpecieDto> specii = getAllSpecii();
        String lowerKeyword = keyword.toLowerCase();

        return specii.stream()
                .filter(s -> s.getNume().toLowerCase().contains(lowerKeyword)
                        || s.getCategorie().toLowerCase().contains(lowerKeyword))
                .toList();
    }

    public SpecieDto updateSpecie(int id, SpecieDto specieDto) {
        HttpEntity<SpecieDto> request = new HttpEntity<>(specieDto);
        ResponseEntity<SpecieDto> response = restTemplate.exchange(
                animalServiceUrl + "/specii/" + id,
                HttpMethod.PUT,
                request,
                SpecieDto.class
        );
        return response.getBody();
    }

    public ExemplarDto updateExemplar(int id, ExemplarDto exemplarDto) {
        HttpEntity<ExemplarDto> request = new HttpEntity<>(exemplarDto);
        ResponseEntity<ExemplarDto> response = restTemplate.exchange(
                animalServiceUrl + "/exemplare/" + id,
                HttpMethod.PUT,
                request,
                ExemplarDto.class
        );
        return response.getBody();
    }

    public ImagineDto saveImagine(String url, int exemplarId) {
        ImagineDto dto = new ImagineDto();
        dto.setUrl(url);
        dto.setExemplarId(exemplarId);

        return restTemplate.postForObject(
                animalServiceUrl + "/imagini",
                dto,
                ImagineDto.class
        );
    }

    public byte[] exportExemplareWithSpecii(String format) {
        String url = animalServiceUrl + "/specii/export?format=" + format;

        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(List.of(MediaType.APPLICATION_OCTET_STREAM));

        HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

        ResponseEntity<byte[]> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                requestEntity,
                byte[].class
        );

        return response.getBody();
    }

    public void deleteImagine(Long id) {
        restTemplate.delete(animalServiceUrl + "/imagini/" + id);
    }

    public List<StatisticaDto> getAllStatistici() {
        List<SpecieDto> specii = getAllSpecii();
        List<ExemplarDto> exemplare = getAllExemplare();

        List<StatisticaDto> statistici = new ArrayList<>();

        // 1. Număr exemplare pe specie
        Map<String, Long> nrPeSpecie = exemplare.stream()
                .collect(Collectors.groupingBy(
                        e -> specii.stream().filter(s -> s.getId() == e.getSpecieId()).findFirst().map(SpecieDto::getNume).orElse("necunoscut"),
                        Collectors.counting()
                ));
        nrPeSpecie.forEach((nume, nr) -> statistici.add(new StatisticaDto("Nr exemplare - " + nume, nr)));

        // 2. Vârsta medie pe specie
        Map<String, Double> varstaMedie = exemplare.stream()
                .collect(Collectors.groupingBy(
                        e -> specii.stream().filter(s -> s.getId() == e.getSpecieId()).findFirst().map(SpecieDto::getNume).orElse("necunoscut"),
                        Collectors.averagingInt(ExemplarDto::getVarsta)
                ));
        varstaMedie.forEach((nume, medie) -> statistici.add(new StatisticaDto("Vârstă medie - " + nume, medie)));

        // 3. Greutatea medie pe specie
        Map<String, Double> greutateMedie = exemplare.stream()
                .collect(Collectors.groupingBy(
                        e -> specii.stream().filter(s -> s.getId() == e.getSpecieId()).findFirst().map(SpecieDto::getNume).orElse("necunoscut"),
                        Collectors.averagingDouble(e -> e.getGreutate() != null ? e.getGreutate() : 0.0)
                ));
        greutateMedie.forEach((nume, medie) -> statistici.add(new StatisticaDto("Greutate medie - " + nume, medie)));

        return statistici;
    }

}
