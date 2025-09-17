package by.delaidelo.tests.testworks;

import by.delaidelo.tests.testworks.dao.InventoryItemRepository;
import by.delaidelo.tests.testworks.domain.InventoryItem;
import by.delaidelo.tests.testworks.domain.Item;
import by.delaidelo.tests.testworks.dto.InventoryItemDto;
import by.delaidelo.tests.testworks.dto.ItemDto;
import by.delaidelo.tests.testworks.dto.SelectListItemDto;
import by.delaidelo.tests.testworks.enums.InventoryItemStatus;
import by.delaidelo.tests.testworks.enums.ItemStatus;
import by.delaidelo.tests.testworks.mappers.InventoryItemEntityMapper;
import by.delaidelo.tests.testworks.mappers.InventoryItemMapper;
import by.delaidelo.tests.testworks.mappers.ItemMapper;
import by.delaidelo.tests.testworks.services.InventoryItemService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryItemServiceTest {

    @Mock
    InventoryItemRepository inventoryItemRepository;

    @Mock
    ItemMapper itemMapper;

    @Mock
    InventoryItemMapper inventoryItemMapper;

    @Mock
    InventoryItemEntityMapper inventoryItemEntityMapper;

    @InjectMocks
    InventoryItemService service;

    InventoryItemDto dto;
    InventoryItem entity;

    @BeforeEach
    void init() {
        dto = new InventoryItemDto();
        dto.setDocumentDate(LocalDate.now());
        dto.setDocumentNumber("DOC-1");
        dto.setContractor(new SelectListItemDto(1L, "C"));
        dto.setContract(new SelectListItemDto(1L, "CT"));
        dto.setWarehouse(new SelectListItemDto(1L, "W"));
        dto.setType(null);

        ItemDto childDto = new ItemDto();
        childDto.setStatus(ItemStatus.NEW);
        dto.setItems(List.of(childDto));

        entity = new InventoryItem();
    }

    @Test
    void create_ShouldMap_StatusAndSave() {
        // подготовка: существующая сущность с автозаполненной позицией
        Item child = new Item();
        child.setStatus(ItemStatus.NEW);
        entity.setItems(new ArrayList<>(List.of(child)));

        when(inventoryItemMapper.fromDto(dto)).thenReturn(entity);
        when(inventoryItemRepository.save(entity)).thenAnswer(invocation -> {
            entity.setId(123L);
            return entity;
        });

        Long id = service.create(dto);

        assertEquals(123L, id);
        assertFalse(entity.getItems().isEmpty());
        assertSame(entity, child.getInventoryItem());
        assertEquals(InventoryItemStatus.NEW, entity.getStatus());

        verify(inventoryItemMapper).fromDto(dto);
        verify(inventoryItemRepository).save(entity);
    }

    @Test
    void findById_ShouldReturnDto() {
        InventoryItemDto out = new InventoryItemDto();

        when(inventoryItemRepository.findById(42L))
                .thenReturn(Optional.of(entity));
        when(inventoryItemMapper.toDto(entity))
                .thenReturn(out);

        InventoryItemDto result = service.findById(42L);

        assertSame(out, result);
        verify(inventoryItemRepository).findById(42L);
        verify(inventoryItemMapper).toDto(entity);
    }

    @Test
    void find_ShouldPageThrough() {
        Page<InventoryItem> page = new PageImpl<>(List.of(entity));

        when(inventoryItemRepository.findAll(PageRequest.of(0, 10)))
                .thenReturn(page);

        InventoryItemDto out = new InventoryItemDto();
        when(inventoryItemMapper.toDto(entity))
                .thenReturn(out);

        Page<InventoryItemDto> result = service.find("", null, PageRequest.of(0, 10));

        assertEquals(1, result.getTotalElements());
        assertSame(out, result.getContent().get(0));
    }

    @Test
    void findSimple_ShouldUseEntityMapper() {
        InventoryItem sample = new InventoryItem();
        Page<InventoryItem> page = new PageImpl<>(List.of(sample));

        when(inventoryItemRepository
                .findAllByContractor_TitleContainingIgnoreCase("q", Pageable.ofSize(20)))
                .thenReturn(page);

        SelectListItemDto mapped = new SelectListItemDto(5L, "X");
        when(inventoryItemEntityMapper.fromInventoryItem(sample))
                .thenReturn(mapped);

        List<SelectListItemDto> list = service.findSimple(7L, "q");

        assertEquals(1, list.size());
        assertSame(mapped, list.get(0));
    }

    @Test
    void delete_ShouldCallRepository() {
        service.delete(77L);

        verify(inventoryItemRepository).deleteById(77L);
    }

    @Test
    void update_ShouldMergeChildren_RecalcStatusAndSave() {
        // подготовка: две существующие позиции
        Item existing1 = new Item();
        existing1.setId(1L);
        existing1.setStatus(ItemStatus.NEW);

        Item existing2 = new Item();
        existing2.setId(2L);
        existing2.setStatus(ItemStatus.NEW);

        entity.setItems(new ArrayList<>(List.of(existing1, existing2)));

        // DTO: обновляем первую, добавляем новую
        ItemDto dto1 = new ItemDto();
        dto1.setId(1L);
        dto1.setStatus(ItemStatus.CONFIRMED);

        ItemDto dtoNew = new ItemDto();
        dtoNew.setId(null);
        dtoNew.setStatus(ItemStatus.NEW);

        dto.setItems(List.of(dto1, dtoNew));

        when(inventoryItemRepository.findById(100L))
                .thenReturn(Optional.of(entity));

        // при обновлении существующей позиции обновляем статус
        doAnswer(invocation -> {
            Item target = invocation.getArgument(0);
            ItemDto source = invocation.getArgument(1);
            target.setStatus(source.getStatus());
            return null;
        }).when(itemMapper).update(any(Item.class), any(ItemDto.class));

        Item newItem = new Item();
        newItem.setStatus(ItemStatus.NEW);
        when(itemMapper.fromDto(dtoNew)).thenReturn(newItem);

        service.update(100L, dto);

        // проверяем слияние: осталась первая и новая позиция
        assertEquals(2, entity.getItems().size());
        assertTrue(entity.getItems().contains(existing1));
        assertTrue(entity.getItems().contains(newItem));
        assertFalse(entity.getItems().stream()
                .anyMatch(it -> Objects.equals(it.getId(), 2L)));

        verify(itemMapper).update(existing1, dto1);
        assertSame(entity, newItem.getInventoryItem());
        assertEquals(InventoryItemStatus.PROCESSING, entity.getStatus());
        verify(inventoryItemRepository).save(entity);
    }
}

