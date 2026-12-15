package ru.ksenia.NauJava.service.interfaces;

import ru.ksenia.NauJava.dto.AuthResponse;
import ru.ksenia.NauJava.dto.ChangePasswordRequest;
import ru.ksenia.NauJava.dto.RegisterRequest;
import ru.ksenia.NauJava.dto.UpdateProfileResponse;
import ru.ksenia.NauJava.dto.UserProfileResponse;
import ru.ksenia.NauJava.dto.UserUpdateRequest;
import ru.ksenia.NauJava.entity.User;

public interface UserService {
    User addNewUser(RegisterRequest request);
    User getUserByUsernameOrEmail(String username, String email);
    UserProfileResponse getProfile(Long id);
    UpdateProfileResponse updateProfile(Long id, UserUpdateRequest request);
    AuthResponse changePassword(Long id, ChangePasswordRequest request);
}
