package ru.ksenia.NauJava.service.interfaces;

import ru.ksenia.NauJava.dto.AuthResponse;
import ru.ksenia.NauJava.dto.ChangePasswordRequest;
import ru.ksenia.NauJava.dto.UpdateProfileResponse;
import ru.ksenia.NauJava.dto.UserProfileResponse;
import ru.ksenia.NauJava.dto.UserUpdateRequest;

public interface UserService {
    UserProfileResponse getProfile(Long id);
    UpdateProfileResponse updateProfile(Long id, UserUpdateRequest request);
    AuthResponse changePassword(Long id, ChangePasswordRequest request);
}
