package ru.ksenia.NauJava.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AmpConfig(
        @DecimalMin("0.0")
        @DecimalMax("12.0")
        Double gain,
        @DecimalMin("0.0")
        @DecimalMax("12.0")
        Double bass,
        @DecimalMin("0.0")
        @DecimalMax("12.0")
        Double mid,
        @DecimalMin("0.0")
        @DecimalMax("12.0")
        Double high,

        @DecimalMin("0.0")
        @DecimalMax("12.0")
        Double volume,

        @Size(max = 1000, message = "Дополнительная информация не должна превышать 1000 символов")
        String description
) {
}
