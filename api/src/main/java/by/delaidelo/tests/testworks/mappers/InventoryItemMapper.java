package by.delaidelo.tests.testworks.mappers;

import by.delaidelo.tests.testworks.domain.InventoryItem;
import by.delaidelo.tests.testworks.dto.InventoryItemDto;
import org.mapstruct.Mapper;

@Mapper(uses = {InventoryItemEntityMapper.class})
public interface InventoryItemMapper extends MappableEntity<InventoryItem, InventoryItemDto> {
}
