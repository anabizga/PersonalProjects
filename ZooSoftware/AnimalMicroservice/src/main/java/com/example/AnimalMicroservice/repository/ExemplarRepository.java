package com.example.AnimalMicroservice.repository;

import com.example.AnimalMicroservice.domain.Exemplar;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ExemplarRepository extends JpaRepository<Exemplar, Integer> {
    @Query("SELECT e FROM Exemplar e WHERE e.specie.id = :specieId")
    List<Exemplar> findBySpecieId(@Param("specieId") Long specieId);

    @Query("SELECT e FROM Exemplar e WHERE e.specie.categorie = :categorie")
    List<Exemplar> findBySpecieCategorie(@Param("categorie") String categorie);

    @Query("SELECT e FROM Exemplar e WHERE e.specie.nume = :nume")
    List<Exemplar> findBySpecieNume(@Param("nume") String numeSpecie);
}
