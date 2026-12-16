package ru.ksenia.NauJava.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GenerateSetupRequest(
        @NotBlank(message = "Опишите желаемое звучание")
        @Size(max = 500, message = "Описание не должно превышать 500 символов")
        String prompt
) {
}
