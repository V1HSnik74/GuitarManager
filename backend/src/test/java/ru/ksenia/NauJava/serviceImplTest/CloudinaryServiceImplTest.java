package ru.ksenia.NauJava.serviceImplTest;

import com.cloudinary.Cloudinary;
import com.cloudinary.Uploader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import ru.ksenia.NauJava.exception.FileStorageException;
import ru.ksenia.NauJava.service.impl.CloudinaryServiceImpl;

import java.io.IOException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CloudinaryServiceImplTest {
    @Mock private Cloudinary cloudinary;
    @Mock private Uploader uploader;
    @InjectMocks CloudinaryServiceImpl cloudinaryService;
    private final String oldUrl = "https://res.cloudinary.com/demo/image/upload/v123/old.png";
    private final String newUrl = "https://res.cloudinary.com/demo/image/upload/new.png";

    @Test
    void testUploadCorrectFile() throws IOException {
        MockMultipartFile file = new MockMultipartFile("file", "image.png", "image/png", new byte[]{1});
        when(cloudinary.uploader()).thenReturn(uploader);
        when(uploader.upload(any(byte[].class), anyMap()))
                .thenReturn(Map.of("secure_url", newUrl));
        assertEquals(newUrl, cloudinaryService.uploadImage(file).imageUrl());
    }

    @Test
    void testUploadRejectsEmptyOrNullFile() {
        assertThrows(IllegalArgumentException.class, () -> cloudinaryService.uploadImage(null));
        MockMultipartFile empty = new MockMultipartFile("file", "image.png", "image/png", new byte[0]);
        assertThrows(IllegalArgumentException.class, () -> cloudinaryService.uploadImage(empty));
        verifyNoInteractions(cloudinary);
    }

    @Test
    void testUploadRejectsNonImage() {
        MockMultipartFile pdf = new MockMultipartFile("file", "doc.pdf", "application/pdf", new byte[]{1});
        assertThrows(IllegalArgumentException.class, () -> cloudinaryService.uploadImage(pdf));
        MockMultipartFile noType = new MockMultipartFile("file", "image.png", null, new byte[]{1});
        assertThrows(IllegalArgumentException.class, () -> cloudinaryService.uploadImage(noType));
        verifyNoInteractions(cloudinary);
    }

    @Test
    void testUploadWrapsIoExceptionIntoFileStorageException() throws IOException {
        MockMultipartFile file = new MockMultipartFile("file", "image.png", "image/png", new byte[]{1});
        when(cloudinary.uploader()).thenReturn(uploader);
        when(uploader.upload(any(byte[].class), anyMap())).thenThrow(new IOException("ошибка загрузки"));
        assertThrows(FileStorageException.class, () -> cloudinaryService.uploadImage(file));
    }

    @Test
    void testDeleteIgnoresNullAndForeignUrls() {
        cloudinaryService.deleteImageByUrl(null);
        cloudinaryService.deleteImageByUrl("https://test.com/image.png");
        verifyNoInteractions(cloudinary);
    }

    @Test
    void testDeleteExtractsPublicIdWithVersion() throws IOException {
        when(cloudinary.uploader()).thenReturn(uploader);
        cloudinaryService.deleteImageByUrl(oldUrl);
        verify(uploader).destroy(eq("old"), anyMap());
    }

    @Test
    void testDeleteExtractsPublicIdWithoutVersion() throws IOException {
        when(cloudinary.uploader()).thenReturn(uploader);
        cloudinaryService.deleteImageByUrl(newUrl);
        verify(uploader).destroy(eq("new"), anyMap());
    }

    @Test
    void testDeleteWrapsIoExceptionIntoFileStorageException() throws IOException {
        when(cloudinary.uploader()).thenReturn(uploader);
        when(uploader.destroy(anyString(), anyMap())).thenThrow(new IOException("ошибка загрузки"));
        assertThrows(FileStorageException.class, () -> cloudinaryService.deleteImageByUrl(oldUrl));
    }

    @Test
    void testReplaceImageDeletesOldWhenUrlChanged() throws IOException {
        when(cloudinary.uploader()).thenReturn(uploader);
        cloudinaryService.replaceImage(oldUrl, newUrl);
        verify(uploader).destroy(eq("old"), anyMap());
    }

    @Test
    void testReplaceImageDoesNothingWhenSameUrl() {
        cloudinaryService.replaceImage(oldUrl, oldUrl);
        verifyNoInteractions(cloudinary);
    }

    @Test
    void testReplaceImageDoesNothingWhenOldUrlIsNull() {
        cloudinaryService.replaceImage(null, newUrl);
        verifyNoInteractions(cloudinary);
    }

    @Test
    void testReplaceImageDeletesOldWhenNewUrlIsNull() throws IOException {
        when(cloudinary.uploader()).thenReturn(uploader);
        cloudinaryService.replaceImage(oldUrl, null);
        verify(uploader).destroy(eq("old"), anyMap());
    }
}
