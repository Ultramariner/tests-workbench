package by.delaidelo.tests.testworks;

import by.delaidelo.tests.testworks.domain.Item;
import by.delaidelo.tests.testworks.domain.InventoryItem;
import by.delaidelo.tests.testworks.domain.WarehouseOperation;
import by.delaidelo.tests.testworks.dto.ItemDto;
import by.delaidelo.tests.testworks.mappers.ItemMapper;
import by.delaidelo.tests.testworks.mappers.ItemMapperImpl;
import by.delaidelo.tests.testworks.mappers.WarehouseItemTypeEntityMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class ItemMapperTest {

    @Mock
    private WarehouseItemTypeEntityMapper warehouseItemTypeEntityMapper;

    @InjectMocks
    private ItemMapperImpl mapper;

    @Test
    void toDto_ShouldMapOperationId() {
        WarehouseOperation op = new WarehouseOperation();
        op.setId(42L);

        Item entity = new Item();
        entity.setId(7L);
        entity.setWarehouseOperation(op);

        ItemDto dto = mapper.toDto(entity);
        assertEquals(7L, dto.getId());
        assertEquals(42L, dto.getOperationId());
    }

    @Test
    void fromDtoAndUpdate_ShouldIgnoreIdAndLinks() {
        ItemDto dto = new ItemDto();
        dto.setId(99L);
        dto.setOperationId(13L);

        // проверяем создание новой сущности
        Item fresh = mapper.fromDto(dto);
        assertNull(fresh.getId());
        assertNull(fresh.getWarehouseOperation());
        assertNull(fresh.getInventoryItem());

        // проверяем обновление существующей сущности
        Item existing = new Item();
        existing.setId(5L);
        existing.setWarehouseOperation(new WarehouseOperation());
        existing.setInventoryItem(new InventoryItem());

        mapper.update(existing, dto);
        assertEquals(5L, existing.getId());
        assertNotNull(existing.getWarehouseOperation());
    }
}

