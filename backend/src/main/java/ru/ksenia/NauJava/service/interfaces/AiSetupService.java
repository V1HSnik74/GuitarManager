package ru.ksenia.NauJava.service.interfaces;

import ru.ksenia.NauJava.dto.SetupRequest;

public interface AiSetupService {
    SetupRequest generateSetup(String prompt, Long userId);
}
