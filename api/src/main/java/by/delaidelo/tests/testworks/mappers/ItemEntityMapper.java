package by.delaidelo.tests.testworks.mappers;

import by.delaidelo.tests.testworks.dao.InventoryItemRepository;
import by.delaidelo.tests.testworks.domain.InventoryItem;
import by.delaidelo.tests.testworks.domain.Item;
import by.delaidelo.tests.testworks.dto.SelectListItemDto;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.Optional;

@Component
public class ItemEntityMapper {

    private final InventoryItemRepository inventoryItemRepository;

    public ItemEntityMapper(InventoryItemRepository inventoryItemRepository) {
        this.inventoryItemRepository = inventoryItemRepository;
    }

    public SelectListItemDto fromInventoryItem(Item item) {
        if (Objects.isNull(item))
            return null;
        return new SelectListItemDto(item.getId(), item.getItemType().getTitle());
    }

    public InventoryItem toInventoryItem(SelectListItemDto dto) {
        return Optional.ofNullable(dto)
                .map(SelectListItemDto::id)
                .flatMap(inventoryItemRepository::findById)
                .orElse(null);
    }
}
