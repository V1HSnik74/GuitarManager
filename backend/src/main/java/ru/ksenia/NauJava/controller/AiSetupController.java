package ru.ksenia.NauJava.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import ru.ksenia.NauJava.dto.GenerateSetupRequest;
import ru.ksenia.NauJava.dto.SetupRequest;
import ru.ksenia.NauJava.security.CustomUserDetails;
import ru.ksenia.NauJava.service.interfaces.AiSetupService;

@RestController
@RequestMapping("/api/setups")
public class AiSetupController {
    private final AiSetupService aiSetupService;

    public AiSetupController(AiSetupService aiSetupService) {
        this.aiSetupService = aiSetupService;
    }

    @PostMapping("/generate")
    public SetupRequest generateSetup(
            @Valid @RequestBody GenerateSetupRequest request,
            @AuthenticationPrincipal CustomUserDetails currUser
    ) {
        return aiSetupService.generateSetup(request.prompt(), currUser.getId());
    }
}
