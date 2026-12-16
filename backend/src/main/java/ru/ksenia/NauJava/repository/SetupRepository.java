package ru.ksenia.NauJava.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import ru.ksenia.NauJava.entity.Setup;

import java.util.List;
import java.util.Optional;

public interface SetupRepository extends JpaRepository<Setup, Long> {

    @EntityGraph(attributePaths = {"guitar", "amp", "cab", "pedalboard", "pedalboard.pedal"})
    List<Setup> findAllByUserId(Long userId);

    @EntityGraph(attributePaths = {"guitar", "amp", "cab", "pedalboard", "pedalboard.pedal"})
    Optional<Setup> findByIdAndUserId(Long id, Long userId);
    boolean existsByGuitarId(Long guitarId);
    boolean existsByCabId(Long cabId);
    boolean existsByAmpId(Long ampId);

    @Override
    @EntityGraph(attributePaths = {"user", "guitar", "amp", "cab", "pedalboard", "pedalboard.pedal"})
    List<Setup> findAll();

    @Query("select s from Setup s")
    @EntityGraph(attributePaths = {"user", "guitar", "amp"})
    List<Setup> findAllForAdminCatalog();
}
