package com.example.UserMicroservice.service;

import com.example.UserMicroservice.domain.Email.EmailObserver;
import com.example.UserMicroservice.domain.Email.UserChangeNotifier;
import com.example.UserMicroservice.domain.Utilizator;
import com.example.UserMicroservice.domain.dto.ContactDTO;
import com.example.UserMicroservice.domain.dto.LoginRequestDTO;
import com.example.UserMicroservice.domain.dto.UtilizatorCuContacteDTO;
import com.example.UserMicroservice.domain.dto.UtilizatorDTO;
import com.example.UserMicroservice.repository.UtilizatorRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UtilizatorService {

    private final UtilizatorRepository utilizatorRepository;
    private final ContactService contactService;
    private final UserChangeNotifier notifier = UserChangeNotifier.getInstance();
    private final EmailObserver emailObserver;

    @PostConstruct
    public void initObserver() {
        notifier.addObserver(emailObserver);
    }

    public List<UtilizatorDTO> getAllUtilizatori() {
        return utilizatorRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public Optional<UtilizatorDTO> login(LoginRequestDTO loginRequest) {
        return utilizatorRepository.findByUsername(loginRequest.getUsername())
                .filter(u -> u.getParola().equals(loginRequest.getParola()))
                .map(this::mapToDTO);
    }

    public UtilizatorDTO save(UtilizatorDTO utilizatorDTO) {
        Utilizator utilizator = mapToEntity(utilizatorDTO);
        return mapToDTO(utilizatorRepository.save(utilizator));
    }

    public UtilizatorDTO updateUtilizator(Integer id, UtilizatorDTO utilizatorDTO) {
        Utilizator utilizatorExistent = utilizatorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilizatorul nu a fost găsit"));

        utilizatorExistent.setUsername(utilizatorDTO.getUsername());
        utilizatorExistent.setParola(utilizatorDTO.getParola());
        utilizatorExistent.setTipUtilizator(utilizatorDTO.getTipUtilizator());
        utilizatorExistent.setNume(utilizatorDTO.getNume());
        utilizatorExistent.setPrenume(utilizatorDTO.getPrenume());

        Utilizator utilizatorSalvat = utilizatorRepository.save(utilizatorExistent);
        UtilizatorDTO rezultatDTO = mapToDTO(utilizatorSalvat);

        UtilizatorCuContacteDTO dtoCuContacte = new UtilizatorCuContacteDTO();
        dtoCuContacte.setUtilizator(rezultatDTO);
        List<ContactDTO> contacte = contactService.getContactsForUser(id);
        dtoCuContacte.setContacte(contacte);

        notifier.userUpdated(dtoCuContacte);

        return rezultatDTO;
    }

    private Utilizator mapToEntity(UtilizatorDTO utilizatorDTO) {
        return Utilizator.builder()
                .idUtilizator(utilizatorDTO.getIdUtilizator())
                .username(utilizatorDTO.getUsername())
                .tipUtilizator(utilizatorDTO.getTipUtilizator())
                .nume(utilizatorDTO.getNume())
                .prenume(utilizatorDTO.getPrenume())
                .parola(utilizatorDTO.getParola())
                .build();
    }


    public void delete(Integer idUtilizator) {
        utilizatorRepository.deleteById(idUtilizator);
    }

    private UtilizatorDTO mapToDTO(Utilizator utilizator) {
        return UtilizatorDTO.builder()
                .idUtilizator(utilizator.getIdUtilizator())
                .username(utilizator.getUsername())
                .tipUtilizator(utilizator.getTipUtilizator())
                .nume(utilizator.getNume())
                .prenume(utilizator.getPrenume())
                .parola(utilizator.getParola())
                .build();
    }
}

