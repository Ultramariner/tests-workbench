package by.delaidelo.tests.testworks.mappers;

import by.delaidelo.tests.testworks.dao.InventoryItemRepository;
import by.delaidelo.tests.testworks.domain.InventoryItem;
import by.delaidelo.tests.testworks.dto.SelectListItemDto;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.Optional;

@Component
public class InventoryItemEntityMapper {

    private final InventoryItemRepository inventoryItemRepository;

    public InventoryItemEntityMapper(InventoryItemRepository inventoryItemRepository) {
        this.inventoryItemRepository = inventoryItemRepository;
    }

    /**
     * Item для списочного отображения: id + documentNumber
     */
    public SelectListItemDto fromInventoryItem(InventoryItem inventoryItem) {
        if (inventoryItem == null) {
            return null;
        }
        return new SelectListItemDto(
                inventoryItem.getId(),
                inventoryItem.getDocumentNumber()
        );
    }

    /**
     * Поиск InventoryItem по элементу списка
     */
    public InventoryItem toInventoryItem(SelectListItemDto dto) {
        return Optional.ofNullable(dto)
                .map(SelectListItemDto::id)
                .flatMap(inventoryItemRepository::findById)
                .orElse(null);
    }
}

