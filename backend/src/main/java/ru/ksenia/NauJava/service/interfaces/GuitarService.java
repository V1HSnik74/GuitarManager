package ru.ksenia.NauJava.service.interfaces;

import ru.ksenia.NauJava.dto.GuitarRequest;
import ru.ksenia.NauJava.dto.GuitarResponse;

import java.util.List;

/**
 * Сервис управления гитарами пользователя
 */
public interface GuitarService {

    /**
     * Добавляет гитару в коллекцию пользователя
     * @param request данные новой гитары
     * @param userId идентификатор пользователя
     * @return данные добавленной гитары
     */
    GuitarResponse addGuitar(GuitarRequest request, Long userId);

    /**
     * Обновляет гитару из коллекции пользователя
     * @param newData обновленные данные гитары
     * @param guitarId идентификатор гитары
     * @param userId идентификатор пользователя
     * @return данные обновленной гитары
     */
    GuitarResponse updateGuitar(GuitarRequest newData, Long guitarId, Long userId);

    /**
     * Удаляет гитару из коллекции пользователя
     * @param id идентификатор гитары
     * @param userId идентификатор пользователя
     */
    void deleteGuitar(Long id, Long userId);

    /**
     * Возвращает данные конкретной гитары
     * @param id идентификатор гитары
     * @param userId идентификатор пользователя
     * @return данные гитары
     */
    GuitarResponse getGuitarById(Long id, Long userId);

    /**
     * Возвращает данные всех гитар из коллекции пользователя
     * @param userId идентификатор пользователя
     * @return данные гитар
     */
    List<GuitarResponse> getAllGuitarsByUserId(Long userId);

    /**
     * Возвращает данные всех гитар из БД (метод для админа)
     * @return данные гитар
     */
    List<GuitarResponse> getAllGuitarsAdmin();

    /**
     * Удаляет гитару (метод для админа)
     * @param guitarId идентификатор гитары
     */
    void deleteGuitarAdmin(Long guitarId);
}
