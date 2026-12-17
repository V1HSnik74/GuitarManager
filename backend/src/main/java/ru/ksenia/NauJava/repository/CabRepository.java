package ru.ksenia.NauJava.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import ru.ksenia.NauJava.entity.Cab;

import java.util.List;
import java.util.Optional;

/**
 * Репозиторий для работы с кабинетами
 */
public interface CabRepository extends JpaRepository<Cab, Long> {
    /**
     * Ищет все кабинеты в коллекции пользователя
     * @param userId идентификатор пользователя
     * @return список кабинетов пользователя
     */
    List<Cab> findAllByUserId(Long userId);

    /**
     * Ищет конкретный кабинет
     * @param id идентификатор кабинета
     * @param userId идентификатор пользователя
     * @return искомый кабинет (или пустой Optional)
     */
    Optional<Cab> findByIdAndUserId(Long id, Long userId);

    /**
     * Возвращает все кабинеты из БД с предзагрузкой владельцев
     * @return список всех кабинетов
     */
    @Override
    @EntityGraph(attributePaths = {"user"})
    List<Cab> findAll();
}
