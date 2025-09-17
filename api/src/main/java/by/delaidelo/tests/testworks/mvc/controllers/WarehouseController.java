package by.delaidelo.tests.testworks.mvc.controllers;

import by.delaidelo.tests.testworks.dto.SelectListItemDto;
import by.delaidelo.tests.testworks.dto.WarehouseDto;
import by.delaidelo.tests.testworks.mappers.WarehouseMapper;
import by.delaidelo.tests.testworks.services.warehouse.WarehousesService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.function.Function;

@RestController
@RequestMapping("/warehouses")
@CrossOrigin("*")
public class WarehouseController {
    private final WarehousesService service;
    private final WarehouseMapper mapper;
    //todo пересмотреть маппинг
    private final Function<WarehouseDto, SelectListItemDto> toItem =
            dto -> new SelectListItemDto(dto.getId(), dto.getTitle());

    public WarehouseController(WarehousesService service, WarehouseMapper mapper) {
        this.service = service;
        this.mapper  = mapper;
    }

    @GetMapping("/{id:\\d+}")
    public WarehouseDto findById(@PathVariable("id") Long id) {
        return service.findById(id);
    }

    @GetMapping
    public Page<WarehouseDto> find(@RequestParam(required = false, defaultValue = "") String query, Pageable pageable) {
        return service.findWarehouses(query, pageable);
    }

    @GetMapping("/simple")
    public List<SelectListItemDto> simple(
            @RequestParam(defaultValue = "") String query
    ) {
        // Ограничение 20 по аналогии с ContractController
        Page<WarehouseDto> page = find(query, PageRequest.of(0, 20, Sort.by("title")));
        return page.getContent()
                .stream()
                .map(toItem)
                .toList();
    }

    @PostMapping
    public ResponseEntity<Long> create(@RequestBody WarehouseDto dto) {
        final var id = service.create(dto);
        return ResponseEntity.ok(id);
    }

    @PutMapping("/{id:\\d+}")
    public void update(@PathVariable("id") Long id, @RequestBody @Valid WarehouseDto dto) {
        service.update(id, dto);
    }

    @PostMapping("/{id:\\d+}/switch")
    public void switchState(@PathVariable("id") Long id) {
        service.switchState(id);
    }

    @DeleteMapping("/{id:\\d+}")
    public void delete(@PathVariable("id") Long id) {
        service.delete(id);
    }
}

