package ru.ksenia.NauJava.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import ru.ksenia.NauJava.entity.Pedal;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Репозиторий для работы с педалями
 */
public interface PedalRepository extends JpaRepository<Pedal, Long> {
    /**
     * Ищет все педали в коллекции пользователя
     * @param userId идентификатор пользователя
     * @return список педалей пользователя
     */
    List<Pedal> findAllByUserId(Long userId);

    /**
     * Ищет конкретную педаль
     * @param id идентификатор педали
     * @param userId идентификатор пользователя
     * @return искомая педаль (или пустой Optional)
     */
    Optional<Pedal> findByIdAndUserId(Long id, Long userId);

    /**
     * Возвращает все педали из БД с предзагрузкой владельцев
     * @return список всех педалей
     */
    @Override
    @EntityGraph(attributePaths = {"user"})
    List<Pedal> findAll();

    /**
     * Возвращает педали пользователя по списку их идентификаторов одним запросом
     * @param ids идентификаторы педалей
     * @param userId идентификатор пользователя
     * @return список найденных педалей пользователя
     */
    List<Pedal> findAllByIdInAndUserId(Collection<Long> ids, Long userId);
}
