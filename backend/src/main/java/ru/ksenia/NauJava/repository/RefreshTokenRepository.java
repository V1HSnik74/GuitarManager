package ru.ksenia.NauJava.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import ru.ksenia.NauJava.entity.RefreshToken;

import java.time.Instant;
import java.util.Optional;

/**
 * Репозиторий для работы с refresh-токенами пользователей
 */
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    /**
     * Ищет refresh-токен по его SHA-256 хешу с предзагрузкой владельца
     * @param token SHA-256 хеш refresh-токена
     * @return найденный refresh-токен (или пустой Optional)
     */
    @EntityGraph(attributePaths = "user")
    Optional<RefreshToken> findByToken(String token);

    /**
     * Удаляет все refresh-токены пользователя
     * @param userId идентификатор пользователя
     */
    void deleteByUserId(Long userId);

    /**
     * Удаляет все refresh-токены, срок действия которых истек до указанного момента
     * @param now граница времени, до которой токены считаются истекшими
     * @return количество удаленных записей
     */
    long deleteAllByExpiresAtBefore(Instant now);
}
