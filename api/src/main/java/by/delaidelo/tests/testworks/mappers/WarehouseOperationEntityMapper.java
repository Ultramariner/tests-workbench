package by.delaidelo.tests.testworks.mappers;

import by.delaidelo.tests.testworks.dao.WarehouseOperationRepository;
import by.delaidelo.tests.testworks.domain.WarehouseOperation;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Component;

@Component
public class WarehouseOperationEntityMapper {

    private final WarehouseOperationRepository warehouseOperationRepository;

    public WarehouseOperationEntityMapper(
            WarehouseOperationRepository warehouseOperationRepository
    ) {
        this.warehouseOperationRepository = warehouseOperationRepository;
    }

    /**
     * Поиск операции по её id
     */
    public WarehouseOperation toWarehouseOperation(Long id) {
        return warehouseOperationRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("WarehouseOperation not found: " + id)
                );
    }
}

