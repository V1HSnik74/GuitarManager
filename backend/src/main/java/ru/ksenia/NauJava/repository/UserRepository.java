package ru.ksenia.NauJava.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ksenia.NauJava.entity.User;

import java.util.Optional;

/**
 * Репозиторий для работы с пользователем
 */
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Проверяет, существует ли зарегистрированный пользователь с таким email
     * @param email почта пользователя
     * @return {@code true} если пользователь с таким email зарегистрирован
     */
    boolean existsByEmail(String email);

    /**
     * Проверяет, существует ли зарегистрированный пользователь с таким именем
     * @param username имя пользователя
     * @return {@code true} если пользователь с таким именем зарегистрирован
     */
    boolean existsByUsername(String username);

    /**
     * Ищет пользователя по почте или имени
     * @param email почта пользователя
     * @param username имя пользователя
     * @return возвращает найденного пользователя (или пустой Optional)
     */
    Optional<User> findByEmailOrUsername(String email, String username);

    /**
     * Проверяет, существует ли зарегистрированный пользователь с таким email (исключая самого пользователя)
     * @param email почта пользователя
     * @param id идентификатор пользователя
     * @return {@code true} если пользователь с такой почтой зарегистрирован (исключая самого пользователя)
     */
    boolean existsByEmailAndIdNot(String email, Long id);

    /**
     * Проверяет, существует ли зарегистрированный пользователь с таким именем (исключая самого пользователя)
     * @param username имя пользователя
     * @param id идентификатор пользователя
     * @return {@code true} если пользователь с таким именем зарегистрирован (исключая самого пользователя)
     */
    boolean existsByUsernameAndIdNot(String username, Long id);
}
