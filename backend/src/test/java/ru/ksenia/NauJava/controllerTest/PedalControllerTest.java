package ru.ksenia.NauJava.controllerTest;

import io.restassured.http.ContentType;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import ru.ksenia.NauJava.controller.PedalController;
import ru.ksenia.NauJava.dto.PedalRequest;
import ru.ksenia.NauJava.dto.PedalResponse;
import ru.ksenia.NauJava.entity.User;
import ru.ksenia.NauJava.enums.PedalTypes;
import ru.ksenia.NauJava.enums.Role;
import ru.ksenia.NauJava.exception.ConflictException;
import ru.ksenia.NauJava.exception.ExceptionControllerAdvice;
import ru.ksenia.NauJava.exception.ResourceNotFoundException;
import ru.ksenia.NauJava.security.CustomUserDetails;
import ru.ksenia.NauJava.service.interfaces.PedalService;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.doThrow;

@ExtendWith(MockitoExtension.class)
public class PedalControllerTest {
    @Mock
    private PedalService pedalService;
    @InjectMocks
    PedalController pedalController;
    private PedalRequest pedalRequest;
    private PedalResponse pedalResponse;
    private final String image = "https://res.cloudinary.com/demo/image/upload/old.png";
    private final String notFoundError = "Педаль не найдена";
    private final String usedInSetupsError = "Нельзя удалить педаль, так как она используется в пресетах";

    @BeforeEach
    void setUp() {
        RestAssuredMockMvc.mockMvc(MockMvcBuilders.standaloneSetup(pedalController)
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .setControllerAdvice(new ExceptionControllerAdvice())
                .build());
        User user = new User("test@test.com", "hashed_password", "guitarist228", Role.USER);
        user.setId(1L);
        CustomUserDetails userDetails = new CustomUserDetails(user);
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities()
        ));
        pedalRequest = new PedalRequest("Ibanez", "Tubescreamer", PedalTypes.OVERDRIVE, null, image);
        pedalResponse = new PedalResponse(10L, "Ibanez", "Tubescreamer", PedalTypes.OVERDRIVE, null, image);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
        RestAssuredMockMvc.reset();
    }

    @Test
    void addPedal201ReturnsPedalResponse() {
        when(pedalService.addPedal(pedalRequest, 1L)).thenReturn(pedalResponse);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(pedalRequest)
                .when().post("/api/pedals").then()
                .statusCode(201).contentType(ContentType.JSON)
                .body("id", equalTo(10))
                .body("brand", equalTo("Ibanez"))
                .body("model", equalTo("Tubescreamer"))
                .body("pedalType", equalTo("OVERDRIVE"))
                .body("description", nullValue())
                .body("imageUrl", equalTo(image));
        verify(pedalService).addPedal(pedalRequest, 1L);
    }

    @Test
    void addPedal400BlankBrand() {
        PedalRequest invalid = new PedalRequest("", "Tubescreamer", PedalTypes.OVERDRIVE, null, image);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/pedals").then()
                .statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("brand: Бренд педали обязателен"));
        verifyNoInteractions(pedalService);
    }

    @Test
    void addPedal400LongModelName() {
        PedalRequest invalid = new PedalRequest("Ibanez", "Tubescreamer".repeat(10), PedalTypes.OVERDRIVE, null, image);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/pedals").then()
                .statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("model: Модель педали не должна превышать 50 символов"));
        verifyNoInteractions(pedalService);
    }

    @Test
    void addPedal400NotNullableFieldIsNull() {
        PedalRequest invalid = new PedalRequest("Ibanez", "Tubescreamer", null, null, image);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/pedals").then()
                .statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("pedalType: Тип педали обязателен"));
        verifyNoInteractions(pedalService);
    }

    @Test
    void addPedal400InvalidImageUrl() {
        PedalRequest invalid = new PedalRequest("Ibanez", "Tubescreamer", PedalTypes.OVERDRIVE, null, "incorrect");
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/pedals").then()
                .statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("imageUrl: Некорректный формат ссылки"));
        verifyNoInteractions(pedalService);
    }

    @Test
    void addPedal404UserNotFound() {
        when(pedalService.addPedal(pedalRequest, 1L))
                .thenThrow(new ResourceNotFoundException("Пользователь не найден"));
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(pedalRequest)
                .when().post("/api/pedals").then()
                .statusCode(404)
                .body("status", equalTo(404))
                .body("message", equalTo("Пользователь не найден"));
    }

    @Test
    void updatePedal200ReturnsPedalResponse() {
        when(pedalService.updatePedal(pedalRequest, 10L, 1L))
                .thenReturn(pedalResponse);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(pedalRequest)
                .when().put("/api/pedals/{id}", "10")
                .then().statusCode(200)
                .body("id", equalTo(10))
                .body("brand", equalTo("Ibanez"))
                .body("model", equalTo("Tubescreamer"))
                .body("pedalType", equalTo("OVERDRIVE"))
                .body("description", nullValue())
                .body("imageUrl", equalTo(image));
        verify(pedalService).updatePedal(pedalRequest, 10L, 1L);
    }

    @Test
    void updatePedal400NotNullableFieldIsNull() {
        PedalRequest invalid = new PedalRequest("Ibanez", "Tubescreamer", null, null, image);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().put("/api/pedals/{id}", "10")
                .then().statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("pedalType: Тип педали обязателен"));
    }

    @Test
    void updatePedal404NotFound() {
        when(pedalService.updatePedal(pedalRequest, 10L, 1L))
                .thenThrow(new ResourceNotFoundException(notFoundError));
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(pedalRequest)
                .when().put("/api/pedals/{id}", "10")
                .then().statusCode(404)
                .body("status", equalTo(404))
                .body("message", equalTo(notFoundError));
    }

    @Test
    void deletePedal204() {
        RestAssuredMockMvc.given().when()
                .delete("/api/pedals/{id}", "10")
                .then().statusCode(204);
        verify(pedalService).deletePedal(10L, 1L);
    }

    @Test
    void deletePedal404NotFound() {
        doThrow(new ResourceNotFoundException(notFoundError))
                .when(pedalService).deletePedal(10L, 1L);
        RestAssuredMockMvc.given().when()
                .delete("/api/pedals/{id}", "10")
                .then().statusCode(404)
                .body("status", equalTo(404))
                .body("message", equalTo(notFoundError));
    }

    @Test
    void deletePedal409UsedInSetups() {
        doThrow(new ConflictException(usedInSetupsError))
                .when(pedalService).deletePedal(10L, 1L);
        RestAssuredMockMvc.given().when()
                .delete("/api/pedals/{id}", "10")
                .then().statusCode(409)
                .body("status", equalTo(409))
                .body("message", equalTo(usedInSetupsError));
    }

    @Test
    void getPedalById200ReturnsPedalResponse() {
        when(pedalService.getPedalById(10L, 1L)).thenReturn(pedalResponse);
        RestAssuredMockMvc.given().when()
                .get("/api/pedals/{id}", "10")
                .then().statusCode(200)
                .contentType(ContentType.JSON)
                .body("id", equalTo(10))
                .body("brand", equalTo("Ibanez"))
                .body("model", equalTo("Tubescreamer"))
                .body("pedalType", equalTo("OVERDRIVE"))
                .body("description", nullValue())
                .body("imageUrl", equalTo(image));
    }

    @Test
    void getPedalById404NotFound() {
        when(pedalService.getPedalById(10L, 1L)).
                thenThrow(new ResourceNotFoundException(notFoundError));
        RestAssuredMockMvc.given().when()
                .get("/api/pedals/{id}", "10")
                .then().statusCode(404)
                .body("message", equalTo(notFoundError));
    }

    @Test
    void getAllPedalsUser200ReturnsList() {
        when(pedalService.getPedalsByUserId(1L)).thenReturn(List.of(pedalResponse));
        RestAssuredMockMvc.given().when()
                .get("/api/pedals")
                .then().statusCode(200)
                .contentType(ContentType.JSON)
                .body("$", hasSize(1))
                .body("[0].id", equalTo(10))
                .body("[0].brand", equalTo("Ibanez"))
                .body("[0].model", equalTo("Tubescreamer"))
                .body("[0].pedalType", equalTo("OVERDRIVE"))
                .body("[0].description", nullValue())
                .body("[0].imageUrl", equalTo(image));
    }

    @Test
    void getAllPedalsUser200ReturnsEmptyList() {
        when(pedalService.getPedalsByUserId(1L)).thenReturn(Collections.emptyList());
        RestAssuredMockMvc.given().when()
                .get("/api/pedals")
                .then().statusCode(200)
                .body("$", hasSize(0));
    }

    @Test
    void getAllPedalsAdmin200ReturnsList() {
        when(pedalService.getAllPedalsAdmin()).thenReturn(List.of(pedalResponse));
        RestAssuredMockMvc.given().when()
                .get("/api/pedals/admin")
                .then().statusCode(200)
                .contentType(ContentType.JSON)
                .body("$", hasSize(1))
                .body("[0].id", equalTo(10))
                .body("[0].brand", equalTo("Ibanez"))
                .body("[0].model", equalTo("Tubescreamer"))
                .body("[0].pedalType", equalTo("OVERDRIVE"))
                .body("[0].description", nullValue())
                .body("[0].imageUrl", equalTo(image));
    }

    @Test
    void getAllPedalsAdmin200ReturnsEmptyList() {
        when(pedalService.getAllPedalsAdmin()).thenReturn(Collections.emptyList());
        RestAssuredMockMvc.given().when()
                .get("/api/pedals/admin")
                .then().statusCode(200)
                .body("$", hasSize(0));
    }

    @Test
    void deletePedalAdmin204() {
        RestAssuredMockMvc.given().when()
                .delete("/api/pedals/admin/{id}", "10")
                .then().statusCode(204);
        verify(pedalService).deletePedalAdmin(10L);
    }

    @Test
    void deletePedalAdmin404NotFound() {
        doThrow(new ResourceNotFoundException(notFoundError))
                .when(pedalService).deletePedalAdmin(10L);
        RestAssuredMockMvc.given().when()
                .delete("/api/pedals/admin/{id}", "10")
                .then().statusCode(404)
                .body("status", equalTo(404))
                .body("message", equalTo(notFoundError));
    }

    @Test
    void deletePedalAdmin409UsedInSetups() {
        doThrow(new ConflictException(usedInSetupsError))
                .when(pedalService).deletePedalAdmin(10L);
        RestAssuredMockMvc.given().when()
                .delete("/api/pedals/admin/{id}", "10")
                .then().statusCode(409)
                .body("status", equalTo(409))
                .body("message", equalTo(usedInSetupsError));
    }
}
