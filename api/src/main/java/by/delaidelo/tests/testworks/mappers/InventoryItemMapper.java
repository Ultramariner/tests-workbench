package by.delaidelo.tests.testworks.mappers;

import by.delaidelo.tests.testworks.domain.InventoryItem;
import by.delaidelo.tests.testworks.dto.InventoryItemDto;
import by.delaidelo.tests.testworks.enums.ItemStatus;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(
        componentModel = "spring",
        uses = {
                ContractorEntityMapper.class,
                ContractEntityMapper.class,
                WarehouseEntityMapper.class,
                WarehouseItemTypeEntityMapper.class,
                ItemMapper.class
        }
)
public interface InventoryItemMapper {

    InventoryItemDto toDto(InventoryItem entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    InventoryItem fromDto(InventoryItemDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "items", ignore = true)
    void update(@MappingTarget InventoryItem entity, InventoryItemDto dto);

    /**
     * После маппинга — установить обратную ссылку на родительский InventoryItem
     */
    @AfterMapping
    default void linkItems(@MappingTarget InventoryItem inv) {
        if (inv.getItems() != null) {
            inv.getItems().forEach(item -> item.setInventoryItem(inv));
        }
    }
}

