package by.delaidelo.tests.testworks;

import by.delaidelo.tests.testworks.dao.InventoryItemRepository;
import by.delaidelo.tests.testworks.domain.InventoryItem;
import by.delaidelo.tests.testworks.dto.SelectListItemDto;
import by.delaidelo.tests.testworks.mappers.InventoryItemEntityMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

public class InventoryItemEntityMapperTest {

    @Mock
    InventoryItemRepository invRepo;

    @InjectMocks
    InventoryItemEntityMapper mapper;

    @BeforeEach
    void init() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void fromInventoryItem_Null() {
        // Должен вернуть null для входного null
        assertNull(mapper.fromInventoryItem(null));
    }

    @Test
    void fromInventoryItem_NotNull() {
        InventoryItem inv = new InventoryItem();
        inv.setId(8L);
        inv.setDocumentNumber("DOC8");

        SelectListItemDto dto = mapper.fromInventoryItem(inv);
        assertEquals(8L, dto.id());
        assertEquals("DOC8", dto.title());
    }

    @Test
    void toInventoryItem_Found() {
        SelectListItemDto dto = new SelectListItemDto(12L, "Z");
        InventoryItem inv = new InventoryItem();
        when(invRepo.findById(12L)).thenReturn(Optional.of(inv));

        InventoryItem result = mapper.toInventoryItem(dto);
        assertSame(inv, result);
    }

    @Test
    void toInventoryItem_NotFoundOrNull() {
        // null DTO → null
        assertNull(mapper.toInventoryItem(null));

        // не найден → null
        when(invRepo.findById(100L)).thenReturn(Optional.empty());
        assertNull(mapper.toInventoryItem(new SelectListItemDto(100L, "X")));
    }
}

