package ru.ksenia.NauJava.service.impl;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import ru.ksenia.NauJava.dto.AuthResponse;
import ru.ksenia.NauJava.dto.LoginRequest;
import ru.ksenia.NauJava.dto.RefreshRequest;
import ru.ksenia.NauJava.dto.RegisterRequest;
import ru.ksenia.NauJava.entity.RefreshToken;
import ru.ksenia.NauJava.entity.User;
import ru.ksenia.NauJava.enums.Role;
import ru.ksenia.NauJava.exception.ConflictException;
import ru.ksenia.NauJava.repository.UserRepository;
import ru.ksenia.NauJava.security.CustomUserDetails;
import ru.ksenia.NauJava.security.JwtService;
import ru.ksenia.NauJava.service.interfaces.AuthService;
import ru.ksenia.NauJava.service.interfaces.RefreshTokenService;

@Service
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public AuthServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JwtService jwtService, RefreshTokenService refreshTokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }


    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String username = request.username().trim();
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("Пользователь с такой почтой уже существует");
        }
        if (userRepository.existsByUsername(username)) {
            throw new ConflictException("Пользователь с таким именем уже существует");
        }
        User user = new User(email, passwordEncoder.encode(request.password()), username, Role.USER);
        User saved = userRepository.save(user);
        RefreshToken refreshToken = refreshTokenService.create(saved);
        return buildAuthResponse(saved.getEmail(), refreshToken);
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.login().trim(), request.password())
        );
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        User userRef = userRepository.getReferenceById(userDetails.getId());
        RefreshToken refreshToken = refreshTokenService.create(userRef);
        return buildAuthResponse(userDetails.getUsername(), refreshToken);
    }

    @Override
    public AuthResponse refresh(RefreshRequest request) {
        RefreshToken rotated = refreshTokenService.rotate(request.refreshToken());
        return buildAuthResponse(rotated.getUser().getEmail(), rotated);
    }

    @Override
    public void logout(RefreshRequest request) {
        refreshTokenService.revoke(request.refreshToken());
    }

    private AuthResponse buildAuthResponse(String email, RefreshToken refreshToken) {
        String accessToken = jwtService.generateToken(email);
        return new AuthResponse(accessToken, refreshToken.getRawToken(), jwtService.getExpiration() / 1000);
    }
}
