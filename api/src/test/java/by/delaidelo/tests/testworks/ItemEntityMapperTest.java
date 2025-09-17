package by.delaidelo.tests.testworks;

import by.delaidelo.tests.testworks.dao.InventoryItemRepository;
import by.delaidelo.tests.testworks.domain.InventoryItem;
import by.delaidelo.tests.testworks.domain.Item;
import by.delaidelo.tests.testworks.domain.WarehouseItemType;
import by.delaidelo.tests.testworks.dto.SelectListItemDto;
import by.delaidelo.tests.testworks.enums.WarehouseItemGroup;
import by.delaidelo.tests.testworks.mappers.ItemEntityMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

public class ItemEntityMapperTest {

    @Mock
    InventoryItemRepository invRepo;

    @InjectMocks
    ItemEntityMapper mapper;

    @BeforeEach
    void init() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void fromInventoryItem_Null() {
        assertNull(mapper.fromInventoryItem(null));
    }

    @Test
    void fromInventoryItem_NotNull() {
        Item item = new Item();
        item.setId(7L);
        WarehouseItemType type = new WarehouseItemType();
        type.setTitle("X");
        type.setGroup(WarehouseItemGroup.GOODS);
        item.setItemType(type);

        SelectListItemDto dto = mapper.fromInventoryItem(item);
        assertEquals(7L, dto.id());
        assertEquals("X", dto.title());
    }

    @Test
    void toInventoryItem_Found() {
        SelectListItemDto dto = new SelectListItemDto(3L, "Q");
        InventoryItem inv = new InventoryItem();
        when(invRepo.findById(3L)).thenReturn(Optional.of(inv));

        InventoryItem result = mapper.toInventoryItem(dto);
        assertSame(inv, result);
    }

    @Test
    void toInventoryItem_NotFoundOrNull() {
        assertNull(mapper.toInventoryItem(null));
        when(invRepo.findById(9L)).thenReturn(Optional.empty());
        assertNull(mapper.toInventoryItem(new SelectListItemDto(9L, "A")));
    }
}
