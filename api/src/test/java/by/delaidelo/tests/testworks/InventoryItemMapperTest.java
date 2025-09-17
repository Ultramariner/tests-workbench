package by.delaidelo.tests.testworks;

import by.delaidelo.tests.testworks.domain.InventoryItem;
import by.delaidelo.tests.testworks.domain.Item;
import by.delaidelo.tests.testworks.dto.InventoryItemDto;
import by.delaidelo.tests.testworks.dto.ItemDto;
import by.delaidelo.tests.testworks.enums.InventoryItemStatus;
import by.delaidelo.tests.testworks.mappers.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class InventoryItemMapperTest {

    @Mock
    private ContractorEntityMapper contractorEntityMapper;
    @Mock
    private ContractEntityMapper contractEntityMapper;
    @Mock
    private WarehouseEntityMapper warehouseEntityMapper;
    @Mock
    private WarehouseItemTypeEntityMapper itemTypeEntityMapper;
    @Mock
    private ItemMapper itemMapper;

    @InjectMocks
    private InventoryItemMapperImpl mapper;

    @Test
    void fromDto_ShouldMapItemsAndLinkThem() {
        InventoryItemDto dto = new InventoryItemDto();
        ItemDto itemDto = new ItemDto();
        dto.setItems(List.of(itemDto));

        // настроить поведение маппера ItemMapper
        Item newItem = new Item();
        when(itemMapper.fromDto(itemDto)).thenReturn(newItem);

        InventoryItem inv = mapper.fromDto(dto);

        // список позиций создан и связан с родителем
        assertNotNull(inv.getItems());
        assertSame(inv, newItem.getInventoryItem());
    }

    @Test
    void toDto_ShouldIncludeItemsAndStatus() {
        InventoryItem inv = new InventoryItem();
        inv.setId(11L);
        inv.setStatus(InventoryItemStatus.NEW);

        Item child = new Item();
        inv.setItems(List.of(child));

        ItemDto childDto = new ItemDto();
        when(itemMapper.toDto(child)).thenReturn(childDto);

        InventoryItemDto dto = mapper.toDto(inv);

        assertEquals(11L, dto.getId());
        assertSame(childDto, dto.getItems().get(0));
        assertEquals(InventoryItemStatus.NEW, dto.getStatus());
    }
}

