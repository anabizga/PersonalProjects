package com.example.UserMicroservice.controller;

import com.example.UserMicroservice.domain.dto.ContactDTO;
import com.example.UserMicroservice.service.ContactService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contacts")
@RequiredArgsConstructor
public class ContactController {

    private final ContactService contactService;

    @GetMapping("/user/{idUtilizator}")
    public List<ContactDTO> getContactsForUser(@PathVariable Integer idUtilizator) {
        return contactService.getContactsForUser(idUtilizator);
    }

    @PostMapping
    public ContactDTO addContact(@RequestBody ContactDTO contactDTO) {
        return contactService.addContact(contactDTO);
    }

    @PutMapping("/{idContact}")
    public ContactDTO updateContact(@PathVariable Integer idContact, @RequestBody ContactDTO contactDTO) {
        return contactService.updateContact(idContact, contactDTO);
    }

    @DeleteMapping("/{idContact}")
    public void deleteContact(@PathVariable Integer idContact) {
        contactService.deleteContact(idContact);
    }
}

