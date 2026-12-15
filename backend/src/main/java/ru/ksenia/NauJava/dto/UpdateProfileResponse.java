package ru.ksenia.NauJava.dto;

public record UpdateProfileResponse(
        UserProfileResponse user,
        String accessToken
) {
}
