package ru.ksenia.NauJava.serviceImplTest;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.ksenia.NauJava.client.GeminiClient;
import ru.ksenia.NauJava.dto.SetupRequest;
import ru.ksenia.NauJava.entity.Amp;
import ru.ksenia.NauJava.entity.Guitar;
import ru.ksenia.NauJava.entity.Pedal;
import ru.ksenia.NauJava.entity.User;
import ru.ksenia.NauJava.enums.AmpTypes;
import ru.ksenia.NauJava.enums.PedalTypes;
import ru.ksenia.NauJava.enums.Role;
import ru.ksenia.NauJava.exception.AiGenerationException;
import ru.ksenia.NauJava.repository.AmpRepository;
import ru.ksenia.NauJava.repository.CabRepository;
import ru.ksenia.NauJava.repository.GuitarRepository;
import ru.ksenia.NauJava.repository.PedalRepository;
import ru.ksenia.NauJava.service.impl.AiSetupServiceImpl;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AiSetupServiceImplTest {
    @Mock private GuitarRepository guitarRepository;
    @Mock private AmpRepository ampRepository;
    @Mock private CabRepository cabRepository;
    @Mock private PedalRepository pedalRepository;
    @Mock private GeminiClient geminiClient;
    @Spy private ObjectMapper objectMapper = new ObjectMapper();
    @InjectMocks private AiSetupServiceImpl aiSetupService;

    private Guitar guitar;
    private Amp amp;
    private Pedal pedal;

    @BeforeEach
    void setUp() {
        User user = new User("test@test.com", "pwd", "guitarist", Role.USER);
        user.setId(1L);
        guitar = new Guitar("Ibanez", "Roadstar II", 6, "HSS", "Суперстрат", null, user);
        guitar.setId(14L);
        amp = new Amp("Peavey", "Vypyr 30", AmpTypes.COMBO, null, user);
        amp.setId(5L);
        pedal = new Pedal("Boss", "DS-1", PedalTypes.DISTORTION, null, user);
        pedal.setId(9L);
    }

    @Test
    void testGenerateSetupThrowsWhenCatalogIsEmpty() {
        when(guitarRepository.findAllByUserId(1L)).thenReturn(List.of());
        when(ampRepository.findAllByUserId(1L)).thenReturn(List.of());
        when(cabRepository.findAllByUserId(1L)).thenReturn(List.of());
        when(pedalRepository.findAllByUserId(1L)).thenReturn(List.of());
        assertThrows(IllegalArgumentException.class, () -> aiSetupService.generateSetup("метал", 1L));
        verifyNoInteractions(geminiClient);
    }

    @Test
    void testGenerateSetupSanitizesForeignIdsAndClampsKnobs() {
        when(guitarRepository.findAllByUserId(1L)).thenReturn(List.of(guitar));
        when(ampRepository.findAllByUserId(1L)).thenReturn(List.of(amp));
        when(cabRepository.findAllByUserId(1L)).thenReturn(List.of());
        when(pedalRepository.findAllByUserId(1L)).thenReturn(List.of(pedal));
        String aiJson = """
                {
                  "name": "  Metallica Thrash  ",
                  "description": "Бридж, строй E Standard",
                  "guitarId": 14,
                  "ampId": 5,
                  "cabId": 999,
                  "ampConfig": {
                    "gain": 15.0,
                    "bass": -2.0,
                    "mid": 3.7,
                    "high": 7.2,
                    "volume": 6.0,
                    "description": "6505 Red"
                  },
                  "pedalboard": [
                    {"pedalId": 9, "config": "Tone 12ч"},
                    {"pedalId": 777, "config": "выдуманная педаль"}
                  ]
                }
                """;
        when(geminiClient.generateJson(anyString(), eq("хочу звук металлики"))).thenReturn(aiJson);
        SetupRequest result = aiSetupService.generateSetup("хочу звук металлики", 1L);
        assertEquals("Metallica Thrash", result.name());
        assertEquals(14L, result.guitarId());
        assertEquals(5L, result.ampId());
        assertNull(result.cabId());
        assertEquals(12.0, result.ampConfig().gain());
        assertEquals(0.0, result.ampConfig().bass());
        assertEquals(3.5, result.ampConfig().mid());
        assertEquals(7.0, result.ampConfig().high());
        assertEquals(6.0, result.ampConfig().volume());
        assertEquals(1, result.pedalboard().size());
        assertEquals(9L, result.pedalboard().get(0).pedalId());
    }

    @Test
    void testGenerateSetupThrowsAiGenerationExceptionOnInvalidJson() {
        when(guitarRepository.findAllByUserId(1L)).thenReturn(List.of(guitar));
        when(ampRepository.findAllByUserId(1L)).thenReturn(List.of());
        when(cabRepository.findAllByUserId(1L)).thenReturn(List.of());
        when(pedalRepository.findAllByUserId(1L)).thenReturn(List.of());
        when(geminiClient.generateJson(anyString(), anyString())).thenReturn("не json вообще");
        assertThrows(AiGenerationException.class, () -> aiSetupService.generateSetup("блюз", 1L));
    }
}