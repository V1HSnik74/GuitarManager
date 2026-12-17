package ru.ksenia.NauJava.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import ru.ksenia.NauJava.entity.Guitar;

import java.util.List;
import java.util.Optional;

/**
 * Репозиторий для работы с гитарами
 */
public interface GuitarRepository extends JpaRepository<Guitar, Long> {
    /**
     * Ищет все гитары в коллекции пользователя
     * @param userId идентификатор пользователя
     * @return список гитар пользователя
     */
    List<Guitar> findAllByUserId(Long userId);

    /**
     * Ищет конкретную гитару
     * @param id идентификатор гитары
     * @param userId идентификатор пользователя
     * @return искомая гитара (или пустой Optional)
     */
    Optional<Guitar> findByIdAndUserId(Long id, Long userId);

    /**
     * Возвращает все гитары из БД с предзагрузкой владельцев
     * @return список всех гитар
     */
    @Override
    @EntityGraph(attributePaths = {"user"})
    List<Guitar> findAll();
}
