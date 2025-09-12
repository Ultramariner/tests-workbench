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

    public SelectListItemDto fromInventoryItem(InventoryItem inventoryItem) {
        if (Objects.isNull(inventoryItem))
            return null;
        return new SelectListItemDto(inventoryItem.getId(), inventoryItem.getDocumentNumber());
    }

    public InventoryItem toInventoryItem(SelectListItemDto dto) {
        return Optional.ofNullable(dto)
                .map(SelectListItemDto::id)
                .flatMap(inventoryItemRepository::findById)
                .orElse(null);
    }
}
