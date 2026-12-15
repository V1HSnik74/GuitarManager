package ru.ksenia.NauJava.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import ru.ksenia.NauJava.dto.AuthResponse;
import ru.ksenia.NauJava.dto.ChangePasswordRequest;
import ru.ksenia.NauJava.dto.UpdateProfileResponse;
import ru.ksenia.NauJava.dto.UserProfileResponse;
import ru.ksenia.NauJava.dto.UserUpdateRequest;
import ru.ksenia.NauJava.security.CustomUserDetails;
import ru.ksenia.NauJava.service.interfaces.UserService;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    public UserProfileResponse getMe(@AuthenticationPrincipal CustomUserDetails currUser) {
        return userService.getProfile(currUser.getId());
    }

    @PutMapping("/me")
    public UpdateProfileResponse updateMe(
            @Valid @RequestBody UserUpdateRequest request,
            @AuthenticationPrincipal CustomUserDetails currUser) {
        return userService.updateProfile(currUser.getId(), request);
    }

    @PutMapping("/me/password")
    public AuthResponse changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            @AuthenticationPrincipal CustomUserDetails currUser) {
        return userService.changePassword(currUser.getId(), request);
    }
}
