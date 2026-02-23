package com.example.AnimalMicroservice.repository;

import com.example.AnimalMicroservice.domain.Imagine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.Modifying;

public interface ImagineRepository extends JpaRepository<Imagine, Integer> {
    @Query("SELECT i FROM Imagine i WHERE i.exemplar.id = :exemplarId")
    List<Imagine> findByExemplarId(@Param("exemplarId") Long exemplarId);

    @Modifying
    @Query("DELETE FROM Imagine i WHERE i.exemplar.id = :exemplarId")
    void deleteByExemplarId(@Param("exemplarId") Long exemplarId);

    @Query("SELECT i FROM Imagine i WHERE i.url = :url")
    Optional<Imagine> findByUrl(@Param("url") String url);
}
