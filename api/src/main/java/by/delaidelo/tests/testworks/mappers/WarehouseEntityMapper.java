package by.delaidelo.tests.testworks.mappers;

import by.delaidelo.tests.testworks.dao.WarehouseRepositry;
import by.delaidelo.tests.testworks.domain.Warehouse;
import by.delaidelo.tests.testworks.dto.SelectListItemDto;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class WarehouseEntityMapper {

    private final WarehouseRepositry warehouseRepository;

    public WarehouseEntityMapper(WarehouseRepositry warehouseRepository) {
        this.warehouseRepository = warehouseRepository;
    }

    public SelectListItemDto fromWarehouse(Warehouse warehouse) {
        if (warehouse == null) {
            return null;
        }
        return new SelectListItemDto(warehouse.getId(), warehouse.getTitle());
    }

    public Warehouse toWarehouse(SelectListItemDto dto) {
        return Optional.ofNullable(dto)
                .map(SelectListItemDto::id)
                .flatMap(warehouseRepository::findById)
                .orElse(null);
    }

    public Warehouse toWarehouse(Long id) {
        if (id == null) {
            return null;
        }
        return warehouseRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Warehouse not found: " + id));
    }
}