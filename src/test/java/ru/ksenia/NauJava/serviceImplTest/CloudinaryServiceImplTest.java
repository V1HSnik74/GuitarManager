package ru.ksenia.NauJava.serviceImplTest;

import com.cloudinary.Cloudinary;
import com.cloudinary.Uploader;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import ru.ksenia.NauJava.service.impl.CloudinaryServiceImpl;

import java.io.IOException;
import java.util.Map;

import static org.codehaus.groovy.runtime.DefaultGroovyMethods.any;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CloudinaryServiceImplTest {
    @Mock private Cloudinary cloudinary;
    @Mock private Uploader uploader;
    @InjectMocks CloudinaryServiceImpl cloudinaryService;
    private final String oldUrl = "https://res.cloudinary.com/demo/image/upload/old.png";
    private final String newUrl = "https://res.cloudinary.com/demo/image/upload/new.png";

    @Test
    void testUploadCorrectFile() throws IOException {
        MockMultipartFile file = new MockMultipartFile("file", "image.png", "image/png", new byte[]{1});
        when(cloudinary.uploader()).thenReturn(uploader);
        when(uploader.upload(any(byte[].class), anyMap()))
                .thenReturn(Map.of("url", newUrl));
        assertEquals(newUrl, cloudinaryService.uploadImage(file).imageUrl());
    }

    @Test
    void testUploadRejectsEmptyOrNullFile() {
        assertThrows(IllegalArgumentException.class, () -> cloudinaryService.uploadImage(null));
        MockMultipartFile empty = new MockMultipartFile("file", "img.png", "image/png", new byte[0]);
        assertThrows(IllegalArgumentException.class, () -> cloudinaryService.uploadImage(empty));
        verifyNoInteractions(cloudinary);
    }

    @Test
    void testUploadRejectsNonImage() {
        MockMultipartFile pdf = new MockMultipartFile("file", "doc.pdf", "application/pdf", new byte[]{1});
        assertThrows(IllegalArgumentException.class, () -> cloudinaryService.uploadImage(pdf));
        MockMultipartFile noType = new MockMultipartFile("file", "img.png", null, new byte[]{1});
        assertThrows(IllegalArgumentException.class, () -> cloudinaryService.uploadImage(noType));
        verifyNoInteractions(cloudinary);
    }
}
