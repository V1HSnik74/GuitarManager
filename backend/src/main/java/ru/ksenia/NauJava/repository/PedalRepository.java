package ru.ksenia.NauJava.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import ru.ksenia.NauJava.entity.Pedal;
import ru.ksenia.NauJava.enums.PedalTypes;

import java.util.List;
import java.util.Optional;

public interface PedalRepository extends JpaRepository<Pedal, Long> {
    List<Pedal> findAllByUserId(Long userId);

    List<Pedal> findAllByPedalType(PedalTypes pedalTypes);

    @Query("SELECT ps.pedal FROM PedalSlot ps GROUP BY ps.pedal ORDER BY COUNT(ps) DESC")
    List<Pedal> findMostPopularPedals();

    Optional<Pedal> findByIdAndUserId(Long id, Long userId);

    @Override
    @EntityGraph(attributePaths = {"user"})
    List<Pedal> findAll();
}
