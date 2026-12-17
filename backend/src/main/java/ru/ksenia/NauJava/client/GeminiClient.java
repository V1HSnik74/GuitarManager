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

/**
 * Клиент для взаимодействия с Gemini API и получения структурированных JSON-ответов
 */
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

    /**
     * Отправляет системную инструкцию и пользовательский промпт в Gemini и возвращает JSON-ответ
     * @param systemPrompt системная инструкция с описанием формата ответа и доступного оборудования
     * @param userPrompt запрос пользователя с описанием желаемого звучания пресета
     * @return непустая JSON-строка, сгенерированная моделью
     */
    public String generateJson(String systemPrompt, String userPrompt) {
        GenerateContentConfig config = GenerateContentConfig.builder()
                .systemInstruction(Content.fromParts(Part.fromText(systemPrompt)))
                .responseMimeType("application/json")
                .thinkingConfig(ThinkingConfig.builder()
                        .thinkingLevel(ThinkingLevel.Known.LOW).build())
                .build();
        try {
            GenerateContentResponse response = client.models.generateContent(model, userPrompt, config);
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
