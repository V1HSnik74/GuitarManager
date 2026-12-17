package ru.ksenia.NauJava.service.interfaces;

import ru.ksenia.NauJava.dto.PedalRequest;
import ru.ksenia.NauJava.dto.PedalResponse;

import java.util.List;

/**
 * Сервис управления педалями пользователя
 */
public interface PedalService {

    /**
     * Добавляет педаль в коллекцию пользователя
     * @param request данные новой педали
     * @param userId идентификатор пользователя
     * @return данные добавленной педали
     */
    PedalResponse addPedal(PedalRequest request, Long userId);

    /**
     * Обновляет педаль из коллекции пользователя
     * @param newData обновленные данные педали
     * @param id идентификатор педали
     * @param userId идентификатор пользователя
     * @return данные обновленной педали
     */
    PedalResponse updatePedal(PedalRequest newData, Long id, Long userId);

    /**
     * Удаляет педаль из коллекции пользователя
     * @param id идентификатор педали
     * @param userId идентификатор пользователя
     */
    void deletePedal(Long id, Long userId);

    /**
     * Возвращает данные конкретной педали
     * @param id идентификатор педали
     * @param userId идентификатор пользователя
     * @return данные педали
     */
    PedalResponse getPedalById(Long id, Long userId);

    /**
     * Возвращает данные всех педалей из коллекции пользователя
     * @param userId идентификатор пользователя
     * @return данные педалей
     */
    List<PedalResponse> getPedalsByUserId(Long userId);

    /**
     * Возвращает данные всех педалей из БД (метод для админа)
     * @return данные педалей
     */
    List<PedalResponse> getAllPedalsAdmin();

    /**
     * Удаляет педаль (метод для админа)
     * @param id идентификатор педали
     */
    void deletePedalAdmin(Long id);
}
