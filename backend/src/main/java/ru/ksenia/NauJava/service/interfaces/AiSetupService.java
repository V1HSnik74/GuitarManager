package ru.ksenia.NauJava.service.interfaces;

import ru.ksenia.NauJava.dto.SetupRequest;

/**
 * Сервис для генерации пресетов
 */

public interface AiSetupService {
    /**
     * Генерирует пресет по запросу пользователя на основе оборудования из его коллекции (Gemini)
     * @param prompt запрос пользователя
     * @param userId идентификатор пользователя
     * @return данные сгенерированного пресета
     */
    SetupRequest generateSetup(String prompt, Long userId);
}
