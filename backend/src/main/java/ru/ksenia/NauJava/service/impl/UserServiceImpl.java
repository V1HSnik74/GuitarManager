package ru.ksenia.NauJava.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ru.ksenia.NauJava.dto.AuthResponse;
import ru.ksenia.NauJava.dto.ChangePasswordRequest;
import ru.ksenia.NauJava.dto.RegisterRequest;
import ru.ksenia.NauJava.dto.UpdateProfileResponse;
import ru.ksenia.NauJava.dto.UserProfileResponse;
import ru.ksenia.NauJava.dto.UserUpdateRequest;
import ru.ksenia.NauJava.entity.RefreshToken;
import ru.ksenia.NauJava.entity.User;
import ru.ksenia.NauJava.enums.Role;
import ru.ksenia.NauJava.exception.ResourceNotFoundException;
import ru.ksenia.NauJava.repository.UserRepository;
import ru.ksenia.NauJava.security.JwtService;
import ru.ksenia.NauJava.service.interfaces.RefreshTokenService;
import ru.ksenia.NauJava.service.interfaces.UserService;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    @Autowired
    public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService, RefreshTokenService refreshTokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    @Override
    public User addNewUser(RegisterRequest request) {
        String username = request.username().trim();
        String email = request.email().trim();
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Пользователь с такой почтой уже существует");
        }
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Это имя пользователя уже занято");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.USER);
        user.setEmail(email);
        return userRepository.save(user);
    }

    @Override
    public User getUserByUsernameOrEmail(String username, String email) {
        return userRepository.findByEmailOrUsername(email, username).orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(Long id) {
        User user = getUser(id);
        return UserProfileResponse.fromEntity(user);
    }

    @Override
    @Transactional
    public UpdateProfileResponse updateProfile(Long id, UserUpdateRequest request) {
        User user = getUser(id);
        String newUsername = request.username().trim();
        String newEmail = request.email().trim();
        if (userRepository.existsByEmailAndIdNot(newEmail, id)) {
            throw new IllegalArgumentException("Пользователь с такой почтой уже существует");
        }
        if (userRepository.existsByUsernameAndIdNot(newUsername, id)) {
            throw new IllegalArgumentException("Пользователь с таким именем уже существует");
        }
        user.setUsername(newUsername);
        user.setEmail(newEmail);
        User saved = userRepository.save(user);
        String freshAccessToken  = jwtService.generateToken(saved.getEmail());
        return new UpdateProfileResponse(UserProfileResponse.fromEntity(saved), freshAccessToken);
    }

    @Override
    @Transactional
    public AuthResponse changePassword(Long id, ChangePasswordRequest request) {
        User user = getUser(id);
        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Неверный пароль");
        }
        if (passwordEncoder.matches(request.newPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Новый пароль должен отличаться от текущего");
        }
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
        refreshTokenService.revokeAllForUser(id);
        RefreshToken newRefreshToken = refreshTokenService.create(user);
        String newAccessToken = jwtService.generateToken(user.getEmail());
        return new AuthResponse(newAccessToken, newRefreshToken.getRawToken(), jwtService.getExpiration() / 1000);
    }

    private User getUser(Long id) {
        return userRepository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Пользователь не найден")
        );
    }
}
