package com.example.AnimalMicroservice.repository;

import com.example.AnimalMicroservice.domain.Specie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface SpecieRepository extends JpaRepository<Specie, Integer> {
    boolean existsByNume(String nume);

    @Query("SELECT s FROM Specie s WHERE s.categorie = :categorie")
    List<Specie> findByCategorie(@Param("categorie") String categorie);

    @Query("SELECT s FROM Specie s WHERE s.alimentatie = :alimentatie")
    List<Specie> findByAlimentatie(@Param("alimentatie") String alimentatie);

    @Query("SELECT s FROM Specie s WHERE s.habitat = :habitat")
    List<Specie> findByHabitat(@Param("habitat") String habitat);

    @Query("SELECT s FROM Specie s ORDER BY s.nume ASC")
    List<Specie> findAllByOrderByNumeAsc();

    @Query("SELECT s FROM Specie s ORDER BY s.alimentatie ASC")
    List<Specie> findAllByOrderByAlimentatieAsc();

    @Query("SELECT s FROM Specie s WHERE s.nume = :nume")
    List<Specie> findByNume(@Param("nume") String nume);
}
