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
import ru.ksenia.NauJava.controller.CabController;
import ru.ksenia.NauJava.dto.CabRequest;
import ru.ksenia.NauJava.dto.CabResponse;
import ru.ksenia.NauJava.entity.User;
import ru.ksenia.NauJava.enums.Role;
import ru.ksenia.NauJava.exception.ConflictException;
import ru.ksenia.NauJava.exception.ExceptionControllerAdvice;
import ru.ksenia.NauJava.exception.ResourceNotFoundException;
import ru.ksenia.NauJava.security.CustomUserDetails;
import ru.ksenia.NauJava.service.interfaces.CabService;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.doThrow;

@ExtendWith(MockitoExtension.class)
public class CabControllerTest {
    @Mock private CabService cabService;
    @InjectMocks private CabController cabController;
    private CabRequest request;
    private CabResponse response;
    private final String image = "https://res.cloudinary.com/demo/image/upload/old.png";
    private final String notFoundError = "Кабинет не найден";
    private final String usedInSetupsError = "Нельзя удалить кабинет, так как он используется в пресетах";

    @BeforeEach
    void setUp() {
        RestAssuredMockMvc.mockMvc(MockMvcBuilders.standaloneSetup(cabController)
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .setControllerAdvice(new ExceptionControllerAdvice())
                .build());
        User user = new User("test@test.com", "hashed_password", "guitarist228", Role.USER);
        user.setId(1L);
        CustomUserDetails userDetails = new CustomUserDetails(user);
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities()
        ));
        request = new CabRequest("Marshall", "1960A", "Celestion 4*12", null, image);
        response = new CabResponse(10L, "Marshall", "1960A", "Celestion 4*12", null, image);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
        RestAssuredMockMvc.reset();
    }

    @Test
    void addCab201ReturnsCabResponse() {
        when(cabService.addCab(request, 1L)).thenReturn(response);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(request)
                .when().post("/api/cabs").then()
                .statusCode(201).contentType(ContentType.JSON)
                .body("id", equalTo(10))
                .body("brand", equalTo("Marshall"))
                .body("model", equalTo("1960A"))
                .body("speakers", equalTo("Celestion 4*12"))
                .body("description", nullValue())
                .body("imageUrl", equalTo(image));
        verify(cabService).addCab(request, 1L);
    }

    @Test
    void addCab400BlankBrand() {
        CabRequest invalid = new CabRequest("", "1960A", "Celestion 4*12", null, image);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/cabs").then()
                .statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("brand: Бренд кабинета обязателен"));
        verifyNoInteractions(cabService);
    }

    @Test
    void addCab400LongModelName() {
        CabRequest invalid = new CabRequest("Marshall", "1960A".repeat(15), "Celestion 4*12", null, image);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/cabs").then()
                .statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("model: Модель кабинета не должна превышать 50 символов"));
        verifyNoInteractions(cabService);
    }

    @Test
    void addCab400NotNullableFieldIsNull() {
        CabRequest invalid = new CabRequest(null, "1960A", "Celestion 4*12", null, image);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/cabs").then()
                .statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("brand: Бренд кабинета обязателен"));
        verifyNoInteractions(cabService);
    }

    @Test
    void addCab400InvalidImageUrl() {
        CabRequest invalid = new CabRequest("Marshall", "1960A", "Celestion 4*12", null, "incorrect");
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().post("/api/cabs").then()
                .statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("imageUrl: Некорректный формат ссылки"));
        verifyNoInteractions(cabService);
    }

    @Test
    void addCab404UserNotFound() {
        when(cabService.addCab(request, 1L))
                .thenThrow(new ResourceNotFoundException("Пользователь не найден"));
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(request)
                .when().post("/api/cabs").then()
                .statusCode(404)
                .body("status", equalTo(404))
                .body("message", equalTo("Пользователь не найден"));
    }

    @Test
    void updateCab200ReturnsCabResponse() {
        when(cabService.updateCab(request, 10L, 1L))
                .thenReturn(response);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(request)
                .when().put("/api/cabs/{id}", "10")
                .then().statusCode(200)
                .body("id", equalTo(10))
                .body("brand", equalTo("Marshall"))
                .body("model", equalTo("1960A"))
                .body("speakers", equalTo("Celestion 4*12"))
                .body("description", nullValue())
                .body("imageUrl", equalTo(image));
        verify(cabService).updateCab(request, 10L, 1L);
    }

    @Test
    void updateCab400NotNullableFieldIsNull() {
        CabRequest invalid = new CabRequest(null, "1960A", "Celestion 4*12", null, image);
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(invalid)
                .when().put("/api/cabs/{id}", "10")
                .then().statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("brand: Бренд кабинета обязателен"));
    }

    @Test
    void updateCab404NotFound() {
        when(cabService.updateCab(request, 10L, 1L))
                .thenThrow(new ResourceNotFoundException(notFoundError));
        RestAssuredMockMvc.given().contentType(ContentType.JSON).body(request)
                .when().put("/api/cabs/{id}", "10")
                .then().statusCode(404)
                .body("status", equalTo(404))
                .body("message", equalTo(notFoundError));
    }

    @Test
    void deleteCab204() {
        RestAssuredMockMvc.given().when()
                .delete("/api/cabs/{id}", "10")
                .then().statusCode(204);
        verify(cabService).deleteCab(10L, 1L);
    }

    @Test
    void deleteCab404NotFound() {
        doThrow(new ResourceNotFoundException(notFoundError))
                .when(cabService).deleteCab(10L, 1L);
        RestAssuredMockMvc.given().when()
                .delete("/api/cabs/{id}", "10")
                .then().statusCode(404)
                .body("status", equalTo(404))
                .body("message", equalTo(notFoundError));
    }

    @Test
    void deleteCab409UsedInSetups() {
        doThrow(new ConflictException(usedInSetupsError))
                .when(cabService).deleteCab(10L, 1L);
        RestAssuredMockMvc.given().when()
                .delete("/api/cabs/{id}", "10")
                .then().statusCode(409)
                .body("status", equalTo(409))
                .body("message", equalTo(usedInSetupsError));
    }

    @Test
    void getCabById200ReturnsCabResponse() {
        when(cabService.getCabById(10L, 1L)).thenReturn(response);
        RestAssuredMockMvc.given().when()
                .get("/api/cabs/{id}", "10")
                .then().statusCode(200)
                .contentType(ContentType.JSON)
                .body("id", equalTo(10))
                .body("brand", equalTo("Marshall"))
                .body("model", equalTo("1960A"))
                .body("speakers", equalTo("Celestion 4*12"))
                .body("description", nullValue())
                .body("imageUrl", equalTo(image));
    }

    @Test
    void getCabById404NotFound() {
        when(cabService.getCabById(10L, 1L)).
                thenThrow(new ResourceNotFoundException(notFoundError));
        RestAssuredMockMvc.given().when()
                .get("/api/cabs/{id}", "10")
                .then().statusCode(404)
                .body("message", equalTo(notFoundError));
    }

    @Test
    void getAllCabsUser200ReturnsList() {
        when(cabService.getAllCabsByUser(1L)).thenReturn(List.of(response));
        RestAssuredMockMvc.given().when()
                .get("/api/cabs")
                .then().statusCode(200)
                .contentType(ContentType.JSON)
                .body("$", hasSize(1))
                .body("[0].id", equalTo(10))
                .body("[0].brand", equalTo("Marshall"))
                .body("[0].model", equalTo("1960A"))
                .body("[0].speakers", equalTo("Celestion 4*12"))
                .body("[0].description", nullValue())
                .body("[0].imageUrl", equalTo(image));
    }

    @Test
    void getAllCabsUser200ReturnsEmptyList() {
        when(cabService.getAllCabsByUser(1L)).thenReturn(Collections.emptyList());
        RestAssuredMockMvc.given().when()
                .get("/api/cabs")
                .then().statusCode(200)
                .body("$", hasSize(0));
    }

    @Test
    void getAllCabsAdmin200ReturnsList() {
        when(cabService.getAllCabsAdmin()).thenReturn(List.of(response));
        RestAssuredMockMvc.given().when()
                .get("/api/cabs/admin")
                .then().statusCode(200)
                .contentType(ContentType.JSON)
                .body("$", hasSize(1))
                .body("[0].id", equalTo(10))
                .body("[0].brand", equalTo("Marshall"))
                .body("[0].model", equalTo("1960A"))
                .body("[0].speakers", equalTo("Celestion 4*12"))
                .body("[0].description", nullValue())
                .body("[0].imageUrl", equalTo(image));
    }

    @Test
    void getAllCabsAdmin200ReturnsEmptyList() {
        when(cabService.getAllCabsAdmin()).thenReturn(Collections.emptyList());
        RestAssuredMockMvc.given().when()
                .get("/api/cabs/admin")
                .then().statusCode(200)
                .body("$", hasSize(0));
    }

    @Test
    void deleteCabAdmin204() {
        RestAssuredMockMvc.given().when()
                .delete("/api/cabs/admin/{id}", "10")
                .then().statusCode(204);
        verify(cabService).deleteCabAdmin(10L);
    }

    @Test
    void deleteCabAdmin404NotFound() {
        doThrow(new ResourceNotFoundException(notFoundError))
                .when(cabService).deleteCabAdmin(10L);
        RestAssuredMockMvc.given().when()
                .delete("/api/cabs/admin/{id}", "10")
                .then().statusCode(404)
                .body("status", equalTo(404))
                .body("message", equalTo(notFoundError));
    }

    @Test
    void deleteCabAdmin409UsedInSetups() {
        doThrow(new ConflictException(usedInSetupsError))
                .when(cabService).deleteCabAdmin(10L);
        RestAssuredMockMvc.given().when()
                .delete("/api/cabs/admin/{id}", "10")
                .then().statusCode(409)
                .body("status", equalTo(409))
                .body("message", equalTo(usedInSetupsError));
    }
}
