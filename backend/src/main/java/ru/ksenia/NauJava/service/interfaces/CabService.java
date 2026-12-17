package ru.ksenia.NauJava.service.interfaces;

import ru.ksenia.NauJava.dto.CabRequest;
import ru.ksenia.NauJava.dto.CabResponse;

import java.util.List;

/**
 * Сервис управления кабинетами пользователя
 */
public interface CabService {

    /**
     * Добавляет кабинет в коллекцию пользователя
     * @param request данные нового кабинета
     * @param userId идентификатор пользователя
     * @return данные добавленного кабинета
     */
    CabResponse addCab(CabRequest request, Long userId);

    /**
     * Обновляет кабинет из коллекции пользователя
     * @param newData обновленные данные кабинета
     * @param id идентификатор кабинета
     * @param userId идентификатор пользователя
     * @return данные обновленного кабинета
     */
    CabResponse updateCab(CabRequest newData, Long id, Long userId);

    /**
     * Удаляет кабинет из коллекции пользователя
     * @param id идентификатор кабинета
     * @param userId идентификатор пользователя
     */
    void deleteCab(Long id, Long userId);

    /**
     * Возвращает данные конкретного кабинета
     * @param id идентификатор кабинета
     * @param userId идентификатор пользователя
     * @return данные кабинета
     */
    CabResponse getCabById(Long id, Long userId);

    /**
     * Возвращает данные всех кабинетов из коллекции пользователя
     * @param userId идентификатор пользователя
     * @return данные кабинетов
     */
    List<CabResponse> getAllCabsByUser(Long userId);

    /**
     * Возвращает данные всех кабинетов из БД (метод для админа)
     * @return данные кабинетов
     */
    List<CabResponse> getAllCabsAdmin();

    /**
     * Удаляет кабинет (метод для админа)
     * @param id идентификатор кабинета
     */
    void deleteCabAdmin(Long id);
}
