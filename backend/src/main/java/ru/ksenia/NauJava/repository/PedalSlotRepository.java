package ru.ksenia.NauJava.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ksenia.NauJava.entity.PedalSlot;


/**
 * Репозиторий для работы с педалью в пресете
 */
public interface PedalSlotRepository extends JpaRepository<PedalSlot, Long> {

    /**
     * Проверяет, используется ли педаль хоть в одном пресете
     * @param pedalId идентификатор педали
     * @return {@code true} если педаль привязана хотя бы к одному пресету
     */
    boolean existsByPedalId(Long pedalId);
}
