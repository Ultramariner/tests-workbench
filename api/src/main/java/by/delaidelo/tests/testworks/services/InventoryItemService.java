package by.delaidelo.tests.testworks.services;

import by.delaidelo.tests.testworks.dao.InventoryItemRepository;
import by.delaidelo.tests.testworks.domain.InventoryItem;
import by.delaidelo.tests.testworks.dto.InventoryItemDto;
import by.delaidelo.tests.testworks.dto.SelectListItemDto;
import by.delaidelo.tests.testworks.enums.InventoryItemStatus;
import by.delaidelo.tests.testworks.enums.ItemStatus;
import by.delaidelo.tests.testworks.mappers.InventoryItemEntityMapper;
import by.delaidelo.tests.testworks.mappers.InventoryItemMapper;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InventoryItemService {

    private final InventoryItemRepository inventoryItemRepository;
    private final InventoryItemMapper inventoryItemMapper;
    private final InventoryItemEntityMapper inventoryItemEntityMapper;

    public InventoryItemService(InventoryItemRepository inventoryItemRepository, InventoryItemMapper inventoryItemMapper, InventoryItemEntityMapper inventoryItemEntityMapper) {
        this.inventoryItemRepository = inventoryItemRepository;
        this.inventoryItemMapper = inventoryItemMapper;
        this.inventoryItemEntityMapper = inventoryItemEntityMapper;
    }

    @Transactional(readOnly = true)
    public Page<InventoryItemDto> find(Pageable pageable) {
        return inventoryItemRepository.findAll(pageable)
                .map(inventoryItemMapper::toDto);
    }

    @Transactional(readOnly = true)
    public List<SelectListItemDto> findSimple(Long contractorId, String query) {
        return inventoryItemRepository.findAllByContractor_TitleContainingIgnoreCase(query, Pageable.ofSize(20))
                .map(inventoryItemEntityMapper::fromInventoryItem)
                .toList();
    }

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
        InventoryItem inv = inventoryItemMapper.fromDto(dto);
        inv.setType(dto.getType());
        inv.setStatus(InventoryItemStatus.NEW);
        inventoryItemRepository.save(inv);
        return inv.getId();
    }

    @Transactional
    public void update(Long id, InventoryItemDto dto) {
        InventoryItem inv = inventoryItemRepository.findById(id).orElseThrow();
        inventoryItemMapper.update(inv, dto);
        recalcStatus(inv);
        inventoryItemRepository.save(inv);
    }

    @Transactional
    public void delete(@NotNull Long inventoryItemId) {
        inventoryItemRepository.deleteById(inventoryItemId);
    }

    @Transactional(readOnly = true)
    public InventoryItemDto findById(Long id) {
        final var inventoryItem = inventoryItemRepository.findById(id).orElseThrow();
        return inventoryItemMapper.toDto(inventoryItem);
    }
}
