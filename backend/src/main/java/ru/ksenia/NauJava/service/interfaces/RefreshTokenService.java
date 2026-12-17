package ru.ksenia.NauJava.service.interfaces;

import ru.ksenia.NauJava.entity.RefreshToken;
import ru.ksenia.NauJava.entity.User;

/**
 * Сервис для работы с refresh-токенами
 */
public interface RefreshTokenService {
    /**
     * Создает refresh-токен для пользователя
     * @param user пользователь
     * @return созданный refresh-токен
     */
    RefreshToken create(User user);

    /**
     * Проверяет, удаляет старый и создает новый refresh-токен
     * @param token refresh-токен пользователя
     * @return обновленный refresh-токен
     */
    RefreshToken rotate(String token);

    /**
     * Отзывает refresh-токен пользователя
     * @param token refresh-токен пользователя
     */
    void revoke(String token);

    /**
     * Отзывает все активные refresh-токены пользователя
     * @param userId идентификатор пользователя
     */
    void revokeAllForUser(Long userId);

    /**
     * Удаляет все истекшие refresh-токены из БД (выполняется по расписанию)
     */
    void cleanupExpiredTokens();
}
