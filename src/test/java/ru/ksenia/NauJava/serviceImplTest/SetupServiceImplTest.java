package ru.ksenia.NauJava.serviceImplTest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import ru.ksenia.NauJava.dto.*;
import ru.ksenia.NauJava.entity.*;
import ru.ksenia.NauJava.enums.AmpTypes;
import ru.ksenia.NauJava.enums.ChainZone;
import ru.ksenia.NauJava.enums.PedalTypes;
import ru.ksenia.NauJava.enums.Role;
import ru.ksenia.NauJava.repository.*;
import ru.ksenia.NauJava.service.impl.SetupServiceImpl;
import ru.ksenia.NauJava.service.interfaces.CloudinaryService;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SetupServiceImplTest {
    @Mock private AmpRepository ampRepository;
    @Mock private SetupRepository setupRepository;
    @Mock private UserRepository userRepository;
    @Mock private CloudinaryService cloudinaryService;
    @Mock private PedalRepository pedalRepository;
    @Mock private GuitarRepository guitarRepository;
    @Mock private CabRepository cabRepository;
    @InjectMocks private SetupServiceImpl setupService;
    private User user;
    private Setup setup;
    private SetupResponse response;
    private final String oldImage = "https://res.cloudinary.com/demo/image/upload/old.png";

    @BeforeEach
    void setUp() {
        user = new User("test@test.com", "hashed_password", "guitarist228", Role.USER);
        user.setId(1L);
        setup = new Setup();
        setup.setId(10L);
        setup.setImageUrl(oldImage);
        setup.setName("Setup1");
        setup.setUser(user);
        response = SetupResponse.fromEntity(setup);
    }

    private SetupRequest request(String imageUrl) {
        return new SetupRequest("Setup1", null, null,
                null, null, null, null, imageUrl);
    }

    @Test
    void testAddSetupForExistingUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(setupRepository.save(any(Setup.class))).thenAnswer(inv -> {
            Setup saved = inv.getArgument(0);
            saved.setId(10L);
            return saved;
        });
        assertEquals(response, setupService.addSetup(request(oldImage), 1L));
    }

    @Test
    void testAddSetupForNonExistingUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> setupService.addSetup(request(null), 1L));
        verify(setupRepository, never()).save(any());
    }

    @Test
    void testAddSetupEquipment() {
        Guitar guitar = new Guitar("Ibanez", "Roadstar II", 6, "HSS", "Stratocaster", null, user);
        guitar.setId(2L);
        Amp amp = new Amp("Marshall", "JCM800", AmpTypes.HEAD, null, user);
        amp.setId(3L);
        Cab cab = new Cab("Marshall", "1960A", "Celestion 4*12", null, user);
        cab.setId(15L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(guitarRepository.findByIdAndUserId(2L, 1L)).thenReturn(Optional.of(guitar));
        when(ampRepository.findByIdAndUserId(3L, 1L)).thenReturn(Optional.of(amp));
        when(cabRepository.findByIdAndUserId(15L, 1L)).thenReturn(Optional.of(cab));
        when(setupRepository.save(any(Setup.class))).thenAnswer(inv ->
                inv.getArgument(0));
        SetupRequest request = new SetupRequest("Setup1", null, 2L, 3L, 15L, null, null, oldImage);
        SetupResponse response = setupService.addSetup(request, 1L);
        assertEquals(2L, response.guitar().id());
        assertEquals(3L, response.amp().id());
        assertEquals(15L, response.cab().id());
    }

    @Test
    void testAddSetupForeignGuitar() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(guitarRepository.findByIdAndUserId(2L, 1L)).thenReturn(Optional.empty());
        SetupRequest request = new SetupRequest("Setup1", null, 2L, null, null, null, null, oldImage);
        assertThrows(ResourceNotFoundException.class, () -> setupService.addSetup(request, 1L));
        verify(setupRepository, never()).save(any());
    }

    @Test
    void testAddSetupBuildsPedalboardInOrder() {
        Pedal tubescreamer = new Pedal("Ibanez", "Tubescreamer", PedalTypes.OVERDRIVE, null, user);
        tubescreamer.setId(5L);
        Pedal delay = new Pedal("Delay", "DM-2w", PedalTypes.DELAY, null, user);
        delay.setId(6L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(pedalRepository.findByIdAndUserId(5L, 1L)).thenReturn(Optional.of(tubescreamer));
        when(pedalRepository.findByIdAndUserId(6L, 1L)).thenReturn(Optional.of(delay));
        when(setupRepository.save(any(Setup.class))).thenAnswer(inv ->
                inv.getArgument(0));
        SetupRequest request = new SetupRequest("Setup1", null, null, null, null, null,
                List.of(new PedalSlotRequest(5L, "conf"), new PedalSlotRequest(6L, null)), oldImage);
        setupService.addSetup(request, 1L);
        ArgumentCaptor<Setup> captor = ArgumentCaptor.forClass(Setup.class);
        verify(setupRepository).save(captor.capture());
        List<PedalSlot> pedalboard = captor.getValue().getPedalboard();
        assertEquals(2, pedalboard.size());
        assertEquals(0, pedalboard.getFirst().getOrderIndex());
        assertEquals(ChainZone.PRE_AMP, pedalboard.getFirst().getChainZone());
        assertEquals("conf", pedalboard.getFirst().getConfig());
        assertEquals(1, pedalboard.get(1).getOrderIndex());
        assertEquals(ChainZone.FX_LOOP, pedalboard.get(1).getChainZone());
    }

    @Test
    void testAddSetupWithForeignPedal() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(pedalRepository.findByIdAndUserId(5L, 1L)).thenReturn(Optional.empty());
        SetupRequest request = new SetupRequest("Setup1", null, null, null, null, null,
                List.of(new PedalSlotRequest(5L, null)), oldImage);
        assertThrows(ResourceNotFoundException.class, () -> setupService.addSetup(request, 1L));
        verify(setupRepository, never()).save(any());
    }

    @Test
    void testUpdateExistingSetup() {
        String newImage = "https://res.cloudinary.com/demo/image/upload/new.png";
        SetupRequest newData = new SetupRequest("Setup2", "desc", null,
                null, null, null, null, newImage);
        SetupResponse expected = new SetupResponse(10L, "Setup2", "desc", null,
                null, null, null, new ArrayList<>(), newImage);
        when(setupRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(setup));
        when(setupRepository.save(any(Setup.class))).thenAnswer(inv -> inv.getArgument(0));
        assertEquals(expected, setupService.updateSetup(newData, 10L, 1L));
        verify(cloudinaryService).replaceImage(oldImage, newData.imageUrl());
    }

    @Test
    void testUpdateNonExistingSetup() {
        when(setupRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> setupService.updateSetup(request(null), 10L, 1L));
        verify(setupRepository, never()).save(any());
    }

    @Test
    void testUpdateClearsEquipmentAndPedalboard() {
        Guitar oldGuitar = new Guitar("Ibanez", "Roadstar II", 6, "HSS", "superstrat", null, user);
        oldGuitar.setId(2L);
        Amp oldAmp = new Amp("Marshall", "JCM800", AmpTypes.HEAD, null, user);
        oldAmp.setId(3L);
        Cab oldCab = new Cab("Marshall", "1960A", "Celestion 4*12", null, user);
        oldCab.setId(15L);
        setup.setGuitar(oldGuitar);
        setup.setAmp(oldAmp);
        setup.setCab(oldCab);
        Pedal oldPedal = new Pedal("Ibanez", "Tubescreamer", PedalTypes.OVERDRIVE, null, user);
        oldPedal.setId(5L);
        setup.setPedalboard(new ArrayList<>(List.of(
                new PedalSlot(setup, oldPedal, 0, ChainZone.PRE_AMP, "old"))));
        when(setupRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(setup));
        when(setupRepository.save(any(Setup.class))).thenAnswer(inv -> inv.getArgument(0));
        SetupResponse response = setupService.updateSetup(request(null), 10L, 1L);
        assertNull(response.guitar());
        assertNull(response.amp());
        assertNull(response.cab());
        assertTrue(response.pedalboard().isEmpty());
    }

    @Test
    void testDeleteExistingSetup() {
        when(setupRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(setup));
        setupService.deleteSetup(10L, 1L);
        verify(setupRepository).delete(setup);
        verify(cloudinaryService).deleteImageByUrl(setup.getImageUrl());
    }

    @Test
    void testDeleteNonExistingSetup() {
        when(setupRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> setupService.deleteSetup(10L, 1L));
        verify(setupRepository, never()).delete(any());
    }

    @Test
    void testDeleteSetupAdmin() {
        when(setupRepository.findById(10L)).thenReturn(Optional.of(setup));
        setupService.deleteSetupAdmin(setup.getId());
        verify(setupRepository).delete(setup);
        verify(cloudinaryService).deleteImageByUrl(setup.getImageUrl());
    }

    @Test
    void testGetExistingSetup() {
        when(setupRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.of(setup));
        assertEquals(response, setupService.getSetupById(10L, 1L));
    }

    @Test
    void testGetNonExistingSetup() {
        when(setupRepository.findByIdAndUserId(10L, 1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> setupService.getSetupById(10L, 1L));
        verify(setupRepository).findByIdAndUserId(10L, 1L);
    }

    @Test
    void testGetSetupByIdForeignUser() {
        when(setupRepository.findByIdAndUserId(10L, 2L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> setupService.getSetupById(10L, 2L));
        verify(setupRepository).findByIdAndUserId(10L, 2L);
    }

    @Test
    void testGetSetupsByUserId() {
        when(setupRepository.findAllByUserId(1L)).thenReturn(List.of(setup));
        assertEquals(List.of(response), setupService.getAllSetups(1L));
        verify(setupRepository).findAllByUserId(1L);
    }

    @Test
    void testGetSetupsAdmin() {
        when(setupRepository.findAll()).thenReturn(List.of(setup));
        assertEquals(List.of(response), setupService.getAllSetupsAdmin());
        verify(setupRepository).findAll();
    }
}
