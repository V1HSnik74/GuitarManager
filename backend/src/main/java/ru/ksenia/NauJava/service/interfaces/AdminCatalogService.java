package ru.ksenia.NauJava.service.interfaces;

import java.util.List;

import ru.ksenia.NauJava.dto.AdminCatalogItemResponse;

/**
 * Сервис для работы с админкой
 */

public interface AdminCatalogService {

    /**
     * Возвращает данные оборудования и пресетов всех пользователей из БД
     * @return данные оборудования и пресетов и информацию об их владельцах (id, имя)
     */
    List<AdminCatalogItemResponse> getCatalog();
}
