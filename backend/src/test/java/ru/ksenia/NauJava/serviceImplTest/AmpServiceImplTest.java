package ru.ksenia.NauJava.serviceImplTest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.ksenia.NauJava.dto.AmpRequest;
import ru.ksenia.NauJava.dto.AmpResponse;
import ru.ksenia.NauJava.entity.Amp;
import ru.ksenia.NauJava.entity.User;
import ru.ksenia.NauJava.enums.AmpTypes;
import ru.ksenia.NauJava.enums.Role;
import ru.ksenia.NauJava.event.ImageCleanupPublisher;
import ru.ksenia.NauJava.exception.ConflictException;
import ru.ksenia.NauJava.exception.ResourceNotFoundException;
import ru.ksenia.NauJava.repository.AmpRepository;
import ru.ksenia.NauJava.repository.SetupRepository;
import ru.ksenia.NauJava.repository.UserRepository;
import ru.ksenia.NauJava.service.impl.AmpServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AmpServiceImplTest {
    @Mock
    private AmpRepository ampRepository;
    @Mock
    private SetupRepository setupRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ImageCleanupPublisher imageCleanupPublisher;
    @InjectMocks
    private AmpServiceImpl ampService;
    private User user;
    private Amp amp;
    private AmpResponse response;
    private final String oldImage = "https://res.cloudinary.com/demo/image/upload/old.png";

    @BeforeEach
    void setUp() {
        user = new User("test@test.com", "hashed_password", "guitarist228", Role.USER);
        user.setId(1L);
        amp = new Amp("Peavey", "Vypyr 30", AmpTypes.COMBO, null, user);
        amp.setId(10L);
        amp.setImageUrl(oldImage);
        response = AmpResponse.fromEntity(amp);
    }

    private AmpRequest request(String imageUrl) {
        return new AmpRequest("Peavey", "Vypyr 30", AmpTypes.COMBO, null, imageUrl);
    }

    @Test
    void testAddAmpForExistingUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(ampRepository.save(any(Amp.class))).thenAnswer(inv -> {
            Amp saved = inv.getArgument(0);
            saved.setId(10L);
            return saved;
        });
        assertEquals(response, ampService.addAmp(request(oldImage), 1L));
    }

    @Test
    void testAddAmpForNonExistingUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> ampService.addAmp(request(null), 1L));
        verify(ampRepository, never()).save(any());
    }

    @Test
    void testUpdateExistingAmp() {
        String newImage = "https://res.cloudinary.com/demo/image/upload/new.png";
        AmpRequest newData = new AmpRequest("Peavey", "Vypyr 15", AmpTypes.COMBO, "desc", newImage);
        AmpResponse expected = new AmpResponse(10L, "Peavey", "Vypyr 15", AmpTypes.COMBO, "desc", newImage);
        when(ampRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(amp));
        when(ampRepository.save(any(Amp.class))).thenAnswer(inv -> inv.getArgument(0));
        assertEquals(expected, ampService.updateAmp(newData, 10L, 1L));
        verify(imageCleanupPublisher).replaceAfterCommit(oldImage, newData.imageUrl());
    }

    @Test
    void testUpdateNonExistingAmp() {
        when(ampRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> ampService.updateAmp(request(null), 10L, 1L));
        verify(ampRepository, never()).save(any());
    }

    @Test
    void testDeleteExistingAmp() {
        when(ampRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(amp));
        when(setupRepository.existsByAmpId(10L)).thenReturn(false);
        ampService.deleteAmp(10L, 1L);
        verify(ampRepository).delete(amp);
        verify(imageCleanupPublisher).deleteAfterCommit(amp.getImageUrl());
    }

    @Test
    void testDeleteAmpUsedInSetup() {
        when(ampRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(amp));
        when(setupRepository.existsByAmpId(10L)).thenReturn(true);
        assertThrows(ConflictException.class, () -> ampService.deleteAmp(10L, 1L));
        verify(ampRepository, never()).delete(any());
    }

    @Test
    void testDeleteNonExistingAmp() {
        when(ampRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> ampService.deleteAmp(10L, 1L));
        verify(ampRepository, never()).delete(any());
    }

    @Test
    void testDeleteAmpAdmin() {
        when(ampRepository.findById(10L)).thenReturn(Optional.of(amp));
        when(setupRepository.existsByAmpId(10L)).thenReturn(false);
        ampService.deleteAmpAdmin(amp.getId());
        verify(ampRepository).delete(amp);
        verify(imageCleanupPublisher).deleteAfterCommit(amp.getImageUrl());
    }

    @Test
    void testDeleteAmpAdminUsedInSetup() {
        when(ampRepository.findById(10L)).thenReturn(Optional.of(amp));
        when(setupRepository.existsByAmpId(10L)).thenReturn(true);
        assertThrows(ConflictException.class, () -> ampService.deleteAmpAdmin(10L));
        verify(ampRepository, never()).delete(any());
    }

    @Test
    void testGetExistingAmp() {
        when(ampRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(amp));
        assertEquals(response, ampService.getAmpById(10L, 1L));
    }

    @Test
    void testGetNonExistingAmp() {
        when(ampRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> ampService.getAmpById(10L, 1L));
        verify(ampRepository).findByIdAndUserId(10L, 1L);
    }

    @Test
    void testGetAmpByIdForeignUser() {
        when(ampRepository.findByIdAndUserId(10L, 2L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> ampService.getAmpById(10L, 2L));
        verify(ampRepository).findByIdAndUserId(10L, 2L);
    }

    @Test
    void testGetAmpsByUserId() {
        when(ampRepository.findAllByUserId(1L)).thenReturn(List.of(amp));
        assertEquals(List.of(response), ampService.getAmpsByUserId(1L));
        verify(ampRepository).findAllByUserId(1L);
    }

    @Test
    void testGetAmpsAdmin() {
        when(ampRepository.findAll()).thenReturn(List.of(amp));
        assertEquals(List.of(response), ampService.getAllAmpsAdmin());
        verify(ampRepository).findAll();
    }
}
