package by.delaidelo.tests.testworks.mappers;

import by.delaidelo.tests.testworks.dao.WarehouseItemTypeRepository;
import by.delaidelo.tests.testworks.domain.WarehouseItemType;
import by.delaidelo.tests.testworks.dto.SelectListItemDto;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.Optional;

@Component
public class WarehouseItemTypeEntityMapper {

    private final WarehouseItemTypeRepository warehouseItemTypeRepository;

    public WarehouseItemTypeEntityMapper(WarehouseItemTypeRepository warehouseItemTypeRepository) {
        this.warehouseItemTypeRepository = warehouseItemTypeRepository;
    }

    public SelectListItemDto fromWarehouseItemType(WarehouseItemType warehouseItemType) {
        if (Objects.isNull(warehouseItemType))
            return null;
        return new SelectListItemDto(warehouseItemType.getId(), warehouseItemType.getTitle());
    }

    public WarehouseItemType toWarehouseItemType(SelectListItemDto dto) {
        if (dto == null || dto.id() <= 0) {
            return null;
        }
        return warehouseItemTypeRepository
                .findById(dto.id())
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "WarehouseItemType not found: " + dto.id()
                        )
                );

    }
}
