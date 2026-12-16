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
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import ru.ksenia.NauJava.controller.AuthController;
import ru.ksenia.NauJava.dto.AuthResponse;
import ru.ksenia.NauJava.dto.LoginRequest;
import ru.ksenia.NauJava.dto.RefreshRequest;
import ru.ksenia.NauJava.dto.RegisterRequest;
import ru.ksenia.NauJava.exception.ConflictException;
import ru.ksenia.NauJava.exception.ExceptionControllerAdvice;
import ru.ksenia.NauJava.exception.RefreshTokenException;
import ru.ksenia.NauJava.service.interfaces.AuthService;

import static org.hamcrest.Matchers.equalTo;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthControllerTest {
    @Mock
    private AuthService authService;
    @InjectMocks
    private AuthController authController;

    private final AuthResponse authResponse = new AuthResponse("access-jwt", "refresh-raw", 900);

    @BeforeEach
    void setUp() {
        RestAssuredMockMvc.mockMvc(MockMvcBuilders.standaloneSetup(authController)
                .setControllerAdvice(new ExceptionControllerAdvice()).build());
    }

    @AfterEach
    void tearDown() {
        RestAssuredMockMvc.reset();
    }

    @Test
    void register201ReturnsTokens() {
        RegisterRequest request = new RegisterRequest("guitarist228", "test@test.com", "1234567890");
        when(authService.register(request)).thenReturn(authResponse);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(request)
                .when().post("/api/auth/register")
                .then().statusCode(201).contentType(ContentType.JSON)
                .body("accessToken", equalTo("access-jwt"))
                .body("refreshToken", equalTo("refresh-raw"))
                .body("expiresIn", equalTo(900));
        verify(authService).register(request);
    }

    @Test
    void register400EmptyUsername() {
        RegisterRequest invalid = new RegisterRequest(null, "test@test.com", "1234567890");
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/auth/register")
                .then().statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("username: Логин не должен быть пустым"));
        verifyNoInteractions(authService);
    }

    @Test
    void register400InvalidChars() {
        RegisterRequest invalid = new RegisterRequest("123@ invalid!!", "test@test.com", "1234567890");
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/auth/register")
                .then().statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("username: Логин может содержать только латинские буквы, цифры, точки, дефисы и подчёркивания"));
        verifyNoInteractions(authService);
    }

    @Test
    void register400InvalidEmail() {
        RegisterRequest invalid = new RegisterRequest("guitarist228", "email", "1234567890");
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/auth/register")
                .then().statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("email: Некорректный формат электронной почты"));
        verifyNoInteractions(authService);
    }

    @Test
    void register400ShortPassword() {
        RegisterRequest invalid = new RegisterRequest("guitarist228", "test@test.ru", "123");
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/auth/register")
                .then().statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("password: Пароль должен содержать от 8 до 72 символов"));
        verifyNoInteractions(authService);
    }

    @Test
    void register400EmptyPassword() {
        RegisterRequest invalid = new RegisterRequest("guitarist228", "test@test.ru", null);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/auth/register")
                .then().statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("password: Пароль не должен быть пустым"));
        verifyNoInteractions(authService);
    }

    @Test
    void register409DuplicateEmail() {
        RegisterRequest request = new RegisterRequest("guitarist228", "test@test.com", "1234567890");
        when(authService.register(request))
                .thenThrow(new ConflictException("Пользователь с такой почтой уже существует"));
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(request)
                .when().post("/api/auth/register")
                .then().statusCode(409)
                .body("status", equalTo(409))
                .body("message", equalTo("Пользователь с такой почтой уже существует"));
    }

    @Test
    void register409DuplicateUsername() {
        RegisterRequest request = new RegisterRequest("guitarist228", "test@test.com", "1234567890");
        when(authService.register(request))
                .thenThrow(new ConflictException("Пользователь с таким именем уже существует"));
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(request)
                .when().post("/api/auth/register")
                .then().statusCode(409)
                .body("status", equalTo(409))
                .body("message", equalTo("Пользователь с таким именем уже существует"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"guitarist228", "test@test.com"})
    void login200ReturnsTokens(String login) {
        LoginRequest request = new LoginRequest(login, "1234567890");
        when(authService.login(request)).thenReturn(authResponse);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(request)
                .when().post("/api/auth/login")
                .then().statusCode(200)
                .body("accessToken", equalTo("access-jwt"))
                .body("refreshToken", equalTo("refresh-raw"))
                .body("expiresIn", equalTo(900));
        verify(authService).login(request);
    }

    @ParameterizedTest
    @ValueSource(strings = {"guitarist228", "test@test.com"})
    void login401BadCredentials(String login) {
        LoginRequest request = new LoginRequest(login, "invalid_password");
        when(authService.login(request))
                .thenThrow(new BadCredentialsException("Неверный логин или пароль"));
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(request)
                .when().post("/api/auth/login")
                .then().statusCode(401)
                .body("status", equalTo(401))
                .body("message", equalTo("Ошибка авторизации: Неверный логин или пароль"));
    }

    @Test
    void login400EmptyLogin() {
        LoginRequest invalid = new LoginRequest(null, "1234567890");
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/auth/login")
                .then().statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("login: Логин или email обязателен"));
        verifyNoInteractions(authService);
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
        verifyNoInteractions(authService);
    }

    @Test
    void refresh200ReturnsTokens() {
        RefreshRequest request = new RefreshRequest("old-raw-refresh");
        when(authService.refresh(request)).thenReturn(authResponse);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(request)
                .when().post("/api/auth/refresh")
                .then().statusCode(200)
                .body("accessToken", equalTo("access-jwt"))
                .body("refreshToken", equalTo("refresh-raw"))
                .body("expiresIn", equalTo(900));
        verify(authService).refresh(request);
    }

    @Test
    void refresh400EmptyToken() {
        RefreshRequest invalid = new RefreshRequest(null);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/auth/refresh")
                .then().statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("refreshToken: Refresh-токен не должен быть пустым"));
        verifyNoInteractions(authService);
    }

    @Test
    void refresh401InvalidToken() {
        RefreshRequest invalid = new RefreshRequest("invalid");
        when(authService.refresh(invalid))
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
        when(authService.refresh(expired))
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
        verify(authService).logout(request);
    }

    @Test
    void logout400EmptyToken() {
        RefreshRequest invalid = new RefreshRequest(null);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/auth/logout")
                .then().statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("refreshToken: Refresh-токен не должен быть пустым"));
        verifyNoInteractions(authService);
    }
}