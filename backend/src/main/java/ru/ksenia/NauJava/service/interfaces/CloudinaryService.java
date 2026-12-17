package ru.ksenia.NauJava.service.interfaces;

import org.springframework.web.multipart.MultipartFile;
import ru.ksenia.NauJava.dto.ImageUploadResponse;

/**
 * Сервис для работы с Cloudinary (хранилищем изображений пользователей)
 */
public interface CloudinaryService {

    /**
     * Загружает изображение пользователя в облачное хранилище Cloudinary
     * @param file файл изображения
     * @return ссылка на изображение в Cloudinary
     */
    ImageUploadResponse uploadImage(MultipartFile file);

    /**
     * Удаляет изображение из Cloudinary
     * @param imageUrl ссылка на изображение в Cloudinary
     */
    void deleteImageByUrl(String imageUrl);
}
