package ru.ksenia.NauJava.serviceImplTest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.ksenia.NauJava.dto.AuthResponse;
import ru.ksenia.NauJava.dto.ChangePasswordRequest;
import ru.ksenia.NauJava.dto.UpdateProfileResponse;
import ru.ksenia.NauJava.dto.UserProfileResponse;
import ru.ksenia.NauJava.dto.UserUpdateRequest;
import ru.ksenia.NauJava.entity.RefreshToken;
import ru.ksenia.NauJava.entity.User;
import ru.ksenia.NauJava.enums.Role;
import ru.ksenia.NauJava.exception.ConflictException;
import ru.ksenia.NauJava.exception.ResourceNotFoundException;
import ru.ksenia.NauJava.repository.UserRepository;
import ru.ksenia.NauJava.security.JwtService;
import ru.ksenia.NauJava.service.impl.UserServiceImpl;
import ru.ksenia.NauJava.service.interfaces.RefreshTokenService;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {
    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtService jwtService;
    @Mock private RefreshTokenService refreshTokenService;
    @InjectMocks private UserServiceImpl userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User("old@test.com", "encoded-old", "oldname", Role.USER);
        user.setId(1L);
    }

    @Test
    void testGetProfileReturnsUserDto() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        UserProfileResponse profile = userService.getProfile(1L);
        assertEquals(new UserProfileResponse(1L, "oldname", "old@test.com"), profile);
    }

    @Test
    void testGetProfileThrowsWhenNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> userService.getProfile(1L));
    }

    @Test
    void testUpdateProfileUpdatesFieldsAndIssuesFreshAccessToken() {
        UserUpdateRequest request = new UserUpdateRequest("  newname  ", "  NEW@Test.com  ");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmailAndIdNot("new@test.com", 1L)).thenReturn(false);
        when(userRepository.existsByUsernameAndIdNot("newname", 1L)).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(jwtService.generateToken("new@test.com")).thenReturn("fresh-jwt");
        UpdateProfileResponse response = userService.updateProfile(1L, request);
        assertEquals("newname", response.user().username());
        assertEquals("new@test.com", response.user().email());
        assertEquals("fresh-jwt", response.accessToken());
    }

    @Test
    void testUpdateProfileThrowsConflictWhenEmailTaken() {
        UserUpdateRequest request = new UserUpdateRequest("newname", "taken@test.com");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmailAndIdNot("taken@test.com", 1L)).thenReturn(true);
        assertThrows(ConflictException.class, () -> userService.updateProfile(1L, request));
        verify(userRepository, never()).save(any());
    }

    @Test
    void testUpdateProfileThrowsConflictWhenUsernameTaken() {
        UserUpdateRequest request = new UserUpdateRequest("taken", "new@test.com");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmailAndIdNot("new@test.com", 1L)).thenReturn(false);
        when(userRepository.existsByUsernameAndIdNot("taken", 1L)).thenReturn(true);
        assertThrows(ConflictException.class, () -> userService.updateProfile(1L, request));
        verify(userRepository, never()).save(any());
    }

    @Test
    void testChangePasswordRevokesOldSessionsAndReturnsNewTokens() {
        ChangePasswordRequest request = new ChangePasswordRequest("oldpass", "newpass123");
        RefreshToken newRefresh = new RefreshToken();
        newRefresh.setUser(user);
        newRefresh.setRawToken("new-refresh");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("oldpass", "encoded-old")).thenReturn(true);
        when(passwordEncoder.matches("newpass123", "encoded-old")).thenReturn(false);
        when(passwordEncoder.encode("newpass123")).thenReturn("encoded-new");
        when(refreshTokenService.create(user)).thenReturn(newRefresh);
        when(jwtService.generateToken("old@test.com")).thenReturn("new-access");
        when(jwtService.getExpiration()).thenReturn(900_000L);
        AuthResponse response = userService.changePassword(1L, request);
        assertEquals("encoded-new", user.getPassword());
        assertEquals("new-access", response.accessToken());
        assertEquals("new-refresh", response.refreshToken());
        verify(refreshTokenService).revokeAllForUser(1L);
        verify(refreshTokenService).create(user);
    }

    @Test
    void testChangePasswordThrowsWhenCurrentPasswordWrong() {
        ChangePasswordRequest request = new ChangePasswordRequest("wrong", "newpass123");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "encoded-old")).thenReturn(false);
        assertThrows(IllegalArgumentException.class, () -> userService.changePassword(1L, request));
        verify(userRepository, never()).save(any());
        verifyNoInteractions(refreshTokenService);
    }

    @Test
    void testChangePasswordThrowsWhenNewPasswordEqualsCurrent() {
        ChangePasswordRequest request = new ChangePasswordRequest("oldpass", "oldpass");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("oldpass", "encoded-old")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> userService.changePassword(1L, request));
        verify(userRepository, never()).save(any());
        verifyNoInteractions(refreshTokenService);
    }
}