package ru.ksenia.NauJava.service.interfaces;

import ru.ksenia.NauJava.dto.AuthResponse;
import ru.ksenia.NauJava.dto.LoginRequest;
import ru.ksenia.NauJava.dto.RefreshRequest;
import ru.ksenia.NauJava.dto.RegisterRequest;

/**
 * Сервис авторизации пользователя
 */
public interface AuthService {
    /**
     * Регистрирует пользователя в системе
     * @param request параметры регистрируемого пользователя (почта, имя, пароль)
     * @return Refresh и Access токены пользователя
     */
    AuthResponse register(RegisterRequest request);

    /**
     * Авторизовывает пользователя в системе
     * @param request параметры авторизуемого пользователя (логин, пароль)
     * @return Refresh и access токены пользователя
     */
    AuthResponse login(LoginRequest request);

    /**
     * Обновляет access и refresh токены по действующему refresh-токену
     * @param request Refresh-токен пользователя
     * @return Refresh и access токены пользователя
     */
    AuthResponse refresh(RefreshRequest request);

    /**
     * Отзывает refresh-токен и завершает текущую сессию пользователя
     * @param request Refresh-токен пользователя
     */
    void logout(RefreshRequest request);
}
