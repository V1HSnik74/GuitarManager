package ru.ksenia.NauJava;

import io.restassured.http.ContentType;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import ru.ksenia.NauJava.controller.SetupController;
import ru.ksenia.NauJava.dto.AmpConfig;
import ru.ksenia.NauJava.dto.PedalSlotRequest;
import ru.ksenia.NauJava.dto.SetupRequest;
import ru.ksenia.NauJava.dto.SetupResponse;
import ru.ksenia.NauJava.entity.*;
import ru.ksenia.NauJava.enums.PedalTypes;
import ru.ksenia.NauJava.enums.Role;
import ru.ksenia.NauJava.exception.ExceptionControllerAdvice;
import ru.ksenia.NauJava.repository.SetupRepository;
import ru.ksenia.NauJava.security.CustomUserDetails;
import ru.ksenia.NauJava.service.interfaces.SetupService;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SetupControllerTest {
    @Mock
    private SetupService setupService;
    @InjectMocks
    private SetupController setupController;
    private SetupRequest setupRequest;
    private SetupResponse setupResponse;

    @BeforeEach
    void setUp() {
        RestAssuredMockMvc.mockMvc(MockMvcBuilders.standaloneSetup(setupController)
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .setControllerAdvice(new ExceptionControllerAdvice())
                .build());
        User user = new User("test@test.com", "hashed_password", "guitarist228", Role.USER);
        user.setId(1L);
        CustomUserDetails userDetails = new CustomUserDetails(user);
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities()));
        setupRequest = new SetupRequest("Setup1", null, null, null, null, null, null, null);
        setupResponse = new SetupResponse(10L, "Setup1", null, null, null, null, null, List.of(), null);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
        RestAssuredMockMvc.reset();
    }

    @Test
    void addSetup200ReturnsSetupResponse() {
        when(setupService.addSetup(setupRequest, 1L)).thenReturn(setupResponse);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(setupRequest)
                .when().post("/api/setups")
                .then().statusCode(200).contentType(ContentType.JSON)
                .body("id", equalTo(10))
                .body("name", equalTo("Setup1"))
                .body("pedalboard", hasSize(0));
        verify(setupService).addSetup(setupRequest, 1L);
    }

    @Test
    void addSetup400BlankName() {
        SetupRequest invalid = new SetupRequest("", null, null, null, null, null, null, null);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/setups")
                .then().statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("name: Название пресета обязательно"));
        verifyNoInteractions(setupService);
    }

    @Test
    void addSetup400NegativeGuitarId() {
        SetupRequest invalid = new SetupRequest("Setup1", null, -1L, null, null, null, null, null);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/setups")
                .then().statusCode(400)
                .body("message", equalTo("guitarId: ID гитары должен быть положительным"));
        verifyNoInteractions(setupService);
    }

    @Test
    void addSetup400InvalidImageUrl() {
        SetupRequest invalid = new SetupRequest("Setup1", null, null, null, null, null, null, "invalid");
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/setups")
                .then().statusCode(400)
                .body("message", equalTo("imageUrl: Некорректный формат ссылки"));
        verifyNoInteractions(setupService);
    }

    @Test
    void addSetup400TooLongDescription() {
        SetupRequest invalid = new SetupRequest("Setup1", "desc".repeat(300), null, null, null, null, null, null);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/setups")
                .then().statusCode(400)
                .body("message", equalTo("description: Описание не должно превышать 1000 символов"));
        verifyNoInteractions(setupService);
    }

    @Test
    void addSetup400PedalboardNullPedalId() {
        SetupRequest invalid = new SetupRequest("Setup1", null, null, null, null, null,
                List.of(new PedalSlotRequest(null, null)), null);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/setups")
                .then().statusCode(400)
                .body("message", equalTo("pedalboard[0].pedalId: ID педали обязателен"));
        verifyNoInteractions(setupService);
    }

    @Test
    void addSetup400AmpConfigTooLongDescription() {
        SetupRequest invalid = new SetupRequest("Setup1", null, null, null, null,
                new AmpConfig(null, null, null, null, null, "desc".repeat(300)), null, null);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/setups")
                .then().statusCode(400)
                .body("message", equalTo("ampConfig.description: Дополнительная информация не должна превышать 1000 символов"));
        verifyNoInteractions(setupService);
    }

    @Test
    void addSetup404UserNotFound() {
        when(setupService.addSetup(setupRequest, 1L))
                .thenThrow(new ResourceNotFoundException("Пользователь не найден"));
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(setupRequest)
                .when().post("/api/setups")
                .then().statusCode(404)
                .body("status", equalTo(404))
                .body("message", equalTo("Пользователь не найден"));
    }

    @Test
    void addSetup404GuitarNotFound() {
        SetupRequest request = new SetupRequest("Setup1", null, 5L, null, null, null, null, null);
        when(setupService.addSetup(request, 1L))
                .thenThrow(new ResourceNotFoundException("Гитара не найдена"));
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(request)
                .when().post("/api/setups")
                .then().statusCode(404)
                .body("message", equalTo("Гитара не найдена"));
    }

    @Test
    void updateSetup200ReturnsSetupResponse() {
        when(setupService.updateSetup(setupRequest, 10L, 1L)).thenReturn(setupResponse);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(setupRequest)
                .when().put("/api/setups/{id}", "10")
                .then().statusCode(200)
                .body("id", equalTo(10))
                .body("name", equalTo("Setup1"));
        verify(setupService).updateSetup(setupRequest, 10L, 1L);
    }

    @Test
    void updateSetup400BlankName() {
        SetupRequest invalid = new SetupRequest("", null, null, null, null, null, null, null);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().put("/api/setups/{id}", "10")
                .then().statusCode(400)
                .body("message", equalTo("name: Название пресета обязательно"));
        verifyNoInteractions(setupService);
    }

    @Test
    void updateSetup404NotFound() {
        when(setupService.updateSetup(setupRequest, 10L, 1L))
                .thenThrow(new ResourceNotFoundException("Пресет не найден"));
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(setupRequest)
                .when().put("/api/setups/{id}", "10")
                .then().statusCode(404)
                .body("message", equalTo("Пресет не найден"));
    }

    @Test
    void deleteSetup204() {
        RestAssuredMockMvc.given()
                .when().delete("/api/setups/{id}", "10")
                .then().statusCode(204);
        verify(setupService).deleteSetup(10L, 1L);
    }

    @Test
    void deleteSetup404NotFound() {
        doThrow(new ResourceNotFoundException("Пресет не найден"))
                .when(setupService).deleteSetup(10L, 1L);
        RestAssuredMockMvc.given()
                .when().delete("/api/setups/{id}", "10")
                .then().statusCode(404)
                .body("message", equalTo("Пресет не найден"));
    }

    @Test
    void getSetupById200ReturnsSetupResponse() {
        when(setupService.getSetupById(10L, 1L)).thenReturn(setupResponse);
        RestAssuredMockMvc.given()
                .when().get("/api/setups/{id}", "10")
                .then().statusCode(200).contentType(ContentType.JSON)
                .body("id", equalTo(10))
                .body("name", equalTo("Setup1"))
                .body("pedalboard", hasSize(0));
    }

    @Test
    void getSetupById404NotFound() {
        when(setupService.getSetupById(10L, 1L))
                .thenThrow(new ResourceNotFoundException("Пресет не найден"));
        RestAssuredMockMvc.given()
                .when().get("/api/setups/{id}", "10")
                .then().statusCode(404)
                .body("message", equalTo("Пресет не найден"));
    }

    @Test
    void getAllSetupsUser200ReturnsList() {
        when(setupService.getAllSetups(1L)).thenReturn(List.of(setupResponse));
        RestAssuredMockMvc.given()
                .when().get("/api/setups")
                .then().statusCode(200).contentType(ContentType.JSON)
                .body("$", hasSize(1))
                .body("[0].id", equalTo(10))
                .body("[0].name", equalTo("Setup1"));
    }

    @Test
    void getAllSetupsUser200EmptyList() {
        when(setupService.getAllSetups(1L)).thenReturn(Collections.emptyList());
        RestAssuredMockMvc.given()
                .when().get("/api/setups")
                .then().statusCode(200)
                .body("$", hasSize(0));
    }

    @Test
    void getAllSetupsAdmin200ReturnsList() {
        when(setupService.getAllSetupsAdmin()).thenReturn(List.of(setupResponse));
        RestAssuredMockMvc.given()
                .when().get("/api/setups/admin")
                .then().statusCode(200)
                .body("$", hasSize(1))
                .body("[0].id", equalTo(10));
    }

    @Test
    void getAllSetupsAdmin200EmptyList() {
        when(setupService.getAllSetupsAdmin()).thenReturn(Collections.emptyList());
        RestAssuredMockMvc.given()
                .when().get("/api/setups/admin")
                .then().statusCode(200)
                .body("$", hasSize(0));
    }

    @Test
    void deleteSetupAdmin204() {
        RestAssuredMockMvc.given()
                .when().delete("/api/setups/admin/{id}", "10")
                .then().statusCode(204);
        verify(setupService).deleteSetupAdmin(10L);
    }

    @Test
    void deleteSetupAdmin404NotFound() {
        doThrow(new ResourceNotFoundException("Пресет не найден"))
                .when(setupService).deleteSetupAdmin(10L);
        RestAssuredMockMvc.given()
                .when().delete("/api/setups/admin/{id}", "10")
                .then().statusCode(404)
                .body("message", equalTo("Пресет не найден"));
    }
}
