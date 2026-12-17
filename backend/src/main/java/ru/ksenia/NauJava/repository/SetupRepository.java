package ru.ksenia.NauJava.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import ru.ksenia.NauJava.entity.Setup;

import java.util.List;
import java.util.Optional;

/**
 * Репозиторий для работы с пресетами пользователей
 */
public interface SetupRepository extends JpaRepository<Setup, Long> {
    /**
     * Возвращает все пресеты пользователя с предзагрузкой связанного оборудования и педалборда
     * @param userId идентификатор пользователя
     * @return список пресетов пользователя
     */
    @EntityGraph(attributePaths = {"guitar", "amp", "cab", "pedalboard", "pedalboard.pedal"})
    List<Setup> findAllByUserId(Long userId);

    /**
     * Ищет конкретный пресет пользователя с предзагрузкой связанного оборудования и педалборда
     * @param id идентификатор пресета
     * @param userId идентификатор пользователя
     * @return найденный пресет (или пустой Optional)
     */
    @EntityGraph(attributePaths = {"guitar", "amp", "cab", "pedalboard", "pedalboard.pedal"})
    Optional<Setup> findByIdAndUserId(Long id, Long userId);

    /**
     * Проверяет, используется ли гитара хотя бы в одном пресете
     * @param guitarId идентификатор гитары
     * @return {@code true} если гитара привязана хотя бы к одному пресету
     */
    boolean existsByGuitarId(Long guitarId);

    /**
     * Проверяет, используется ли кабинет хотя бы в одном пресете
     * @param cabId идентификатор кабинета
     * @return {@code true} если кабинет привязан хотя бы к одному пресету
     */
    boolean existsByCabId(Long cabId);

    /**
     * Проверяет, используется ли усилитель хотя бы в одном пресете
     * @param ampId идентификатор усилителя
     * @return {@code true} если усилитель привязан хотя бы к одному пресету
     */
    boolean existsByAmpId(Long ampId);

    /**
     * Возвращает все пресеты из БД с полной предзагрузкой владельцев, оборудования и педалбордов
     * @return список всех пресетов
     */
    @Override
    @EntityGraph(attributePaths = {"user", "guitar", "amp", "cab", "pedalboard", "pedalboard.pedal"})
    List<Setup> findAll();

    /**
     * Возвращает все пресеты для каталога админ-панели с облегчённой предзагрузкой
     * @return список всех пресетов для каталога администратора
     */
    @Query("select s from Setup s")
    @EntityGraph(attributePaths = {"user", "guitar", "amp"})
    List<Setup> findAllForAdminCatalog();
}
