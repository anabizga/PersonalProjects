package com.example.UserMicroservice.repository;

import com.example.UserMicroservice.domain.Utilizator;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UtilizatorRepository extends JpaRepository<Utilizator, Integer> {
    Optional<Utilizator> findByUsername(String username);
}
