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
import ru.ksenia.NauJava.controller.GuitarController;
import ru.ksenia.NauJava.dto.GuitarRequest;
import ru.ksenia.NauJava.dto.GuitarResponse;
import ru.ksenia.NauJava.entity.User;
import ru.ksenia.NauJava.enums.Role;
import ru.ksenia.NauJava.exception.ConflictException;
import ru.ksenia.NauJava.exception.ExceptionControllerAdvice;
import ru.ksenia.NauJava.exception.ResourceNotFoundException;
import ru.ksenia.NauJava.security.CustomUserDetails;
import ru.ksenia.NauJava.service.interfaces.GuitarService;

import java.util.Collections;
import java.util.List;


import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.doThrow;

@ExtendWith(MockitoExtension.class)
public class GuitarControllerTest {
    @Mock
    private GuitarService guitarService;
    @InjectMocks
    private GuitarController guitarController;
    private GuitarRequest request;
    private GuitarResponse response;
    private final String image = "https://res.cloudinary.com/demo/image/upload/old.png";
    private final String notFoundError = "Гитара не найдена";
    private final String usedInSetupsError = "Нельзя удалить гитару, так как она используется в пресетах";

    @BeforeEach
    void setUp() {
        RestAssuredMockMvc.mockMvc(MockMvcBuilders.standaloneSetup(guitarController)
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .setControllerAdvice(new ExceptionControllerAdvice())
                .build());
        User user = new User("test@test.com", "hashed_password", "guitarist228", Role.USER);
        user.setId(1L);
        CustomUserDetails userDetails = new CustomUserDetails(user);
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities()
        ));
        request = new GuitarRequest("Ibanez", "Roadstar II", 6, "HSS", "Superstrat", null, image);
        response = new GuitarResponse(10L, "Ibanez", "Roadstar II", 6, "HSS", "Superstrat", null, image);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
        RestAssuredMockMvc.reset();
    }

    @Test
    void addGuitar201ReturnsGuitarResponse() {
        when(guitarService.addGuitar(request, 1L)).thenReturn(response);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(request)
                .when().post("/api/guitars").then()
                .statusCode(201).contentType(ContentType.JSON)
                .body("id", equalTo(10))
                .body("brand", equalTo("Ibanez"))
                .body("model", equalTo("Roadstar II"))
                .body("stringsCount", equalTo(6))
                .body("pickupType", equalTo("HSS"))
                .body("guitarType", equalTo("Superstrat"))
                .body("description", nullValue())
                .body("imageUrl", equalTo(image));
        verify(guitarService).addGuitar(request, 1L);
    }

    @Test
    void addGuitar400BlankBrand() {
        GuitarRequest invalid = new GuitarRequest("", "Roadstar II", 6, "HSS", "Superstrat", null, image);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/guitars").then()
                .statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("brand: Бренд гитары обязателен"));
        verifyNoInteractions(guitarService);
    }

    @Test
    void addGuitar400LongModelName() {
        GuitarRequest invalid = new GuitarRequest("Ibanez", "Roadstar II".repeat(8), 6, "HSS", "Superstrat", null, image);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/guitars").then()
                .statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("model: Модель гитары не должна превышать 50 символов"));
        verifyNoInteractions(guitarService);
    }

    @Test
    void addGuitar400NotNullableFieldIsNull() {
        GuitarRequest invalid = new GuitarRequest("Ibanez", "Roadstar II", 6, null, "Superstrat", null, image);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/guitars").then()
                .statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("pickupType: Тип звукоснимателей обязателен"));
        verifyNoInteractions(guitarService);
    }

    @Test
    void addGuitar400StringsCountIsNegative() {
        GuitarRequest invalid = new GuitarRequest("Ibanez", "Roadstar II", -6, "HSS", "Superstrat", null, image);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/guitars").then()
                .statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("stringsCount: Количество струн должно быть больше 0"));
        verifyNoInteractions(guitarService);
    }

    @Test
    void addGuitar400InvalidImageUrl() {
        GuitarRequest invalid = new GuitarRequest("Ibanez", "Roadstar II", 6, "HSS", "Superstrat", null, "incorrect");
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/guitars").then()
                .statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("imageUrl: Некорректный формат ссылки"));
        verifyNoInteractions(guitarService);
    }

    @Test
    void addGuitar404UserNotFound() {
        when(guitarService.addGuitar(request, 1L))
                .thenThrow(new ResourceNotFoundException("Пользователь не найден"));
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(request)
                .when().post("/api/guitars").then()
                .statusCode(404)
                .body("status", equalTo(404))
                .body("message", equalTo("Пользователь не найден"));
    }

    @Test
    void updateGuitar200ReturnsGuitarResponse() {
        when(guitarService.updateGuitar(request, 10L, 1L))
                .thenReturn(response);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(request)
                .when().put("/api/guitars/{id}", "10")
                .then().statusCode(200)
                .body("id", equalTo(10))
                .body("brand", equalTo("Ibanez"))
                .body("model", equalTo("Roadstar II"))
                .body("stringsCount", equalTo(6))
                .body("pickupType", equalTo("HSS"))
                .body("guitarType", equalTo("Superstrat"))
                .body("description", nullValue())
                .body("imageUrl", equalTo(image));
        verify(guitarService).updateGuitar(request, 10L, 1L);
    }

    @Test
    void updateGuitar400NotNullableFieldIsNull() {
        GuitarRequest invalid = new GuitarRequest(null, "Roadstar II", 6, "HSS", "Superstrat", null, image);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().put("/api/guitars/{id}", "10")
                .then().statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("brand: Бренд гитары обязателен"));
    }

    @Test
    void updateGuitar404NotFound() {
        when(guitarService.updateGuitar(request, 10L, 1L))
                .thenThrow(new ResourceNotFoundException(notFoundError));
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(request)
                .when().put("/api/guitars/{id}", "10")
                .then().statusCode(404)
                .body("status", equalTo(404))
                .body("message", equalTo(notFoundError));
    }

    @Test
    void deleteGuitar204() {
        RestAssuredMockMvc.given().when()
                .delete("/api/guitars/{id}", "10")
                .then().statusCode(204);
        verify(guitarService).deleteGuitar(10L, 1L);
    }

    @Test
    void deleteGuitar404NotFound() {
        doThrow(new ResourceNotFoundException(notFoundError))
                .when(guitarService).deleteGuitar(10L, 1L);
        RestAssuredMockMvc.given().when()
                .delete("/api/guitars/{id}", "10")
                .then().statusCode(404)
                .body("status", equalTo(404))
                .body("message", equalTo(notFoundError));
    }

    @Test
    void deleteGuitar409UsedInSetups() {
        doThrow(new ConflictException(usedInSetupsError))
                .when(guitarService).deleteGuitar(10L, 1L);
        RestAssuredMockMvc.given().when()
                .delete("/api/guitars/{id}", "10")
                .then().statusCode(409)
                .body("status", equalTo(409))
                .body("message", equalTo(usedInSetupsError));
    }

    @Test
    void getGuitarById200ReturnsGuitarResponse() {
        when(guitarService.getGuitarById(10L, 1L)).thenReturn(response);
        RestAssuredMockMvc.given().when()
                .get("/api/guitars/{id}", "10")
                .then().statusCode(200)
                .contentType(ContentType.JSON)
                .body("id", equalTo(10))
                .body("brand", equalTo("Ibanez"))
                .body("model", equalTo("Roadstar II"))
                .body("stringsCount", equalTo(6))
                .body("pickupType", equalTo("HSS"))
                .body("guitarType", equalTo("Superstrat"))
                .body("description", nullValue())
                .body("imageUrl", equalTo(image));
    }

    @Test
    void getGuitarById404NotFound() {
        when(guitarService.getGuitarById(10L, 1L)).
                thenThrow(new ResourceNotFoundException(notFoundError));
        RestAssuredMockMvc.given().when()
                .get("/api/guitars/{id}", "10")
                .then().statusCode(404)
                .body("message", equalTo(notFoundError));
    }

    @Test
    void getAllGuitarsUser200ReturnsList() {
        when(guitarService.getAllGuitarsByUserId(1L)).thenReturn(List.of(response));
        RestAssuredMockMvc.given().when()
                .get("/api/guitars")
                .then().statusCode(200)
                .contentType(ContentType.JSON)
                .body("$", hasSize(1))
                .body("[0].id", equalTo(10))
                .body("[0].brand", equalTo("Ibanez"))
                .body("[0].model", equalTo("Roadstar II"))
                .body("[0].stringsCount", equalTo(6))
                .body("[0].pickupType", equalTo("HSS"))
                .body("[0].guitarType", equalTo("Superstrat"))
                .body("[0].description", nullValue())
                .body("[0].imageUrl", equalTo(image));
    }

    @Test
    void getAllGuitarsUser200ReturnsEmptyList() {
        when(guitarService.getAllGuitarsByUserId(1L)).thenReturn(Collections.emptyList());
        RestAssuredMockMvc.given().when()
                .get("/api/guitars")
                .then().statusCode(200)
                .body("$", hasSize(0));
    }

    @Test
    void getAllGuitarsAdmin200ReturnsList() {
        when(guitarService.getAllGuitarsAdmin()).thenReturn(List.of(response));
        RestAssuredMockMvc.given().when()
                .get("/api/guitars/admin")
                .then().statusCode(200)
                .contentType(ContentType.JSON)
                .body("$", hasSize(1))
                .body("[0].id", equalTo(10))
                .body("[0].brand", equalTo("Ibanez"))
                .body("[0].model", equalTo("Roadstar II"))
                .body("[0].stringsCount", equalTo(6))
                .body("[0].pickupType", equalTo("HSS"))
                .body("[0].guitarType", equalTo("Superstrat"))
                .body("[0].description", nullValue())
                .body("[0].imageUrl", equalTo(image));
    }

    @Test
    void getAllGuitarsAdmin200ReturnsEmptyList() {
        when(guitarService.getAllGuitarsAdmin()).thenReturn(Collections.emptyList());
        RestAssuredMockMvc.given().when()
                .get("/api/guitars/admin")
                .then().statusCode(200)
                .body("$", hasSize(0));
    }

    @Test
    void deleteGuitarAdmin204() {
        RestAssuredMockMvc.given().when()
                .delete("/api/guitars/admin/{id}", "10")
                .then().statusCode(204);
        verify(guitarService).deleteGuitarAdmin(10L);
    }

    @Test
    void deleteGuitarAdmin404NotFound() {
        doThrow(new ResourceNotFoundException(notFoundError))
                .when(guitarService).deleteGuitarAdmin(10L);
        RestAssuredMockMvc.given().when()
                .delete("/api/guitars/admin/{id}", "10")
                .then().statusCode(404)
                .body("status", equalTo(404))
                .body("message", equalTo(notFoundError));
    }

    @Test
    void deleteGuitarAdmin409UsedInSetups() {
        doThrow(new ConflictException(usedInSetupsError))
                .when(guitarService).deleteGuitarAdmin(10L);
        RestAssuredMockMvc.given().when()
                .delete("/api/guitars/admin/{id}", "10")
                .then().statusCode(409)
                .body("status", equalTo(409))
                .body("message", equalTo(usedInSetupsError));
    }
}
