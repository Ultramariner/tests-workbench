package by.delaidelo.tests.testworks.mappers;

import by.delaidelo.tests.testworks.dao.WarehouseItemTypeRepository;
import by.delaidelo.tests.testworks.domain.WarehouseItemType;
import by.delaidelo.tests.testworks.dto.SelectListItemDto;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class WarehouseItemTypeEntityMapper {

    private final WarehouseItemTypeRepository repo;

    public WarehouseItemTypeEntityMapper(WarehouseItemTypeRepository repo) {
        this.repo = repo;
    }

    public WarehouseItemType toEntity(SelectListItemDto dto) {
        if (dto == null) {
            return null;
        }
        return repo.findById(dto.id())
                .orElseThrow(() ->
                        new EntityNotFoundException("Тип товара не найден: " + dto.id())
                );
    }

    public WarehouseItemType toEntity(Long id) {
        if (id == null) {
            return null;
        }
        return repo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("ItemType not found: " + id));
    }

    public SelectListItemDto toDto(WarehouseItemType entity) {
        if (entity == null) {
            return null;
        }
        return new SelectListItemDto(entity.getId(), entity.getTitle());
    }
}
