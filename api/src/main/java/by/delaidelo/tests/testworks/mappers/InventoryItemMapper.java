package by.delaidelo.tests.testworks.mappers;

import by.delaidelo.tests.testworks.domain.InventoryItem;
import by.delaidelo.tests.testworks.dto.InventoryItemDto;
import by.delaidelo.tests.testworks.enums.ItemStatus;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring",
        uses = {
                ContractorEntityMapper.class,
                ContractEntityMapper.class,
                WarehouseEntityMapper.class,
                ItemMapper.class
        })
public interface InventoryItemMapper
        extends MappableEntity<InventoryItem, InventoryItemDto> {

    @Override
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "items", source = "items")
    InventoryItem fromDto(InventoryItemDto dto);

    @Override
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "items", source = "items")
    @Mapping(target = "type", ignore = true)
    @Mapping(target = "status", ignore = true)
    void update(@MappingTarget InventoryItem entity, InventoryItemDto dto);

    @AfterMapping
    default void linkItems(@MappingTarget InventoryItem parent) {
        if (parent.getItems() != null) {
            parent.getItems().forEach(item -> {
                item.setInventoryItem(parent);
                if (item.getStatus() == null) {
                    item.setStatus(ItemStatus.NEW);
                }
            });
        }
    }
}
