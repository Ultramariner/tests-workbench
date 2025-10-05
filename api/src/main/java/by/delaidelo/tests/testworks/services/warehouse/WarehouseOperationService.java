package by.delaidelo.tests.testworks.services.warehouse;

import java.util.List;

import by.delaidelo.tests.testworks.enums.WarehouseOperationType;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import by.delaidelo.tests.testworks.dao.WarehouseOperationRepository;
import by.delaidelo.tests.testworks.domain.WarehouseOperation;
import by.delaidelo.tests.testworks.enums.WarehouseOperationState;
import by.delaidelo.tests.testworks.services.warehouse.processors.AbstractWarehouseOperationProcessor;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class WarehouseOperationService {

    private final WarehouseOperationRepository opRes;
    private final List<AbstractWarehouseOperationProcessor> processors;

    //todo проверка наличия предметов на складе (после process())
    //todo перемещение между складами
    //todo создавать вместе с Item
    /**
     * Создание новой операции:
     * - устанавливаем начальное состояние PREPARED
     * - очищаем ссылки на source/reference в зависимости от типа
     */
    @Transactional
    public Long create(@NotNull WarehouseOperation operation) {
        operation.setState(WarehouseOperationState.PREPARED);
        operation.setCalculatedCosts(null);
        operation.setRemainingQuantity(null);

        if (operation.getType() == WarehouseOperationType.INCOMING) {
            operation.setSource(null);
            operation.setReference(null);
        } else if (operation.getType() == WarehouseOperationType.OUTGOING) {
            operation.setReference(null);
        } else {
            operation.setSource(null);
        }

        opRes.save(operation);
        operation.getItem().setWarehouseOperation(operation);
        return operation.getId();
    }

    //todo добавить проведение операций и справочник предметов на складах + страницы
    /**
     * Обработка и применение операции:
     * - находим подходящий процессор по типу операции
     * - выполняем логику в нем
     */
    @Transactional
    public void process(@NotNull Long operationId) {
        var operation = opRes.findById(operationId).orElseThrow();
        var processor = processors.stream()
                .filter(p -> p.supportedType() == operation.getType())
                .findFirst()
                .orElseThrow(() ->
                        new IllegalStateException("Unsupported operation type!")
                );
        processor.process(operation);
    }

    /**
     * Отмена операции:
     * - проверяем, что состояние PREPARED
     * - откатываем через процессор и удаляем запись
     */
    @Transactional
    public void rollback(@NotNull Long operationId) {
        var operation = opRes.findById(operationId)
                .orElseThrow(() ->
                        new EntityNotFoundException("Operation not found: " + operationId)
                );

        if (operation.getState() != WarehouseOperationState.PREPARED) {
            throw new IllegalStateException(
                    "Cannot rollback operation in state " + operation.getState()
            );
        }

        var processor = processors.stream()
                .filter(p -> p.supportedType() == operation.getType())
                .findFirst()
                .orElseThrow(() ->
                        new IllegalStateException("Unsupported operation type!")
                );

        processor.rollback(operation);
        operation.getItem().setWarehouseOperation(null);
        opRes.delete(operation);
    }
}

