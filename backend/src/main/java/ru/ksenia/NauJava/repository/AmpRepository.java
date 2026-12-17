package ru.ksenia.NauJava.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import ru.ksenia.NauJava.entity.Amp;

import java.util.List;
import java.util.Optional;

/**
 * Репозиторий для работы с усилителями
 */
public interface AmpRepository extends JpaRepository<Amp, Long> {
    /**
     * Ищет все усилители в коллекции пользователя
     * @param userId идентификатор пользователя
     * @return список усилителей пользователя
     */
    List<Amp> findAllByUserId(Long userId);

    /**
     * Ищет конкретный усилитель
     * @param id идентификатор усилителя
     * @param userId идентификатор пользователя
     * @return искомый усилитель (или пустой Optional)
     */
    Optional<Amp> findByIdAndUserId(Long id, Long userId);

    /**
     * Возвращает все усилители из БД с предзагрузкой владельцев
     * @return список всех усилителей
     */
    @Override
    @EntityGraph(attributePaths = {"user"})
    List<Amp> findAll();
}
