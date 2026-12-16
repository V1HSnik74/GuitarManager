package ru.ksenia.NauJava.serviceImplTest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.ksenia.NauJava.dto.PedalRequest;
import ru.ksenia.NauJava.dto.PedalResponse;
import ru.ksenia.NauJava.entity.Pedal;
import ru.ksenia.NauJava.entity.User;
import ru.ksenia.NauJava.enums.PedalTypes;
import ru.ksenia.NauJava.enums.Role;
import ru.ksenia.NauJava.event.ImageCleanupPublisher;
import ru.ksenia.NauJava.exception.ConflictException;
import ru.ksenia.NauJava.exception.ResourceNotFoundException;
import ru.ksenia.NauJava.repository.PedalRepository;
import ru.ksenia.NauJava.repository.PedalSlotRepository;
import ru.ksenia.NauJava.repository.UserRepository;
import ru.ksenia.NauJava.service.impl.PedalServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PedalServiceImplTest {
    @Mock
    private PedalRepository pedalRepository;
    @Mock
    private PedalSlotRepository pedalSlotRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ImageCleanupPublisher imageCleanupPublisher;
    @InjectMocks
    private PedalServiceImpl pedalService;
    private User user;
    private Pedal pedal;
    private PedalResponse response;
    private final String oldImage = "https://res.cloudinary.com/demo/image/upload/old.png";

    @BeforeEach
    void setUp() {
        user = new User("test@test.com", "hashed_password", "guitarist228", Role.USER);
        user.setId(1L);
        pedal = new Pedal("Ibanez", "Tubescreamer", PedalTypes.OVERDRIVE, null, user);
        pedal.setId(10L);
        pedal.setImageUrl(oldImage);
        response = PedalResponse.fromEntity(pedal);
    }

    private PedalRequest request(String imageUrl) {
        return new PedalRequest("Ibanez", "Tubescreamer", PedalTypes.OVERDRIVE, null, imageUrl);
    }

    @Test
    void testAddPedalForExistingUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(pedalRepository.save(any(Pedal.class))).thenAnswer(inv -> {
            Pedal saved = inv.getArgument(0);
            saved.setId(10L);
            return saved;
        });
        assertEquals(response, pedalService.addPedal(request(oldImage), 1L));
    }

    @Test
    void testAddPedalForNonExistingUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> pedalService.addPedal(request(null), 1L));
        verify(pedalRepository, never()).save(any());
    }

    @Test
    void testUpdateExistingPedal() {
        String newImage = "https://res.cloudinary.com/demo/image/upload/new.png";
        PedalRequest newData = new PedalRequest("Boss", "DS-1", PedalTypes.DISTORTION, "desc", newImage);
        PedalResponse expected = new PedalResponse(10L, "Boss", "DS-1", PedalTypes.DISTORTION, "desc", newImage);
        when(pedalRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(pedal));
        when(pedalRepository.save(any(Pedal.class))).thenAnswer(inv -> inv.getArgument(0));
        assertEquals(expected, pedalService.updatePedal(newData, 10L, 1L));
        verify(imageCleanupPublisher).replaceAfterCommit(oldImage, newData.imageUrl());
    }

    @Test
    void testUpdateNonExistingPedal() {
        when(pedalRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> pedalService.updatePedal(request(null), 10L, 1L));
        verify(pedalRepository, never()).save(any());
    }

    @Test
    void testDeleteExistingPedal() {
        when(pedalRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(pedal));
        when(pedalSlotRepository.existsByPedalId(10L)).thenReturn(false);
        pedalService.deletePedal(10L, 1L);
        verify(pedalRepository).delete(pedal);
        verify(imageCleanupPublisher).deleteAfterCommit(pedal.getImageUrl());
    }

    @Test
    void testDeletePedalUsedInSetup() {
        when(pedalRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(pedal));
        when(pedalSlotRepository.existsByPedalId(10L)).thenReturn(true);
        assertThrows(ConflictException.class, () -> pedalService.deletePedal(10L, 1L));
        verify(pedalRepository, never()).delete(any());
    }

    @Test
    void testDeleteNonExistingPedal() {
        when(pedalRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> pedalService.deletePedal(10L, 1L));
        verify(pedalRepository, never()).delete(any());
    }

    @Test
    void testDeletePedalAdmin() {
        when(pedalRepository.findById(10L)).thenReturn(Optional.of(pedal));
        when(pedalSlotRepository.existsByPedalId(10L)).thenReturn(false);
        pedalService.deletePedalAdmin(pedal.getId());
        verify(pedalRepository).delete(pedal);
        verify(imageCleanupPublisher).deleteAfterCommit(pedal.getImageUrl());
    }

    @Test
    void testDeletePedalAdminUsedInSetup() {
        when(pedalRepository.findById(10L)).thenReturn(Optional.of(pedal));
        when(pedalSlotRepository.existsByPedalId(10L)).thenReturn(true);
        assertThrows(ConflictException.class, () -> pedalService.deletePedalAdmin(10L));
        verify(pedalRepository, never()).delete(any());
    }

    @Test
    void testGetExistingPedal() {
        when(pedalRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(pedal));
        assertEquals(response, pedalService.getPedalById(10L, 1L));
    }

    @Test
    void testGetNonExistingPedal() {
        when(pedalRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> pedalService.getPedalById(10L, 1L));
        verify(pedalRepository).findByIdAndUserId(10L, 1L);
    }

    @Test
    void testGetPedalByIdForeignUser() {
        when(pedalRepository.findByIdAndUserId(10L, 2L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> pedalService.getPedalById(10L, 2L));
        verify(pedalRepository).findByIdAndUserId(10L, 2L);
    }

    @Test
    void testGetPedalsByUserId() {
        when(pedalRepository.findAllByUserId(1L)).thenReturn(List.of(pedal));
        assertEquals(List.of(response), pedalService.getPedalsByUserId(1L));
        verify(pedalRepository).findAllByUserId(1L);
    }

    @Test
    void testGetPedalsAdmin() {
        when(pedalRepository.findAll()).thenReturn(List.of(pedal));
        assertEquals(List.of(response), pedalService.getAllPedalsAdmin());
        verify(pedalRepository).findAll();
    }
}
