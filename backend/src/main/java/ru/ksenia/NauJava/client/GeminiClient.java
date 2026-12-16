package ru.ksenia.NauJava.client;

import com.google.genai.Client;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Part;
import com.google.genai.types.ThinkingConfig;
import com.google.genai.types.ThinkingLevel;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


import lombok.extern.slf4j.Slf4j;
import ru.ksenia.NauJava.exception.AiGenerationException;

@Slf4j
@Component
public class GeminiClient {
    private final Client client;
    private final String model;

    @Autowired
    public GeminiClient(
            Client client,
            @Value("${gemini.api.model:gemini-3.5-flash-lite}") String model) {
        this.client = client;
        this.model = model;
    }

    public String generateJson(String systemPrompt, String userPrompt) {
        GenerateContentConfig config = GenerateContentConfig.builder()
                .systemInstruction(Content.fromParts(Part.fromText(systemPrompt)))
                .responseMimeType("application/json")
                .thinkingConfig(ThinkingConfig.builder()
                        .thinkingLevel(ThinkingLevel.Known.LOW).build())
                .build();
        try {
            log.info("Отправляю запрос в Gemini, model={}", model);
            GenerateContentResponse response = client.models.generateContent(model, userPrompt, config);
            log.info("Ответ от Gemini получен");
            String text = response.text();
            if (text == null || text.isBlank()) {
                throw new AiGenerationException("AI вернул пустой ответ");
            } return text;
        } catch (AiGenerationException e) {
            throw e;
        } catch (Exception e) {
            log.error("Ошибка Gemini", e);
            throw new AiGenerationException("Не удалось получить ответ от Gemini", e);
        }
    }
}
