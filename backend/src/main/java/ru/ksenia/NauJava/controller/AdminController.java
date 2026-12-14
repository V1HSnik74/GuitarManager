package ru.ksenia.NauJava.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import ru.ksenia.NauJava.dto.AdminCatalogItemResponse;
import ru.ksenia.NauJava.service.interfaces.AdminCatalogService;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final AdminCatalogService adminCatalogService;

    public AdminController(AdminCatalogService adminCatalogService) {
        this.adminCatalogService = adminCatalogService;
    }

    @GetMapping("/catalog")
    public List<AdminCatalogItemResponse> getCatalog() {
        return adminCatalogService.getCatalog();
    }
}
