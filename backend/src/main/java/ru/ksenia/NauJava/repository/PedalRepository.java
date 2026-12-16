package ru.ksenia.NauJava.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import ru.ksenia.NauJava.entity.Pedal;
import ru.ksenia.NauJava.enums.PedalTypes;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PedalRepository extends JpaRepository<Pedal, Long> {
    List<Pedal> findAllByUserId(Long userId);

    Optional<Pedal> findByIdAndUserId(Long id, Long userId);

    @Override
    @EntityGraph(attributePaths = {"user"})
    List<Pedal> findAll();

    List<Pedal> findAllByIdInAndUserId(Collection<Long> ids, Long userId);
}
