package ru.ksenia.NauJava.dto;

import ru.ksenia.NauJava.entity.User;

public record UserProfileResponse (
    Long id,
    String username,
    String email
) {
    public static UserProfileResponse fromEntity(User user) {
        return new UserProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail()
        );
    }
}
