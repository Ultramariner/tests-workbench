package by.delaidelo.tests.testworks.mvc.controllers;

import by.delaidelo.tests.testworks.dto.InventoryItemDto;
import by.delaidelo.tests.testworks.dto.SelectListItemDto;
import by.delaidelo.tests.testworks.services.InventoryItemService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/inventory-items")
@CrossOrigin("*")
public class InventoryItemController {

    private final InventoryItemService service;

    public InventoryItemController(InventoryItemService service) {
        this.service = service;
    }

    @GetMapping
    public Page<InventoryItemDto> find(
            @RequestParam(required = false) Long contractorId, @RequestParam(defaultValue = "") String query,
            Pageable pageable) {
        return service.find(pageable);
    }

    /**
     * Return no more than 20 records
     *
     * @param query
     * @return
     */
    @GetMapping("/simple")
    public List<SelectListItemDto> findSimple(@RequestParam Long contractorId,
                                              @RequestParam(defaultValue = "") String query) {
        return service.findSimple(contractorId, query);
    }

    @PostMapping
    public ResponseEntity<Long> create(@RequestBody @Valid InventoryItemDto dto) {
        final var id = service.create(dto);
        return ResponseEntity.ok(id);
    }

    @PutMapping("/{id:\\d+}")
    public void update(@PathVariable Long id, @RequestBody InventoryItemDto dto) {
        service.update(id, dto);
    }

    @DeleteMapping("/{id:\\d+}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @GetMapping("/{id:\\d+}")
    public InventoryItemDto findById(@PathVariable Long id) {
        return service.findById(id);
    }
}

