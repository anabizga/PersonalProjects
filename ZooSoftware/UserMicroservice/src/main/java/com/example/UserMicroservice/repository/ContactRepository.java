package com.example.UserMicroservice.repository;

import com.example.UserMicroservice.domain.Contact;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface ContactRepository extends JpaRepository<Contact, Integer> {
    List<Contact> findByUtilizatorIdUtilizator(Integer idUtilizator);
}
