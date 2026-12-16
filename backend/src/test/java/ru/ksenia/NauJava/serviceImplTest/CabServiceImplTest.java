package ru.ksenia.NauJava.serviceImplTest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.ksenia.NauJava.dto.CabRequest;
import ru.ksenia.NauJava.dto.CabResponse;
import ru.ksenia.NauJava.entity.Cab;
import ru.ksenia.NauJava.entity.User;
import ru.ksenia.NauJava.enums.Role;
import ru.ksenia.NauJava.event.ImageCleanupPublisher;
import ru.ksenia.NauJava.exception.ConflictException;
import ru.ksenia.NauJava.exception.ResourceNotFoundException;
import ru.ksenia.NauJava.repository.CabRepository;
import ru.ksenia.NauJava.repository.SetupRepository;
import ru.ksenia.NauJava.repository.UserRepository;
import ru.ksenia.NauJava.service.impl.CabServiceImpl;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CabServiceImplTest {
    @Mock
    private CabRepository cabRepository;
    @Mock
    private SetupRepository setupRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ImageCleanupPublisher imageCleanupPublisher;
    @InjectMocks
    private CabServiceImpl cabService;
    private User user;
    private Cab cab;
    private CabResponse response;
    private final String oldImage = "https://res.cloudinary.com/demo/image/upload/old.png";

    @BeforeEach
    void setUp() {
        user = new User("test@test.com", "hashed_password", "guitarist228", Role.USER);
        user.setId(1L);
        cab = new Cab("Marshall", "1960A", "Celestion 4*12", null, user);
        cab.setId(10L);
        cab.setImageUrl(oldImage);
        response = CabResponse.fromEntity(cab);
    }

    private CabRequest request(String imageUrl) {
        return new CabRequest("Marshall", "1960A", "Celestion 4*12", null, imageUrl);
    }

    @Test
    void testAddCabForExistingUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(cabRepository.save(any(Cab.class))).thenAnswer(inv -> {
            Cab saved = inv.getArgument(0);
            saved.setId(10L);
            return saved;
        });
        assertEquals(response, cabService.addCab(request(oldImage), 1L));
    }

    @Test
    void testAddCabForNonExistingUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> cabService.addCab(request(null), 1L));
        verify(cabRepository, never()).save(any());
    }

    @Test
    void testUpdateExistingCab() {
        String newImage = "https://res.cloudinary.com/demo/image/upload/new.png";
        CabRequest newData = new CabRequest("Marshall", "1960B", "Celestion 4*12", "desc", newImage);
        CabResponse expected = new CabResponse(10L, "Marshall", "1960B", "Celestion 4*12", "desc", newImage);
        when(cabRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(cab));
        when(cabRepository.save(any(Cab.class))).thenAnswer(inv -> inv.getArgument(0));
        assertEquals(expected, cabService.updateCab(newData, 10L, 1L));
        verify(imageCleanupPublisher).replaceAfterCommit(oldImage, newImage);
    }

    @Test
    void testUpdateNonExistingCab() {
        when(cabRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> cabService.updateCab(request(null), 10L, 1L));
        verify(cabRepository, never()).save(any());
    }

    @Test
    void testDeleteExistingCab() {
        when(cabRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(cab));
        when(setupRepository.existsByCabId(10L)).thenReturn(false);
        cabService.deleteCab(10L, 1L);
        verify(cabRepository).delete(cab);
        verify(imageCleanupPublisher).deleteAfterCommit(cab.getImageUrl());
    }

    @Test
    void testDeleteCabUsedInSetup() {
        when(cabRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(cab));
        when(setupRepository.existsByCabId(10L)).thenReturn(true);
        assertThrows(ConflictException.class, () -> cabService.deleteCab(10L, 1L));
        verify(cabRepository, never()).delete(any());
    }

    @Test
    void testDeleteNonExistingCab() {
        when(cabRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> cabService.deleteCab(10L, 1L));
        verify(cabRepository, never()).delete(any());
    }

    @Test
    void testDeleteCabAdmin() {
        when(cabRepository.findById(10L)).thenReturn(Optional.of(cab));
        when(setupRepository.existsByCabId(10L)).thenReturn(false);
        cabService.deleteCabAdmin(cab.getId());
        verify(cabRepository).delete(cab);
        verify(imageCleanupPublisher).deleteAfterCommit(cab.getImageUrl());
    }

    @Test
    void testDeleteCabAdminUsedInSetup() {
        when(cabRepository.findById(10L)).thenReturn(Optional.of(cab));
        when(setupRepository.existsByCabId(10L)).thenReturn(true);
        assertThrows(ConflictException.class, () -> cabService.deleteCabAdmin(10L));
        verify(cabRepository, never()).delete(any());
    }

    @Test
    void testGetExistingCab() {
        when(cabRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(cab));
        assertEquals(response, cabService.getCabById(10L, 1L));
    }

    @Test
    void testGetNonExistingCab() {
        when(cabRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> cabService.getCabById(10L, 1L));
        verify(cabRepository).findByIdAndUserId(10L, 1L);
    }

    @Test
    void testGetCabByIdForeignUser() {
        when(cabRepository.findByIdAndUserId(10L, 2L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> cabService.getCabById(10L, 2L));
        verify(cabRepository).findByIdAndUserId(10L, 2L);
    }

    @Test
    void testGetCabsByUserId() {
        when(cabRepository.findAllByUserId(1L)).thenReturn(List.of(cab));
        assertEquals(List.of(response), cabService.getAllCabsByUser(1L));
        verify(cabRepository).findAllByUserId(1L);
    }

    @Test
    void testGetCabsAdmin() {
        when(cabRepository.findAll()).thenReturn(List.of(cab));
        assertEquals(List.of(response), cabService.getAllCabsAdmin());
        verify(cabRepository).findAll();
    }
}
