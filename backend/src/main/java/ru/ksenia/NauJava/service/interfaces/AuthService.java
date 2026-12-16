package ru.ksenia.NauJava.service.interfaces;

import ru.ksenia.NauJava.dto.AuthResponse;
import ru.ksenia.NauJava.dto.LoginRequest;
import ru.ksenia.NauJava.dto.RefreshRequest;
import ru.ksenia.NauJava.dto.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request);
    AuthResponse refresh(RefreshRequest request);
    void logout(RefreshRequest request);
}
