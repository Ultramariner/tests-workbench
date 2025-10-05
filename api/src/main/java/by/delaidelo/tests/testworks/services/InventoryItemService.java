package by.delaidelo.tests.testworks.services;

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
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class InventoryItemService {

    private final InventoryItemRepository inventoryItemRepository;
    private final ItemMapper itemMapper;
    private final InventoryItemMapper inventoryItemMapper;
    private final InventoryItemEntityMapper inventoryItemEntityMapper;

    public InventoryItemService(
            InventoryItemRepository inventoryItemRepository,
            ItemMapper itemMapper,
            InventoryItemMapper inventoryItemMapper,
            InventoryItemEntityMapper inventoryItemEntityMapper
    ) {
        this.inventoryItemRepository      = inventoryItemRepository;
        this.itemMapper                   = itemMapper;
        this.inventoryItemMapper          = inventoryItemMapper;
        this.inventoryItemEntityMapper    = inventoryItemEntityMapper;
    }

    @Transactional(readOnly = true)
    public Page<InventoryItemDto> find(
            String query,
            Long contractorId,
            Pageable pageable
    ) {
        Page<InventoryItem> page;
        boolean hasContractor = contractorId != null;
        boolean hasQuery      = query != null && !query.isBlank();

        //todo убрать else if
        if (hasContractor && hasQuery) {
            page = inventoryItemRepository
                    .findByContractorIdAndDocumentNumberContainingIgnoreCase(
                            contractorId, query, pageable
                    );

        } else if (hasContractor) {
            page = inventoryItemRepository
                    .findByContractorId(contractorId, pageable);

        } else if (hasQuery) {
            page = inventoryItemRepository
                    .findByDocumentNumberContainingIgnoreCase(query, pageable);

        } else {
            page = inventoryItemRepository.findAll(pageable);
        }

        return page.map(inventoryItemMapper::toDto);
    }

    @Transactional(readOnly = true)
    public List<SelectListItemDto> findSimple(
            Long contractorId,
            String query
    ) {
        return inventoryItemRepository
                .findAllByContractor_TitleContainingIgnoreCase(
                        query, Pageable.ofSize(20)
                )
                .map(inventoryItemEntityMapper::fromInventoryItem)
                .toList();
    }

    /**
     * Пересчитывает статус ведомости в зависимости от статусов позиций:
     * - NEW   — все позиции новые
     * - PROCESSING — есть хотя бы одна новая, но не все
     * - COMPLETED  — ни одна позиция не новая
     */
    private void recalcStatus(InventoryItem inv) {
        boolean allNew = inv.getItems().stream()
                .allMatch(i -> i.getStatus() == ItemStatus.NEW);
        boolean anyNew = inv.getItems().stream()
                .anyMatch(i -> i.getStatus() == ItemStatus.NEW);

        if (allNew) {
            inv.setStatus(InventoryItemStatus.NEW);
        } else if (anyNew) {
            inv.setStatus(InventoryItemStatus.PROCESSING);
        } else {
            inv.setStatus(InventoryItemStatus.COMPLETED);
        }
    }

    @Transactional
    public Long create(InventoryItemDto dto) {
        // Маппинг DTO в сущность, установка начальных полей
        InventoryItem inv = inventoryItemMapper.fromDto(dto);
        inv.setStatus(InventoryItemStatus.NEW);

        List<Item> items = inv.getItems();
        if (items == null) {
            items = new ArrayList<>();
            inv.setItems(items);
        }

        // Привязать каждую позицию к создаваемой ведомости
        items.forEach(item -> item.setInventoryItem(inv));

        recalcStatus(inv);
        inventoryItemRepository.save(inv);
        return inv.getId();
    }

    @Transactional
    public void update(Long id, InventoryItemDto dto) {
        // Загрузка существующей ведомости
        InventoryItem inv = inventoryItemRepository.findById(id).orElseThrow();

        // Обновление простых полей (кроме списка items)
        inventoryItemMapper.update(inv, dto);

        // Слияние старых и новых позиций
        Map<Long, Item> existing = inv.getItems().stream()
                .collect(Collectors.toMap(Item::getId, Function.identity()));

        List<Item> merged = new ArrayList<>();
        //todo перенести в маппер
        for (ItemDto dtoItem : dto.getItems()) {
            if (dtoItem.getId() != null && existing.containsKey(dtoItem.getId())) {
                // Обновляем существующую позицию
                Item item = existing.get(dtoItem.getId());
                itemMapper.update(item, dtoItem);
                merged.add(item);
            } else {
                // Создаём новую позицию
                Item item = itemMapper.fromDto(dtoItem);
                item.setInventoryItem(inv);
                merged.add(item);
            }
        }

        // Заменяем старый список на объединённый
        inv.getItems().clear();
        inv.getItems().addAll(merged);

        recalcStatus(inv);
        inventoryItemRepository.save(inv);
    }

    @Transactional
    public void delete(@NotNull Long inventoryItemId) {
        inventoryItemRepository.deleteById(inventoryItemId);
    }

    @Transactional(readOnly = true)
    public InventoryItemDto findById(Long id) {
        InventoryItem inv = inventoryItemRepository.findById(id).orElseThrow();
        return inventoryItemMapper.toDto(inv);
    }
}

