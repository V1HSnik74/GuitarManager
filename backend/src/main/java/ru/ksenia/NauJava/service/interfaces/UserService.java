package ru.ksenia.NauJava.service.interfaces;

import ru.ksenia.NauJava.dto.AuthResponse;
import ru.ksenia.NauJava.dto.ChangePasswordRequest;
import ru.ksenia.NauJava.dto.UpdateProfileResponse;
import ru.ksenia.NauJava.dto.UserProfileResponse;
import ru.ksenia.NauJava.dto.UserUpdateRequest;

/**
 * Сервис управления профилем пользователя
 */
public interface UserService {

    /**
     * Возвращает данные профиля пользователя
     * @param id идентификатор пользователя
     * @return данные профиля пользователя (имя, email)
     */
    UserProfileResponse getProfile(Long id);

    /**
     * Обновляет имя пользователя и email и выпускает новый access-токен
     * @param id идентификатор пользователя
     * @param request новые данные профиля
     * @return обновленный профиль и новый access-токен
     */
    UpdateProfileResponse updateProfile(Long id, UserUpdateRequest request);

    /**
     * Меняет пароль пользователя, отзывает старые refresh-токены и выдает новую пару токенов
     * @param id идентификатор пользователя
     * @param request новый и текущий пароли
     * @return новые refresh и access токены
     */
    AuthResponse changePassword(Long id, ChangePasswordRequest request);
}
