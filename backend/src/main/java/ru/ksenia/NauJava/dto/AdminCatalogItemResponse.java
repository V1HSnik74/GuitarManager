package ru.ksenia.NauJava.dto;

public record AdminCatalogItemResponse(
        Long id,
        String category,
        String title,
        String subtitle,
        String imageUrl,
        Long ownerId,
        String ownerUsername
) {
}
