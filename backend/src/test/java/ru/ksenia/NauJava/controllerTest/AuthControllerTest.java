package ru.ksenia.NauJava.controllerTest;

import io.restassured.http.ContentType;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import ru.ksenia.NauJava.controller.AuthController;
import ru.ksenia.NauJava.dto.LoginRequest;
import ru.ksenia.NauJava.dto.RefreshRequest;
import ru.ksenia.NauJava.dto.RegisterRequest;
import ru.ksenia.NauJava.entity.RefreshToken;
import ru.ksenia.NauJava.entity.User;
import ru.ksenia.NauJava.enums.Role;
import ru.ksenia.NauJava.exception.ExceptionControllerAdvice;
import ru.ksenia.NauJava.exception.RefreshTokenException;
import ru.ksenia.NauJava.security.CustomUserDetails;
import ru.ksenia.NauJava.security.JwtService;
import ru.ksenia.NauJava.service.interfaces.RefreshTokenService;
import ru.ksenia.NauJava.service.interfaces.UserService;

import static org.hamcrest.Matchers.equalTo;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthControllerTest {
    @Mock
    private UserService userService;
    @Mock
    private JwtService jwtService;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private RefreshTokenService refreshTokenService;
    @InjectMocks
    private AuthController authController;
    private User user;

    @BeforeEach
    void setUp() {
        RestAssuredMockMvc.mockMvc(MockMvcBuilders.standaloneSetup(authController)
                .setControllerAdvice(new ExceptionControllerAdvice()).build());
        user = new User("test@test.com", "hashed_password", "guitarist228", Role.USER);
        user.setId(1L);
    }

    @AfterEach
    void tearDown() {
        RestAssuredMockMvc.reset();
    }

    private void stubTokenCreation() {
        when(jwtService.generateToken(user.getEmail())).thenReturn("access-jwt");
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setRawToken("refresh-raw");
        when(refreshTokenService.create(user)).thenReturn(refreshToken);
        when(jwtService.getExpiration()).thenReturn(900000L);
    }

    @Test
    void register200ReturnsTokens() {
        RegisterRequest request = new RegisterRequest("guitarist228", "test@test.com", "1234567890");
        when(userService.addNewUser(request)).thenReturn(user);
        stubTokenCreation();
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(request)
                .when().post("/api/auth/register")
                .then().statusCode(200).contentType(ContentType.JSON)
                .body("accessToken", equalTo("access-jwt"))
                .body("refreshToken", equalTo("refresh-raw"))
                .body("expiresIn", equalTo(900));
        verify(userService).addNewUser(request);
    }

    @Test
    void register400EmptyUsername() {
        RegisterRequest invalid = new RegisterRequest(null, "test@test.com", "1234567890");
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/auth/register")
                .then().statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("username: Логин не должен быть пустым"));
        verifyNoInteractions(userService);
    }

    @Test
    void register400InvalidChars() {
        RegisterRequest invalid = new RegisterRequest("123@ invalid!!", "test@test.com", "1234567890");
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/auth/register")
                .then().statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("username: Логин может содержать только латинские буквы, цифры, точки, дефисы и подчёркивания"));
        verifyNoInteractions(userService);
    }

    @Test
    void register400InvalidEmail() {
        RegisterRequest invalid = new RegisterRequest("guitarist228", "email", "1234567890");
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/auth/register")
                .then().statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("email: Некорректный формат электронной почты"));
        verifyNoInteractions(userService);
    }

    @Test
    void register400ShortPassword() {
        RegisterRequest invalid = new RegisterRequest("guitarist228", "test@test.ru", "123");
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/auth/register")
                .then().statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("password: Пароль должен содержать от 8 до 72 символов"));
        verifyNoInteractions(userService);
    }

    @Test
    void register400EmptyPassword() {
        RegisterRequest invalid = new RegisterRequest("guitarist228", "test@test.ru", null);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/auth/register")
                .then().statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("password: Пароль не должен быть пустым"));
        verifyNoInteractions(userService);
    }

    @Test
    void register400DuplicateEmail() {
        RegisterRequest request = new RegisterRequest("guitarist228", "test@test.com", "1234567890");
        when(userService.addNewUser(request)).thenThrow(new IllegalArgumentException("Пользователь с такой почтой уже существует"));
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(request)
                .when().post("/api/auth/register")
                .then().statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("Пользователь с такой почтой уже существует"));
    }

    @Test
    void register400DuplicateUsername() {
        RegisterRequest request = new RegisterRequest("guitarist228", "test@test.com", "1234567890");
        when(userService.addNewUser(request)).thenThrow(new IllegalArgumentException("Это имя пользователя уже занято"));
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(request)
                .when().post("/api/auth/register")
                .then().statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("Это имя пользователя уже занято"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"guitarist228", "test@test.com"})
    void login200ReturnsTokens(String login) {
        LoginRequest request = new LoginRequest(login, "1234567890");
        CustomUserDetails userDetails = new CustomUserDetails(user);
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities()
        );
        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(authentication);
        when(userService.getUserByUsernameOrEmail(user.getEmail(), user.getEmail())).thenReturn(user);
        stubTokenCreation();
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(request)
                .when().post("/api/auth/login")
                .then().statusCode(200)
                .body("accessToken", equalTo("access-jwt"))
                .body("refreshToken", equalTo("refresh-raw"))
                .body("expiresIn", equalTo(900));
        verify(userService).getUserByUsernameOrEmail(user.getEmail(), user.getEmail());
    }

    @ParameterizedTest
    @ValueSource(strings = {"guitarist228", "test@test.com"})
    void login401BadCredentials(String login) {
        LoginRequest request = new LoginRequest(login, "invalid_password");
        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenThrow(new BadCredentialsException("Неверный логин или пароль"));
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(request)
                .when().post("/api/auth/login")
                .then().statusCode(401)
                .body("status", equalTo(401))
                .body("message", equalTo("Ошибка авторизации: Неверный логин или пароль"));
        verifyNoInteractions(userService);
    }

    @Test
    void login400EmptyLogin() {
        LoginRequest invalid = new LoginRequest(null, "1234567890");
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/auth/login")
                .then().statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("login: Логин или email обязателен"));
        verifyNoInteractions(userService);
    }

    @ParameterizedTest
    @ValueSource(strings = {"guitarist228", "test@test.com"})
    void login400EmptyPassword(String login) {
        LoginRequest invalid = new LoginRequest(login, null);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/auth/login")
                .then().statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("password: Пароль обязателен"));
        verifyNoInteractions(userService);
    }

    @ParameterizedTest
    @ValueSource(strings = {"guitarist228", "test@test.com"})
    void login404UserNotFound(String login) {
        LoginRequest request = new LoginRequest(login, "1234567890");
        CustomUserDetails userDetails = new CustomUserDetails(user);
        Authentication auth = new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities()
        );
        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(auth);
        when(userService.getUserByUsernameOrEmail(user.getEmail(), user.getEmail()))
                .thenThrow(new ResourceNotFoundException("Пользователь не найден"));
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(request)
                .when().post("/api/auth/login")
                .then().statusCode(404)
                .body("status", equalTo(404))
                .body("message", equalTo("Пользователь не найден"));
    }

    @Test
    void refresh200ReturnsTokens() {
        RefreshRequest request = new RefreshRequest("old-raw-refresh");
        RefreshToken rotated = new RefreshToken();
        rotated.setUser(user);
        rotated.setRawToken("refresh-raw");
        when(refreshTokenService.rotate("old-raw-refresh")).thenReturn(rotated);
        when(jwtService.generateToken(user.getEmail())).thenReturn("access-jwt");
        when(jwtService.getExpiration()).thenReturn(900000L);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(request)
                .when().post("/api/auth/refresh")
                .then().statusCode(200)
                .body("accessToken", equalTo("access-jwt"))
                .body("refreshToken", equalTo("refresh-raw"))
                .body("expiresIn", equalTo(900));
        verify(refreshTokenService).rotate("old-raw-refresh");
        verify(refreshTokenService, never()).create(any());
    }

    @Test
    void refresh400EmptyToken() {
        RefreshRequest invalid = new RefreshRequest(null);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/auth/refresh")
                .then().statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("refreshToken: Refresh-токен не должен быть пустым"));
    }

    @Test
    void refresh401InvalidToken() {
        RefreshRequest invalid = new RefreshRequest("invalid");
        when(refreshTokenService.rotate("invalid"))
                .thenThrow(new RefreshTokenException("REFRESH_TOKEN_INVALID", "Refresh-токен не найден"));
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/auth/refresh")
                .then().statusCode(401)
                .body("status", equalTo(401))
                .body("code", equalTo("REFRESH_TOKEN_INVALID"))
                .body("message", equalTo("Refresh-токен не найден"));
    }

    @Test
    void refresh401ExpiredToken() {
        RefreshRequest expired = new RefreshRequest("expired");
        when(refreshTokenService.rotate("expired"))
                .thenThrow(new RefreshTokenException("REFRESH_TOKEN_EXPIRED", "Срок действия refresh-токена истёк"));
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(expired)
                .when().post("/api/auth/refresh")
                .then().statusCode(401)
                .body("status", equalTo(401))
                .body("code", equalTo("REFRESH_TOKEN_EXPIRED"))
                .body("message", equalTo("Срок действия refresh-токена истёк"));
    }

    @Test
    void logout204RevokesToken() {
        RefreshRequest request = new RefreshRequest("old-raw-refresh");
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(request)
                .when().post("/api/auth/logout")
                .then().statusCode(204);
        verify(refreshTokenService).revoke("old-raw-refresh");
    }

    @Test
    void logout400EmptyToken() {
        RefreshRequest invalid = new RefreshRequest(null);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/auth/logout")
                .then().statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("refreshToken: Refresh-токен не должен быть пустым"));
        verifyNoInteractions(refreshTokenService);
    }
}
