package ru.ksenia.NauJava.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import ru.ksenia.NauJava.dto.AdminCatalogItemResponse;
import ru.ksenia.NauJava.entity.Setup;
import ru.ksenia.NauJava.entity.User;
import ru.ksenia.NauJava.enums.AmpTypes;
import ru.ksenia.NauJava.enums.PedalTypes;
import ru.ksenia.NauJava.repository.AmpRepository;
import ru.ksenia.NauJava.repository.CabRepository;
import ru.ksenia.NauJava.repository.GuitarRepository;
import ru.ksenia.NauJava.repository.PedalRepository;
import ru.ksenia.NauJava.repository.SetupRepository;
import ru.ksenia.NauJava.service.interfaces.AdminCatalogService;

@Service
public class AdminCatalogServiceImpl implements AdminCatalogService {
    private final GuitarRepository guitarRepository;
    private final AmpRepository ampRepository;
    private final CabRepository cabRepository;
    private final PedalRepository pedalRepository;
    private final SetupRepository setupRepository;

    @Autowired
    public AdminCatalogServiceImpl(GuitarRepository guitarRepository, AmpRepository ampRepository, CabRepository cabRepository, PedalRepository pedalRepository, SetupRepository setupRepository) {
        this.guitarRepository = guitarRepository;
        this.ampRepository = ampRepository;
        this.cabRepository = cabRepository;
        this.pedalRepository = pedalRepository;
        this.setupRepository = setupRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdminCatalogItemResponse> getCatalog() {
        List<AdminCatalogItemResponse> result = new ArrayList<>();
        guitarRepository.findAll().forEach(guitar -> {
            User user = guitar.getUser();
            result.add(new AdminCatalogItemResponse(
                    guitar.getId(),
                    "Гитара",
                    guitar.getBrand() + " " + guitar.getModel(),
                    guitar.getPickupType() + "•" + guitar.getGuitarType(),
                    guitar.getImageUrl(),
                    user.getId(),
                    user.getUsername()
            ));
        });
        ampRepository.findAll().forEach(amp -> {
            User user = amp.getUser();
            result.add(new AdminCatalogItemResponse(
                    amp.getId(),
                    "Усилитель",
                    amp.getBrand() + " " + amp.getModel(),
                    amp.getAmpType() == AmpTypes.HEAD ? "Голова" : "Комбо",
                    amp.getImageUrl(),
                    user.getId(),
                    user.getUsername()
            ));
        });
        cabRepository.findAll().forEach(cab -> {
            User user = cab.getUser();
            result.add(new AdminCatalogItemResponse(
                    cab.getId(),
                    "Кабинет",
                    cab.getBrand() + " " + cab.getModel(),
                    cab.getSpeakers(),
                    cab.getImageUrl(),
                    user.getId(),
                    user.getUsername()
            ));
        });
        pedalRepository.findAll().forEach(pedal -> {
            User user = pedal.getUser();
            result.add(new AdminCatalogItemResponse(
                    pedal.getId(),
                    "Педаль",
                    pedal.getBrand() + " " + pedal.getModel(),
                    formatPedalType(pedal.getPedalType()),
                    pedal.getImageUrl(),
                    user.getId(),
                    user.getUsername()
            ));
        });
        setupRepository.findAllForAdminCatalog().forEach(setup -> {
            User user = setup.getUser();
            result.add(new AdminCatalogItemResponse(
                    setup.getId(),
                    "Пресет",
                    setup.getName(),
                    formatSetupSubstring(setup),
                    setup.getImageUrl(),
                    user.getId(),
                    user.getUsername()
            ));
        });
        return result;
    }

    private String formatPedalType(PedalTypes type) {
        return Arrays.stream(type.name().toLowerCase().split("_"))
                .map(word -> Character.toUpperCase(word.charAt(0)) + word.substring(1))
                .collect(Collectors.joining(" "));
    }

    private String formatSetupSubstring(Setup setup) {
        List<String> parts = new ArrayList<>();
        if (setup.getGuitar() != null)
            parts.add(setup.getGuitar().getBrand() + " " + setup.getGuitar().getModel());
        if (setup.getAmp() != null)
            parts.add(setup.getAmp().getBrand() + " " + setup.getAmp().getModel());
        return parts.isEmpty() ? "Гитара и усилитель не выбраны" : String.join("•", parts);
    }
}
