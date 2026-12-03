package ru.ksenia.NauJava.controllerTest;

import io.restassured.http.ContentType;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.multipart.MultipartFile;
import ru.ksenia.NauJava.controller.CloudinaryController;
import ru.ksenia.NauJava.dto.ImageUploadResponse;
import ru.ksenia.NauJava.exception.ExceptionControllerAdvice;
import ru.ksenia.NauJava.exception.FileStorageException;
import ru.ksenia.NauJava.service.interfaces.CloudinaryService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CloudinaryControllerTest {
    @Mock
    private CloudinaryService cloudinaryService;
    @InjectMocks private CloudinaryController cloudinaryController;

    private final byte[] image = "fake_image".getBytes(StandardCharsets.UTF_8);

    @BeforeEach
    void setUp() {
        RestAssuredMockMvc.mockMvc(MockMvcBuilders.standaloneSetup(cloudinaryController)
                .setControllerAdvice(new ExceptionControllerAdvice())
                .build());
    }

    @AfterEach
    void tearDown() {
        RestAssuredMockMvc.reset();
    }

    @Test
    void upload200ReturnsImageUrl() throws IOException {
        String imageUrl = "https://res.cloudinary.com/demo/image/upload/old.png";
        when(cloudinaryService.uploadImage(any(MultipartFile.class)))
                .thenReturn(new ImageUploadResponse(imageUrl));
        RestAssuredMockMvc.given()
                .multiPart("file", "image.png", image, "image/png")
                .when().post("/api/files/upload")
                .then().statusCode(200).contentType(ContentType.JSON)
                .body("imageUrl", equalTo(imageUrl));
        ArgumentCaptor<MultipartFile> captor = ArgumentCaptor.forClass(MultipartFile.class);
        verify(cloudinaryService).uploadImage(captor.capture());
        MultipartFile received = captor.getValue();
        assertEquals("image.png", received.getOriginalFilename());
        assertEquals("image/png", received.getContentType());
        assertArrayEquals(image, received.getBytes());
    }

    @Test
    void upload400EmptyFile() {
        when(cloudinaryService.uploadImage(any(MultipartFile.class)))
                .thenThrow(new IllegalArgumentException("Файл не выбран"));
        RestAssuredMockMvc.given()
                .multiPart("file", "empty.png", new byte[0], "image/png")
                .when().post("/api/files/upload")
                .then().statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("Файл не выбран"));
    }

    @Test
    void upload400NotImage() {
        when(cloudinaryService.uploadImage(any(MultipartFile.class)))
                .thenThrow(new IllegalArgumentException("Допускается загрузка только изображений"));
        RestAssuredMockMvc.given()
                .multiPart("file", "text.txt", "text".getBytes(StandardCharsets.UTF_8), "text/plain")
                .when().post("/api/files/upload")
                .then().statusCode(400)
                .body("status", equalTo(400))
                .body("message", equalTo("Допускается загрузка только изображений"));
    }

    @Test
    void upload502StorageError() {
        when(cloudinaryService.uploadImage(any(MultipartFile.class)))
                .thenThrow(new FileStorageException("Ошибка при загрузке изображения", new IOException("connection reset")));
        RestAssuredMockMvc.given()
                .multiPart("file", "photo.png", image, "image/png")
                .when().post("/api/files/upload")
                .then().statusCode(502)
                .body("status", equalTo(502))
                .body("message", equalTo("Ошибка Cloudinary: Ошибка при загрузке изображения"));
    }
}
