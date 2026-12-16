package ru.ksenia.NauJava.serviceImplTest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.ksenia.NauJava.dto.GuitarRequest;
import ru.ksenia.NauJava.dto.GuitarResponse;
import ru.ksenia.NauJava.entity.Guitar;
import ru.ksenia.NauJava.entity.User;
import ru.ksenia.NauJava.enums.Role;
import ru.ksenia.NauJava.event.ImageCleanupPublisher;
import ru.ksenia.NauJava.exception.ConflictException;
import ru.ksenia.NauJava.exception.ResourceNotFoundException;
import ru.ksenia.NauJava.repository.GuitarRepository;
import ru.ksenia.NauJava.repository.SetupRepository;
import ru.ksenia.NauJava.repository.UserRepository;
import ru.ksenia.NauJava.service.impl.GuitarServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class GuitarServiceImplTest {
    @Mock
    private GuitarRepository guitarRepository;
    @Mock
    private SetupRepository setupRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ImageCleanupPublisher imageCleanupPublisher;
    @InjectMocks
    private GuitarServiceImpl guitarService;
    private User user;
    private Guitar guitar;
    private GuitarResponse response;
    private final String oldImage = "https://res.cloudinary.com/demo/image/upload/old.png";

    @BeforeEach
    void setUp() {
        user = new User("test@test.com", "hashed_password", "guitarist228", Role.USER);
        user.setId(1L);
        guitar = new Guitar("Ibanez", "Roadstar II", 6, "HSS", "superstrat", null, user);
        guitar.setId(10L);
        guitar.setImageUrl(oldImage);
        response = GuitarResponse.fromEntity(guitar);
    }

    private GuitarRequest request(String imageUrl) {
        return new GuitarRequest("Ibanez", "Roadstar II", 6, "HSS", "superstrat", null ,imageUrl);
    }

    @Test
    void testAddGuitarForExistingUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(guitarRepository.save(any(Guitar.class))).thenAnswer(inv -> {
            Guitar saved = inv.getArgument(0);
            saved.setId(10L);
            return saved;
        });
        assertEquals(response, guitarService.addGuitar(request(oldImage), 1L));
    }

    @Test
    void testAddGuitarForNonExistingUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> guitarService.addGuitar(request(null), 1L));
        verify(guitarRepository, never()).save(any());
    }

    @Test
    void testUpdateExistingGuitar() {
        String newImage = "https://res.cloudinary.com/demo/image/upload/new.png";
        GuitarRequest newData = new GuitarRequest("Ibanez", "RG-400", 6,  "HH", "superstrat","desc", newImage);
        GuitarResponse expected = new GuitarResponse(10L, "Ibanez", "RG-400", 6,  "HH", "superstrat","desc", newImage);
        when(guitarRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(guitar));
        when(guitarRepository.save(any(Guitar.class))).thenAnswer(inv -> inv.getArgument(0));
        assertEquals(expected, guitarService.updateGuitar(newData, 10L, 1L));
        verify(imageCleanupPublisher).replaceAfterCommit(oldImage, newData.imageUrl());
    }

    @Test
    void testUpdateNonExistingGuitar() {
        when(guitarRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> guitarService.updateGuitar(request(null), 10L, 1L));
        verify(guitarRepository, never()).save(any());
    }

    @Test
    void testDeleteExistingGuitar() {
        when(guitarRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(guitar));
        when(setupRepository.existsByGuitarId(10L)).thenReturn(false);
        guitarService.deleteGuitar(10L, 1L);
        verify(guitarRepository).delete(guitar);
        verify(imageCleanupPublisher).deleteAfterCommit(guitar.getImageUrl());
    }

    @Test
    void testDeleteGuitarUsedInSetup() {
        when(guitarRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(guitar));
        when(setupRepository.existsByGuitarId(10L)).thenReturn(true);
        assertThrows(ConflictException.class, () -> guitarService.deleteGuitar(10L, 1L));
        verify(guitarRepository, never()).delete(any());
    }

    @Test
    void testDeleteNonExistingGuitar() {
        when(guitarRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> guitarService.deleteGuitar(10L, 1L));
        verify(guitarRepository, never()).delete(any());
    }

    @Test
    void testDeleteGuitarAdmin() {
        when(guitarRepository.findById(10L)).thenReturn(Optional.of(guitar));
        when(setupRepository.existsByGuitarId(10L)).thenReturn(false);
        guitarService.deleteGuitarAdmin(guitar.getId());
        verify(guitarRepository).delete(guitar);
        verify(imageCleanupPublisher).deleteAfterCommit(guitar.getImageUrl());
    }

    @Test
    void testDeleteGuitarAdminUsedInSetup() {
        when(guitarRepository.findById(10L)).thenReturn(Optional.of(guitar));
        when(setupRepository.existsByGuitarId(10L)).thenReturn(true);
        assertThrows(ConflictException.class, () -> guitarService.deleteGuitarAdmin(10L));
        verify(guitarRepository, never()).delete(any());
    }

    @Test
    void testGetExistingGuitar() {
        when(guitarRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(guitar));
        assertEquals(response, guitarService.getGuitarById(10L, 1L));
    }

    @Test
    void testGetNonExistingGuitar() {
        when(guitarRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> guitarService.getGuitarById(10L, 1L));
        verify(guitarRepository).findByIdAndUserId(10L, 1L);
    }

    @Test
    void testGetGuitarByIdForeignUser() {
        when(guitarRepository.findByIdAndUserId(10L, 2L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> guitarService.getGuitarById(10L, 2L));
        verify(guitarRepository).findByIdAndUserId(10L, 2L);
    }

    @Test
    void testGetGuitarsByUserId() {
        when(guitarRepository.findAllByUserId(1L)).thenReturn(List.of(guitar));
        assertEquals(List.of(response), guitarService.getAllGuitarsByUserId(1L));
        verify(guitarRepository).findAllByUserId(1L);
    }

    @Test
    void testGetGuitarsAdmin() {
        when(guitarRepository.findAll()).thenReturn(List.of(guitar));
        assertEquals(List.of(response), guitarService.getAllGuitarsAdmin());
        verify(guitarRepository).findAll();
    }
}
