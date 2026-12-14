package ru.ksenia.NauJava.service.interfaces;

import java.util.List;

import ru.ksenia.NauJava.dto.AdminCatalogItemResponse;

public interface AdminCatalogService {
    List<AdminCatalogItemResponse> getCatalog();
}
