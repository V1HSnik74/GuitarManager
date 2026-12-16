package ru.ksenia.NauJava.event;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import lombok.extern.slf4j.Slf4j;
import ru.ksenia.NauJava.service.interfaces.CloudinaryService;

@Component
@Slf4j
public class ImageCleanupListener {
    private final CloudinaryService cloudinaryService;
    @Autowired
    public ImageCleanupListener(CloudinaryService cloudinaryService) {
        this.cloudinaryService = cloudinaryService;
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onImageDelete(ImageDeleteEvent event) {
        try {
            cloudinaryService.deleteImageByUrl(event.imageUrl());
        } catch (Exception e) {
            log.warn("Не удалось удалить изображение из Cloudinary: {}", event.imageUrl(), e);
        }
    }
}
