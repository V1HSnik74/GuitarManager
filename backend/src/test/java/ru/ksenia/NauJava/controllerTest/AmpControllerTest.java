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
import ru.ksenia.NauJava.controller.AmpController;
import ru.ksenia.NauJava.dto.AmpRequest;
import ru.ksenia.NauJava.dto.AmpResponse;
import ru.ksenia.NauJava.entity.User;
import ru.ksenia.NauJava.enums.AmpTypes;
import ru.ksenia.NauJava.enums.Role;
import ru.ksenia.NauJava.exception.ConflictException;
import ru.ksenia.NauJava.exception.ExceptionControllerAdvice;
import ru.ksenia.NauJava.exception.ResourceNotFoundException;
import ru.ksenia.NauJava.security.CustomUserDetails;
import ru.ksenia.NauJava.service.interfaces.AmpService;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AmpControllerTest {
    @Mock private AmpService ampService;
    @InjectMocks AmpController ampController;
    private AmpRequest ampRequest;
    private AmpResponse ampResponse;
    private final String image = "https://res.cloudinary.com/demo/image/upload/old.png";
    private final String notFoundError = "Усилитель не найден";
    private final String usedInSetupsError = "Нельзя удалить усилитель, так как он используется в пресетах";

    @BeforeEach
    void setUp() {
        RestAssuredMockMvc.mockMvc(MockMvcBuilders.standaloneSetup(ampController)
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .setControllerAdvice(new ExceptionControllerAdvice())
                .build());
        User user = new User("test@test.com", "hashed_password", "guitarist228", Role.USER);
        user.setId(1L);
        CustomUserDetails userDetails = new CustomUserDetails(user);
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities()
        ));
        ampRequest = new AmpRequest("Peavey", "Vypyr 30", AmpTypes.COMBO, null, image);
        ampResponse = new AmpResponse(10L, "Peavey", "Vypyr 30", AmpTypes.COMBO, null, image);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
        RestAssuredMockMvc.reset();
    }

    @Test
    void addAmp201ReturnsAmpResponse() {
        when(ampService.addAmp(ampRequest, 1L)).thenReturn(ampResponse);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(ampRequest)
                .when().post("/api/amps").then()
                .statusCode(201).contentType(ContentType.JSON)
                .body("id", equalTo(10))
                .body("brand", equalTo("Peavey"))
                .body("model", equalTo("Vypyr 30"))
                .body("ampType", equalTo("COMBO"))
                .body("description", nullValue())
                .body("imageUrl", equalTo(image));
        verify(ampService).addAmp(ampRequest, 1L);
    }

    @Test
    void addAmp400BlankBrand() {
        AmpRequest invalid = new AmpRequest("", "Vypyr 30", AmpTypes.COMBO, null, image);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/amps").then()
                .statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("brand: Бренд усилителя обязателен"));
        verifyNoInteractions(ampService);
    }

    @Test
    void addAmp400LongModelName() {
        AmpRequest invalid = new AmpRequest("Peavey", "Vypyr 30".repeat(10), AmpTypes.COMBO, null, image);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/amps").then()
                .statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("model: Модель усилителя не должна превышать 50 символов"));
        verifyNoInteractions(ampService);
    }

    @Test
    void addAmp400NotNullableFieldIsNull() {
        AmpRequest invalid = new AmpRequest("Peavey", "Vypyr 30", null, null, image);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/amps").then()
                .statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("ampType: Тип усилителя обязателен"));
        verifyNoInteractions(ampService);
    }

    @Test
    void addAmp400InvalidImageUrl() {
        AmpRequest invalid = new AmpRequest("Peavey", "Vypyr 30", AmpTypes.COMBO, null, "incorrect");
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/amps").then()
                .statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("imageUrl: Некорректный формат ссылки"));
        verifyNoInteractions(ampService);
    }

    @Test
    void addAmp404UserNotFound() {
        when(ampService.addAmp(ampRequest, 1L))
                .thenThrow(new ResourceNotFoundException("Пользователь не найден"));
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(ampRequest)
                .when().post("/api/amps").then()
                .statusCode(404)
                .body("status", equalTo(404))
                .body("message", equalTo("Пользователь не найден"));
    }

    @Test
    void updateAmp200ReturnsAmpResponse() {
        when(ampService.updateAmp(ampRequest, 10L, 1L))
                .thenReturn(ampResponse);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(ampRequest)
                .when().put("/api/amps/{id}", "10")
                .then().statusCode(200)
                .body("id", equalTo(10))
                .body("brand", equalTo("Peavey"))
                .body("model", equalTo("Vypyr 30"))
                .body("ampType", equalTo("COMBO"))
                .body("description", nullValue())
                .body("imageUrl", equalTo(image));
        verify(ampService).updateAmp(ampRequest, 10L, 1L);
    }

    @Test
    void updateAmp400NotNullableFieldIsNull() {
        AmpRequest invalid = new AmpRequest("Peavey", "Vypyr 30", null, null, image);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().put("/api/amps/{id}", "10")
                .then().statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("ampType: Тип усилителя обязателен"));
    }

    @Test
    void updateAmp404NotFound() {
        when(ampService.updateAmp(ampRequest, 10L, 1L))
                .thenThrow(new ResourceNotFoundException(notFoundError));
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(ampRequest)
                .when().put("/api/amps/{id}", "10")
                .then().statusCode(404)
                .body("status", equalTo(404))
                .body("message", equalTo(notFoundError));
    }

    @Test
    void deleteAmp204() {
        RestAssuredMockMvc.given().when()
                .delete("/api/amps/{id}", "10")
                .then().statusCode(204);
        verify(ampService).deleteAmp(10L, 1L);
    }

    @Test
    void deleteAmp404NotFound() {
        doThrow(new ResourceNotFoundException(notFoundError))
                .when(ampService).deleteAmp(10L, 1L);
        RestAssuredMockMvc.given().when()
                .delete("/api/amps/{id}", "10")
                .then().statusCode(404)
                .body("status", equalTo(404))
                .body("message", equalTo(notFoundError));
    }

    @Test
    void deleteAmp409UsedInSetups() {
        doThrow(new ConflictException(usedInSetupsError))
                .when(ampService).deleteAmp(10L, 1L);
        RestAssuredMockMvc.given().when()
                .delete("/api/amps/{id}", "10")
                .then().statusCode(409)
                .body("status", equalTo(409))
                .body("message", equalTo(usedInSetupsError));
    }

    @Test
    void getAmpById200ReturnsAmpResponse() {
        when(ampService.getAmpById(10L, 1L)).thenReturn(ampResponse);
        RestAssuredMockMvc.given().when()
                .get("/api/amps/{id}", "10")
                .then().statusCode(200)
                .contentType(ContentType.JSON)
                .body("id", equalTo(10))
                .body("brand", equalTo("Peavey"))
                .body("model", equalTo("Vypyr 30"))
                .body("ampType", equalTo("COMBO"))
                .body("description", nullValue())
                .body("imageUrl", equalTo(image));
    }

    @Test
    void getAmpById404NotFound() {
        when(ampService.getAmpById(10L, 1L)).
                thenThrow(new ResourceNotFoundException(notFoundError));
        RestAssuredMockMvc.given().when()
                .get("/api/amps/{id}", "10")
                .then().statusCode(404)
                .body("message", equalTo(notFoundError));
    }

    @Test
    void getAllAmpsUser200ReturnsList() {
        when(ampService.getAmpsByUserId(1L)).thenReturn(List.of(ampResponse));
        RestAssuredMockMvc.given().when()
                .get("/api/amps")
                .then().statusCode(200)
                .contentType(ContentType.JSON)
                .body("$", hasSize(1))
                .body("[0].id", equalTo(10))
                .body("[0].brand", equalTo("Peavey"))
                .body("[0].model", equalTo("Vypyr 30"))
                .body("[0].ampType", equalTo("COMBO"))
                .body("[0].description", nullValue())
                .body("[0].imageUrl", equalTo(image));
    }

    @Test
    void getAllAmpsUser200ReturnsEmptyList() {
        when(ampService.getAmpsByUserId(1L)).thenReturn(Collections.emptyList());
        RestAssuredMockMvc.given().when()
                .get("/api/amps")
                .then().statusCode(200)
                .body("$", hasSize(0));
    }

    @Test
    void getAllAmpsAdmin200ReturnsList() {
        when(ampService.getAllAmpsAdmin()).thenReturn(List.of(ampResponse));
        RestAssuredMockMvc.given().when()
                .get("/api/amps/admin")
                .then().statusCode(200)
                .contentType(ContentType.JSON)
                .body("$", hasSize(1))
                .body("[0].id", equalTo(10))
                .body("[0].brand", equalTo("Peavey"))
                .body("[0].model", equalTo("Vypyr 30"))
                .body("[0].ampType", equalTo("COMBO"))
                .body("[0].description", nullValue())
                .body("[0].imageUrl", equalTo(image));
    }

    @Test
    void getAllAmpsAdmin200ReturnsEmptyList() {
        when(ampService.getAllAmpsAdmin()).thenReturn(Collections.emptyList());
        RestAssuredMockMvc.given().when()
                .get("/api/amps/admin")
                .then().statusCode(200)
                .body("$", hasSize(0));
    }

    @Test
    void deleteAmpAdmin204() {
        RestAssuredMockMvc.given().when()
                .delete("/api/amps/admin/{id}", "10")
                .then().statusCode(204);
        verify(ampService).deleteAmpAdmin(10L);
    }

    @Test
    void deleteAmpAdmin404NotFound() {
        doThrow(new ResourceNotFoundException(notFoundError))
                .when(ampService).deleteAmpAdmin(10L);
        RestAssuredMockMvc.given().when()
                .delete("/api/amps/admin/{id}", "10")
                .then().statusCode(404)
                .body("status", equalTo(404))
                .body("message", equalTo(notFoundError));
    }

    @Test
    void deleteAmpAdmin409UsedInSetups() {
        doThrow(new ConflictException(usedInSetupsError))
                .when(ampService).deleteAmpAdmin(10L);
        RestAssuredMockMvc.given().when()
                .delete("/api/amps/admin/{id}", "10")
                .then().statusCode(409)
                .body("status", equalTo(409))
                .body("message", equalTo(usedInSetupsError));
    }
}
