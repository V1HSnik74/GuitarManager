package ru.ksenia.NauJava.event;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
public class ImageCleanupPublisher {
    private final ApplicationEventPublisher eventPublisher;

    @Autowired
    public ImageCleanupPublisher(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    public void deleteAfterCommit(String imageUrl) {
        if (imageUrl != null && !imageUrl.isBlank())
            eventPublisher.publishEvent(new ImageDeleteEvent(imageUrl));
    }

    public void replaceAfterCommit(String oldUrl, String newUrl) {
        if (oldUrl != null && !oldUrl.equals(newUrl))
            deleteAfterCommit(oldUrl);
    }
}
