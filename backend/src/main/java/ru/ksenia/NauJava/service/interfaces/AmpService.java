package ru.ksenia.NauJava.service.interfaces;

import ru.ksenia.NauJava.dto.AmpRequest;
import ru.ksenia.NauJava.dto.AmpResponse;

import java.util.List;

/**
 * Сервис управления усилителями пользователя
 */
public interface AmpService {

    /**
     * Добавляет усилитель в коллекцию пользователя
     * @param request данные нового усилителя
     * @param userId идентификатор пользователя
     * @return данные добавленного усилителя
     */
    AmpResponse addAmp(AmpRequest request, Long userId);

    /**
     * Обновляет усилитель в коллекции пользователя
     * @param newData обновленные данные усилителя
     * @param id идентификатор усилителя
     * @param userId идентификатор пользователя
     * @return данные обновленного усилителя
     */
    AmpResponse updateAmp(AmpRequest newData, Long id, Long userId);

    /**
     * Удаляет усилитель из коллекции пользователя
     * @param id идентификатор усилителя
     * @param userId идентификатор пользователя
     */
    void deleteAmp(Long id, Long userId);

    /**
     * Возвращает данные конкретного усилителя
     * @param id идентификатор усилителя
     * @param userId идентификатор пользователя
     * @return данные усилителя
     */
    AmpResponse getAmpById(Long id, Long userId);

    /**
     * Возвращает данные всех усилителей пользователя
     * @param userId идентификатор пользователя
     * @return данные усилителей
     */
    List<AmpResponse> getAmpsByUserId(Long userId);

    /**
     * Возвращает данные всех усилителей в БД (метод для админа)
     * @return данные усилителей
     */
    List<AmpResponse> getAllAmpsAdmin();

    /**
     * Удаляет усилитель (метод для админа)
     * @param id идентификатор усилителя
     */
    void deleteAmpAdmin(Long id);
}
