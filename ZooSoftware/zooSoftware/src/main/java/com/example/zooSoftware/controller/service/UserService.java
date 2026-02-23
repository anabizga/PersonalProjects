package com.example.zooSoftware.controller.service;

import com.example.zooSoftware.model.ContactDTO;
import com.example.zooSoftware.model.LoginRequestDTO;
import com.example.zooSoftware.model.UtilizatorCuContacteDTO;
import com.example.zooSoftware.model.UtilizatorDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class UserService {

    private final RestTemplate restTemplate;
    private final String utilizatorUrl = "http://localhost:8082/api/utilizatori";
    private final String contactUrl = "http://localhost:8082/api/contacts";
    private final String contactByUserUrl = "http://localhost:8082/api/contacts/user/";

    @Autowired
    public UserService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public Optional<UtilizatorDTO> login(LoginRequestDTO loginRequest) {
        UtilizatorDTO response = restTemplate.postForObject(utilizatorUrl + "/login", loginRequest, UtilizatorDTO.class);
        return Optional.ofNullable(response);
    }

    public List<UtilizatorCuContacteDTO> getUtilizatoriCuContacte(Optional<String> tip) {
        UtilizatorDTO[] utilizatoriArray = restTemplate.getForObject(utilizatorUrl, UtilizatorDTO[].class);
        if (utilizatoriArray == null) return Collections.emptyList();

        List<UtilizatorDTO> utilizatori = Arrays.asList(utilizatoriArray);

        return utilizatori.stream()
                .filter(u -> tip.isEmpty() || u.getTipUtilizator().equalsIgnoreCase(tip.get()))
                .map(u -> {
                    ContactDTO[] contacteArray = restTemplate.getForObject(contactByUserUrl + u.getIdUtilizator(), ContactDTO[].class);
                    List<ContactDTO> contacte = contacteArray != null ? Arrays.asList(contacteArray) : new ArrayList<>();
                    return new UtilizatorCuContacteDTO(u, contacte);
                })
                .toList();
    }

    public UtilizatorDTO saveUtilizator(UtilizatorDTO utilizatorDTO) {
        return restTemplate.postForObject(utilizatorUrl, utilizatorDTO, UtilizatorDTO.class);
    }

    public UtilizatorDTO updateUtilizator(UtilizatorDTO utilizatorDTO) {
        restTemplate.put(utilizatorUrl + "/" + utilizatorDTO.getIdUtilizator(), utilizatorDTO);
        return utilizatorDTO;
    }

    public void deleteUtilizator(Integer id) {
        restTemplate.delete(utilizatorUrl + "/" + id);
    }

    public ContactDTO addContact(ContactDTO contactDTO) {
        return restTemplate.postForObject(contactUrl, contactDTO, ContactDTO.class);
    }

    public void deleteContact(Integer idContact) {
        restTemplate.delete(contactUrl + "/" + idContact);
    }
}
