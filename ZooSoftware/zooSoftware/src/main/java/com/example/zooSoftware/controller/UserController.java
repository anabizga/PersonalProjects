package com.example.zooSoftware.controller;

import com.example.zooSoftware.model.ContactDTO;
import com.example.zooSoftware.model.LoginRequestDTO;
import com.example.zooSoftware.model.UtilizatorCuContacteDTO;
import com.example.zooSoftware.model.UtilizatorDTO;
import com.example.zooSoftware.controller.service.UserService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/login")
    public Optional<UtilizatorDTO> login(@RequestBody LoginRequestDTO loginRequest) {
        return userService.login(loginRequest);
    }

    @GetMapping("/cu-contacte")
    public List<UtilizatorCuContacteDTO> getUtilizatoriCuContacte(@RequestParam(required = false) String tip) {
        return userService.getUtilizatoriCuContacte(Optional.ofNullable(tip));
    }

    @GetMapping("/export")
    public void exportCSV(HttpServletResponse response, @RequestParam(required = false) String tip) throws IOException {
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=utilizatori.csv");

        List<UtilizatorCuContacteDTO> utilizatori = userService.getUtilizatoriCuContacte(Optional.ofNullable(tip));
        PrintWriter writer = response.getWriter();

        writer.println("ID,Username,Tip,Nume,Prenume,Contacte");

        for (UtilizatorCuContacteDTO ucc : utilizatori) {
            UtilizatorDTO u = ucc.getUtilizator();
            String contacte = ucc.getContacte().stream()
                    .map(c -> c.getTip() + ": " + c.getInformatie())
                    .collect(Collectors.joining(" | "));

            writer.printf("%d,%s,%s,%s,%s,%s,%s%n",
                    u.getIdUtilizator(),
                    u.getUsername(),
                    u.getTipUtilizator(),
                    u.getNume(),
                    u.getPrenume(),
                    u.getParola(),
                    contacte);
        }
    }

    @PostMapping
    public UtilizatorDTO addUtilizator(@RequestBody UtilizatorDTO utilizatorDTO) {
        return userService.saveUtilizator(utilizatorDTO);
    }

    @PutMapping("/{id}")
    public UtilizatorDTO updateUtilizator(@PathVariable Integer id, @RequestBody UtilizatorDTO utilizatorDTO) {
        utilizatorDTO.setIdUtilizator(id);
        return userService.updateUtilizator(utilizatorDTO);
    }

    @DeleteMapping("/{id}")
    public void deleteUtilizator(@PathVariable Integer id) {
        userService.deleteUtilizator(id);
    }

    @PostMapping("/contacts")
    public ContactDTO addContact(@RequestBody ContactDTO contactDTO) {
        return userService.addContact(contactDTO);
    }

    @DeleteMapping("/contacts/{idContact}")
    public void deleteContact(@PathVariable Integer idContact) {
        userService.deleteContact(idContact);
    }
}
