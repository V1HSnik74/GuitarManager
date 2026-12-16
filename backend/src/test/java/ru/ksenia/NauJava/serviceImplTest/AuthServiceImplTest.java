package ru.ksenia.NauJava.serviceImplTest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.ksenia.NauJava.dto.AuthResponse;
import ru.ksenia.NauJava.dto.LoginRequest;
import ru.ksenia.NauJava.dto.RefreshRequest;
import ru.ksenia.NauJava.dto.RegisterRequest;
import ru.ksenia.NauJava.entity.RefreshToken;
import ru.ksenia.NauJava.entity.User;
import ru.ksenia.NauJava.enums.Role;
import ru.ksenia.NauJava.exception.ConflictException;
import ru.ksenia.NauJava.repository.UserRepository;
import ru.ksenia.NauJava.security.CustomUserDetails;
import ru.ksenia.NauJava.security.JwtService;
import ru.ksenia.NauJava.service.impl.AuthServiceImpl;
import ru.ksenia.NauJava.service.interfaces.RefreshTokenService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceImplTest {
    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtService jwtService;
    @Mock private RefreshTokenService refreshTokenService;
    @InjectMocks private AuthServiceImpl authService;

    private User user;
    private RefreshToken refreshToken;

    @BeforeEach
    void setUp() {
        user = new User("test@test.com", "encoded", "guitarist", Role.USER);
        user.setId(1L);
        refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setRawToken("raw-refresh");
    }

    @Test
    void testRegisterNormalizesEmailAndReturnsTokens() {
        RegisterRequest request = new RegisterRequest("  guitarist  ", "  TeSt@Test.COM  ", "password123");
        when(userRepository.existsByEmail("test@test.com")).thenReturn(false);
        when(userRepository.existsByUsername("guitarist")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
        when(refreshTokenService.create(any(User.class))).thenReturn(refreshToken);
        when(jwtService.generateToken("test@test.com")).thenReturn("access-jwt");
        when(jwtService.getExpiration()).thenReturn(900_000L);
        AuthResponse response = authService.register(request);
        assertEquals("access-jwt", response.accessToken());
        assertEquals("raw-refresh", response.refreshToken());
        assertEquals(900L, response.expiresIn());
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals("test@test.com", captor.getValue().getEmail());
        assertEquals("guitarist", captor.getValue().getUsername());
        assertEquals(Role.USER, captor.getValue().getRole());
    }

    @Test
    void testRegisterThrowsConflictWhenEmailExists() {
        RegisterRequest request = new RegisterRequest("guitarist", "Test@Test.com", "password123");
        when(userRepository.existsByEmail("test@test.com")).thenReturn(true);
        assertThrows(ConflictException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any());
        verifyNoInteractions(refreshTokenService, jwtService);
    }

    @Test
    void testRegisterThrowsConflictWhenUsernameExists() {
        RegisterRequest request = new RegisterRequest("guitarist", "test@test.com", "password123");
        when(userRepository.existsByEmail("test@test.com")).thenReturn(false);
        when(userRepository.existsByUsername("guitarist")).thenReturn(true);
        assertThrows(ConflictException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any());
    }

    @Test
    void testLoginAuthenticatesAndReturnsTokens() {
        LoginRequest request = new LoginRequest("  guitarist  ", "password123");
        CustomUserDetails details = new CustomUserDetails(user);
        Authentication auth = new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities());
        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(auth);
        when(userRepository.getReferenceById(1L)).thenReturn(user);
        when(refreshTokenService.create(user)).thenReturn(refreshToken);
        when(jwtService.generateToken("test@test.com")).thenReturn("access-jwt");
        when(jwtService.getExpiration()).thenReturn(900_000L);
        AuthResponse response = authService.login(request);
        assertEquals("access-jwt", response.accessToken());
        assertEquals("raw-refresh", response.refreshToken());
        verify(userRepository).getReferenceById(1L);
    }

    @Test
    void testLoginPropagatesBadCredentials() {
        LoginRequest request = new LoginRequest("guitarist", "wrong");
        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenThrow(new BadCredentialsException("bad"));
        assertThrows(BadCredentialsException.class, () -> authService.login(request));
        verifyNoInteractions(refreshTokenService, jwtService);
    }

    @Test
    void testRefreshRotatesTokenAndReturnsNewPair() {
        when(refreshTokenService.rotate("old-refresh")).thenReturn(refreshToken);
        when(jwtService.generateToken("test@test.com")).thenReturn("access-jwt");
        when(jwtService.getExpiration()).thenReturn(900_000L);
        AuthResponse response = authService.refresh(new RefreshRequest("old-refresh"));
        assertEquals("access-jwt", response.accessToken());
        assertEquals("raw-refresh", response.refreshToken());
    }

    @Test
    void testLogoutRevokesRefreshToken() {
        authService.logout(new RefreshRequest("old-refresh"));
        verify(refreshTokenService).revoke("old-refresh");
    }
}