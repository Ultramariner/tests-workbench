package by.delaidelo.tests.testworks.mvc.controllers;

import by.delaidelo.tests.testworks.dao.ItemRepository;
import by.delaidelo.tests.testworks.domain.Item;
import by.delaidelo.tests.testworks.domain.WarehouseOperation;
import by.delaidelo.tests.testworks.dto.WarehouseOperationDto;
import by.delaidelo.tests.testworks.mappers.WarehouseOperationMapper;
import by.delaidelo.tests.testworks.services.warehouse.WarehouseOperationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/warehouse-operations")
@CrossOrigin("*")
public class WarehouseOperationController {

    private final WarehouseOperationService operationService;
    private final WarehouseOperationMapper mapper;
    private final ItemRepository itemRepository;

    public WarehouseOperationController(WarehouseOperationService operationService, WarehouseOperationMapper mapper, ItemRepository itemRepository) {
        this.operationService = operationService;
        this.mapper = mapper;
        this.itemRepository = itemRepository;
    }

    /**
     * Создать операцию PREPARED
     */
    @PostMapping
    public ResponseEntity<Long> create(@RequestBody @Valid WarehouseOperationDto dto) {
        WarehouseOperation op = mapper.toEntity(dto);
        Item item = itemRepository.findById(dto.getItemId())
                .orElseThrow();
        op.setItem(item);
        Long id = operationService.create(op);
        return ResponseEntity.ok(id);
    }

    /**
     * Отменить ранее созданную PREPARED-операцию
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> rollback(@PathVariable Long id) {
        operationService.rollback(id);
        return ResponseEntity.noContent().build();
    }
}
