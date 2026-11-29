package ru.ksenia.NauJava.serviceImplTest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.ksenia.NauJava.entity.RefreshToken;
import ru.ksenia.NauJava.entity.User;
import ru.ksenia.NauJava.enums.Role;
import ru.ksenia.NauJava.exception.RefreshTokenException;
import ru.ksenia.NauJava.repository.RefreshTokenRepository;
import ru.ksenia.NauJava.service.impl.RefreshTokenServiceImpl;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RefreshTokenImplTest {
    @Mock private RefreshTokenRepository refreshTokenRepository;
    private RefreshTokenServiceImpl service;
    private User user;

    @BeforeEach
    void setUp() {
        service = new RefreshTokenServiceImpl(refreshTokenRepository, 60000L);
        user = new User("test@test.com", "hashed_password", "guitarist228", Role.USER);
        user.setId(1L);
    }
    private static String sha256(String raw) throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        return HexFormat.of().formatHex(digest.digest(raw.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void testCreateStoresHashInsteadOfRawToken() throws NoSuchAlgorithmException {
        when(refreshTokenRepository.save(any(RefreshToken.class)))
                .thenAnswer(inv -> inv.getArgument(0));
        RefreshToken token = service.create(user);
        assertEquals(sha256(token.getRawToken()), token.getToken());
        assertNotEquals(token.getRawToken(), token.getToken());
        assertTrue(token.getExpiresAt().isAfter(Instant.now().plusMillis(55000)));
        assertTrue(token.getExpiresAt().isBefore(Instant.now().plusMillis(65000)));
    }

    @Test
    void testRotateRejectsUnknownToken() {
        when(refreshTokenRepository.findByToken(any())).thenReturn(Optional.empty());
        RefreshTokenException e = assertThrows(RefreshTokenException.class,
                () -> service.rotate("unknown"));
        assertEquals("REFRESH_TOKEN_INVALID", e.getCode());
    }

    @Test
    void testRotateRejectsAndDeletesExpiredToken() throws NoSuchAlgorithmException {
        RefreshToken old = new RefreshToken();
        old.setToken(sha256("raw"));
        old.setUser(user);
        old.setExpiresAt(Instant.now().minusSeconds(1));
        when(refreshTokenRepository.findByToken(sha256("raw"))).thenReturn(Optional.of(old));
        RefreshTokenException e = assertThrows(RefreshTokenException.class,
                () -> service.rotate("raw"));
        assertEquals("REFRESH_TOKEN_EXPIRED", e.getCode());
        verify(refreshTokenRepository).delete(old);
        verify(refreshTokenRepository, never()).save(any());
    }

    @Test
    void testRotateDeletesOldAndCreatesNewToken() throws NoSuchAlgorithmException {
        RefreshToken old = new RefreshToken();
        old.setToken(sha256("raw"));
        old.setUser(user);
        old.setExpiresAt(Instant.now().plusSeconds(60));
        when(refreshTokenRepository.findByToken(sha256("raw")))
                .thenReturn(Optional.of(old));
        when(refreshTokenRepository.save(any(RefreshToken.class)))
                .thenAnswer(inv -> inv.getArgument(0));
        RefreshToken fresh = service.rotate("raw");
        verify(refreshTokenRepository).delete(old);
        assertNotEquals("raw", fresh.getRawToken());
        assertEquals(user, fresh.getUser());
    }

    @Test
    void testRevokeDeletesTokenWhenFound() throws NoSuchAlgorithmException {
        RefreshToken token = new RefreshToken();
        token.setToken(sha256("raw"));
        when(refreshTokenRepository.findByToken(sha256("raw"))).thenReturn(Optional.of(token));
        service.revoke("raw");
        verify(refreshTokenRepository).delete(token);
    }

    @Test
    void testRevokeDoesNothingWhenTokenMissing() {
        when(refreshTokenRepository.findByToken(any())).thenReturn(Optional.empty());
        service.revoke("unknown");
        verify(refreshTokenRepository, never()).delete(any());
    }

    @Test
    void testRevokeAllForUserDelegatesToRepository() {
        service.revokeAllForUser(1L);
        verify(refreshTokenRepository).deleteByUserId(1L);
    }
}
