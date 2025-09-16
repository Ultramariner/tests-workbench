package by.delaidelo.tests.testworks.mappers;

import by.delaidelo.tests.testworks.domain.Item;
import by.delaidelo.tests.testworks.dto.ItemDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring",
        uses = WarehouseItemTypeEntityMapper.class)
public interface ItemMapper extends MappableEntity<Item, ItemDto> {

    @Mapping(target = "operationId", source = "warehouseOperation.id")
    ItemDto toDto(Item entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "inventoryItem", ignore = true)
    @Mapping(target = "warehouseOperation", ignore = true)
    Item fromDto(ItemDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "inventoryItem", ignore = true)
    @Mapping(target = "warehouseOperation", ignore = true)
    void update(@MappingTarget Item entity, ItemDto dto);

}
