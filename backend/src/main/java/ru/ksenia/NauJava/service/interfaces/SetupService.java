package ru.ksenia.NauJava.service.interfaces;

import ru.ksenia.NauJava.dto.SetupRequest;
import ru.ksenia.NauJava.dto.SetupResponse;

import java.util.List;

/**
 * Сервис для управления пресетами пользователя
 */
public interface SetupService {

    /**
     * Возвращает данные всех пресетов из коллекции пользователя
     * @param userId идентификатор пользователя
     * @return данные пресетов
     */
    List<SetupResponse> getAllSetups(Long userId);

    /**
     * Добавляет пресет в коллекцию пользователя
     * @param setup данные нового пресета
     * @param userId идентификатор пользователя
     * @return данные добавленного пресета
     */
    SetupResponse addSetup(SetupRequest setup, Long userId);

    /**
     * Удаляет пресет из коллекции пользователя
     * @param setupId идентификатор пресета
     * @param userId идентификатор пользователя
     */
    void deleteSetup(Long setupId, Long userId);

    /**
     * Обновляет пресет из коллекции пользователя
     * @param newSetup обновленные данные пресета
     * @param setupId идентификатор пресета
     * @param userId идентификатор пользователя
     * @return данные обновленного пресета
     */
    SetupResponse updateSetup(SetupRequest newSetup, Long setupId, Long userId);

    /**
     * Возвращает данные конкретного пресета из коллекции пользователя
     * @param setupId идентификатор пресета
     * @param userId идентификатор пользователя
     * @return данные пресета
     */
    SetupResponse getSetupById(Long setupId, Long userId);

    /**
     * Возвращает данные всех пресетов из БД (метод для админа)
     * @return данные пресетов
     */
    List<SetupResponse> getAllSetupsAdmin();

    /**
     * Удаляет пресет (метод для админа)
     * @param setupId идентификатор пресета
     */
    void deleteSetupAdmin(Long setupId);
}
