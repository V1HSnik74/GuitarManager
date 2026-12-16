package ru.ksenia.NauJava.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.function.Function;

import lombok.extern.slf4j.Slf4j;
import ru.ksenia.NauJava.client.GeminiClient;
import ru.ksenia.NauJava.dto.AmpConfig;
import ru.ksenia.NauJava.dto.PedalSlotRequest;
import ru.ksenia.NauJava.dto.SetupRequest;
import ru.ksenia.NauJava.entity.Amp;
import ru.ksenia.NauJava.entity.Cab;
import ru.ksenia.NauJava.entity.Guitar;
import ru.ksenia.NauJava.entity.Pedal;
import ru.ksenia.NauJava.exception.AiGenerationException;
import ru.ksenia.NauJava.repository.AmpRepository;
import ru.ksenia.NauJava.repository.CabRepository;
import ru.ksenia.NauJava.repository.GuitarRepository;
import ru.ksenia.NauJava.repository.PedalRepository;
import ru.ksenia.NauJava.service.interfaces.AiSetupService;

@Service
@Slf4j
public class AiSetupServiceImpl implements AiSetupService {
    private final GuitarRepository guitarRepository;
    private final AmpRepository ampRepository;
    private final CabRepository cabRepository;
    private final PedalRepository pedalRepository;
    private final GeminiClient geminiClient;
    private final ObjectMapper objectMapper;

    public AiSetupServiceImpl(
            GuitarRepository guitarRepository,
            AmpRepository ampRepository,
            CabRepository cabRepository,
            PedalRepository pedalRepository,
            GeminiClient geminiClient,
            ObjectMapper objectMapper) {
        this.guitarRepository = guitarRepository;
        this.ampRepository = ampRepository;
        this.cabRepository = cabRepository;
        this.pedalRepository = pedalRepository;
        this.geminiClient = geminiClient;
        this.objectMapper = objectMapper;
    }

    @Override
    public SetupRequest generateSetup(String prompt, Long userId) {
        List<Guitar> guitars = guitarRepository.findAllByUserId(userId);
        List<Amp> amps = ampRepository.findAllByUserId(userId);
        List<Cab> cabs = cabRepository.findAllByUserId(userId);
        List<Pedal> pedals = pedalRepository.findAllByUserId(userId);
        if (guitars.isEmpty() && amps.isEmpty() && cabs.isEmpty() && pedals.isEmpty()) {
            throw new IllegalArgumentException("Добавьте хотя бы одно устройство в каталог");
        }
        String systemPrompt = buildSystemPrompt(guitars, amps, cabs, pedals);
        String jsonText  = geminiClient.generateJson(systemPrompt, prompt);
        return parseAndValidate(jsonText, guitars, amps, cabs, pedals);
    }

    @SuppressWarnings("DefaultLocale")
    private String buildSystemPrompt(
            List<Guitar> guitars, List<Amp> amps,
            List<Cab> cabs, List<Pedal> pedals) {
        StringBuilder sb = new StringBuilder();
        sb.append("""
                Ты опытный гитарный техник, отлично знающий реальные модели гитар, усилителей (включая моделирующие комбо вроде Peavey Vypyr, Boss Katana, Fender Mustang, Line 6 и др.) и педалей.
                Подбери подробный гитарный пресет под запрос пользователя, используя ТОЛЬКО оборудование из списка ниже. Отвечай на русском языке.
                Верни ТОЛЬКО валидный JSON строго следующей структуры:
                {
                  "name": "короткое название до 45 символов",
                  "description": "подробные заметки по звучанию и гитаре (до 850 символов): характер звука, рекомендуемый строй, положение переключателя звукоснимателей (бридж/нек/отсечка), положение ручек Volume/Tone на гитаре, советы по звукоизвлечению",
                  "guitarId": number или null,
                  "ampId": number или null,
                  "cabId": number или null,
                  "ampConfig": {
                    "gain": число 0.0..12.0,
                    "bass": число 0.0..12.0,
                    "mid": число 0.0..12.0,
                    "high": число 0.0..12.0,
                    "volume": число 0.0..12.0,
                    "description": "подробная пошаговая настройка КОНКРЕТНОЙ выбранной модели усилителя (до 900 символов, пунктами через \\n)"
                  },
                  "pedalboard": [
                    { "pedalId": number, "config": "конкретные настройки каждой ручки и переключателя педали" }
                  ]
                }
                Правила:
                - Используй ТОЛЬКО id из списка ниже. Если подходящего устройства нет или категория пустая — ставь null (для pedalboard — []).
                - Если усилитель не выбран (ampId = null), ampConfig тоже null.
                - Шкала ручек gain/bass/mid/high/volume — от 0.0 до 12.0 с шагом 0.5 (например, для Peavey Vypyr это шкала светодиодов 0..12).
                - В ampConfig.description ОБЯЗАТЕЛЬНО учитывай реальные функции выбранного усилителя:
                  * Если это моделирующий/цифровой усилитель (например, Peavey Vypyr 30): укажи пунктами через \\n конкретную встроенную модель усилителя и канал (Green/Clean или Red/Lead), Pre-Gain и Post-Gain, какой встроенный Stompbox выбрать (или Bypass) с точными значениями его параметров P1 и P2, какой встроенный эффект / Rack Effect выбрать (или Bypass) и его параметры, а также настройки Delay (Feedback/Level/Time) и Reverb.
                  * Если это обычный усилитель: укажи канал, встроенные переключатели (Bright/Boost/Contour/Presence/Resonance) и встроенный реверб.
                - Расставляй внешние педали в pedalboard в правильном порядке сигнальной цепи (тюнер/компрессор -> перегруз -> модуляция -> дилей/ревер). Если внешних педалей у пользователя нет, но у усилителя есть встроенные эффекты/стомпбоксы — подробно распиши их в ampConfig.description.
                
                Оборудование пользователя:
                """);
        sb.append("\nГитары:\n");
        guitars.forEach(g -> sb.append(String.format("- id=%d: %s %s (%d струн, звукосниматели: %s, тип: %s)%n",
                g.getId(), g.getBrand(), g.getModel(), g.getStringsCount(), g.getPickupType(), g.getGuitarType())));
        sb.append("\nУсилители:\n");
        amps.forEach(a -> sb.append(String.format("- id=%d: %s %s (тип: %s)%n",
                a.getId(), a.getBrand(), a.getModel(), a.getAmpType())));
        sb.append("\nКабинеты:\n");
        cabs.forEach(c -> sb.append(String.format("- id=%d: %s %s (динамики: %s)%n",
                c.getId(), c.getBrand(), c.getModel(), c.getSpeakers())));
        sb.append("\nПедали:\n");
        pedals.forEach(p -> sb.append(String.format("- id=%d: %s %s (тип: %s)%n",
                p.getId(), p.getBrand(), p.getModel(), p.getPedalType())));
        return sb.toString();
    }

    private SetupRequest parseAndValidate(
            String jsonText,
            List<Guitar> guitars, List<Amp> amps,
            List<Cab> cabs, List<Pedal> pedals
    ) {
        try {
            SetupRequest draft = objectMapper.readValue(jsonText, SetupRequest.class);
            Long guitarId = validIdOrNull(draft.guitarId(), guitars, Guitar::getId);
            Long ampId = validIdOrNull(draft.ampId(), amps, Amp::getId);
            Long cabId = validIdOrNull(draft.cabId(), cabs, Cab::getId);
            AmpConfig ampConfig = (ampId != null && draft.ampConfig() != null) ?
                    new AmpConfig(
                            clampKnob(draft.ampConfig().gain()),
                            clampKnob(draft.ampConfig().bass()),
                            clampKnob(draft.ampConfig().mid()),
                            clampKnob(draft.ampConfig().high()),
                            clampKnob(draft.ampConfig().volume()),
                            trimTo(draft.ampConfig().description(), 1000)
                    ) : null;
            List<PedalSlotRequest> pedalboard = draft.pedalboard() == null ?
                    List.of() : draft.pedalboard().stream()
                    .filter(s -> validIdOrNull(s.pedalId(), pedals, Pedal::getId) != null)
                    .map(s -> new PedalSlotRequest(s.pedalId(), trimTo(s.config(), 1000)))
                    .toList();
            String name = trimTo(draft.name(), 50);
            if (name == null || name.isBlank()) name = "Сгенерированный пресет";
            return new SetupRequest(
                    name, trimTo(draft.description(), 1000),
                    guitarId, ampId, cabId, ampConfig, pedalboard, null
            );
        } catch (Exception e) {
            log.error("Не удалось разобрать ответ Gemini: {}", jsonText, e);
            throw new AiGenerationException("Не удалось разобрать сгенерированный пресет", e);
        }
    }

    private <T> Long validIdOrNull(Long id, List<T> items, Function<T, Long> getId) {
        if (id == null) return null;
        return items.stream().anyMatch(item -> id.equals(getId.apply(item))) ? id : null;
    }

    private Double clampKnob(Double value) {
        if (value == null) return null;
        double clamped = Math.clamp(value, 0.0, 12.0);
        return Math.round(clamped * 2.0) / 2.0;
    }

    private String trimTo(String value, int maxLength) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.length() > maxLength ? trimmed.substring(0, maxLength) : trimmed;
    }
}
