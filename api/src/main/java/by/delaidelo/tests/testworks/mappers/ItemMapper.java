package by.delaidelo.tests.testworks.mappers;

import by.delaidelo.tests.testworks.domain.Item;
import by.delaidelo.tests.testworks.dto.ItemDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring",
        uses = WarehouseItemTypeEntityMapper.class)
public interface ItemMapper extends MappableEntity<Item, ItemDto> {

    @Override
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "inventoryItem", ignore = true)
    Item fromDto(ItemDto dto);

    @Override
    @Mapping(target = "inventoryItem", ignore = true)
    void update(@MappingTarget Item entity, ItemDto dto);
}
