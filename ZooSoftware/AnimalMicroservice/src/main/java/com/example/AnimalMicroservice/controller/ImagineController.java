package com.example.AnimalMicroservice.controller;

import com.example.AnimalMicroservice.domain.dto.ImagineDto;
import com.example.AnimalMicroservice.service.ImagineService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/imagini")
public class ImagineController {

    private final ImagineService imagineService;

    public ImagineController(ImagineService imagineService) {
        this.imagineService = imagineService;
    }

    @GetMapping
    public List<ImagineDto> getAllImagini() {
        return imagineService.getAllImagini();
    }

    @GetMapping("/{id}")
    public ImagineDto getImagineById(@PathVariable int id) {
        return imagineService.getImagineById(id);
    }

    @PostMapping
    public ImagineDto addImagine(@RequestBody ImagineDto dto) {
        return imagineService.addImagine(dto);
    }

    @DeleteMapping("/{id}")
    public void deleteImagine(@PathVariable int id) {
        imagineService.deleteImagine(id);
    }

    @GetMapping("/by-exemplar-id")
    public List<ImagineDto> getImaginiByExemplarId(@RequestParam Long exemplarId) {
        return imagineService.getImaginiByExemplarId(exemplarId);
    }

    @DeleteMapping("/by-exemplar-id")
    public void deleteImaginiByExemplarId(@RequestParam Long exemplarId) {
        imagineService.deleteImaginiByExemplarId(exemplarId);
    }

    @GetMapping("/by-url")
    public ImagineDto getImagineByUrl(@RequestParam String url) {
        return imagineService.getImagineByUrl(url);
    }
}

