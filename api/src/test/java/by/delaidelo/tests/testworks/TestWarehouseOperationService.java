package by.delaidelo.tests.testworks;

import java.math.BigDecimal;
import java.time.LocalDate;

import by.delaidelo.tests.testworks.dao.*;
import by.delaidelo.tests.testworks.domain.*;
import by.delaidelo.tests.testworks.enums.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.transaction.annotation.Transactional;

import by.delaidelo.tests.testworks.services.warehouse.WarehouseOperationService;
import by.delaidelo.tests.testworks.utils.WarehouseOperationBuilder;

import static org.junit.jupiter.api.Assertions.*;


@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
@ComponentScan
public class TestWarehouseOperationService {

    @Autowired
    private WarehouseOperationService service;

    @Autowired
    private WarehouseOperationRepository opres;

    @Autowired
    private WarehouseRepositry warehouseRepositry;

    @Autowired
    private WarehouseItemTypeRepository itemTypeRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private InventoryItemRepository invRepo;

    /**
     * Генерирует входящую операцию вместе с необходимыми сущностями:
     * InventoryItem, Warehouse, WarehouseItemType, Item
     */
    private WarehouseOperation generateIncomingOperation() {
        InventoryItem parentInv = new InventoryItem();
        parentInv.setDocumentDate(LocalDate.now());
        parentInv.setDocumentNumber("PARENT");
        parentInv.setType(InventoryTransactionType.INCOMING);
        parentInv.setStatus(InventoryItemStatus.NEW);
        parentInv = invRepo.save(parentInv);

        Warehouse wh = warehouseRepositry.findById(1L).orElseGet(() -> {
            Warehouse x = new Warehouse();
            x.setTitle("WH1");
            x.setAddress("Addr1");
            x.setEnabled(true);
            return warehouseRepositry.save(x);
        });

        WarehouseItemType it = itemTypeRepository.findById(1L).orElseGet(() -> {
            WarehouseItemType t = new WarehouseItemType();
            t.setTitle("IT1");
            t.setGroup(WarehouseItemGroup.GOODS);
            return itemTypeRepository.save(t);
        });

        Item sample = new Item();
        sample.setInventoryItem(parentInv);
        sample.setItemType(it);
        sample.setStatus(ItemStatus.NEW);
        sample.setAmount(1L);
        sample.setPricePerPiece(BigDecimal.ONE);
        sample.setPriceTotal(BigDecimal.ONE);
        sample = itemRepository.save(sample);

        WarehouseOperation op = WarehouseOperationBuilder.builder()
                .type(WarehouseOperationType.INCOMING)
                .operationDate(LocalDate.now())
                .ownerDocumentType(OperationManagementDocumentType.WAREHOUSE_INCOMING_DOCUMENT)
                .ownerDocumentId(1L)
                .ownerDocumentInfo("info")
                .warehouse(wh)
                .itemType(it)
                .quantity(BigDecimal.valueOf(100))
                .price(BigDecimal.valueOf(100))
                .totalSum(BigDecimal.valueOf(100).multiply(BigDecimal.valueOf(100)))
                .build();

        op.setItem(sample);
        return op;
    }

    @Test
    @Transactional
    void testCreateIncoming() {
        WarehouseOperation operation = generateIncomingOperation();
        Long operationId = service.create(operation);

        assertNotNull(operationId);

        WarehouseOperation newOp = opres.findById(operationId).orElseThrow();
        assertNull(newOp.getSource());
        assertNull(newOp.getReference());
        assertNull(newOp.getRemainingQuantity());
        assertNull(newOp.getCalculatedCosts());
        assertEquals(BigDecimal.valueOf(100), newOp.getPrice());
        assertEquals(BigDecimal.valueOf(100), newOp.getQuantity());
    }

    @Test
    @Transactional
    void createAndProcess() {
        WarehouseOperation operation = generateIncomingOperation();
        Long operationId = service.create(operation);

        service.process(operationId);

        WarehouseOperation processed = opres.findById(operationId)
                .orElseThrow();

        // после process state точно изменится и должны заполняться remainingQuantity и calculatedCosts
        assertNotEquals(WarehouseOperationState.PREPARED, processed.getState());
        assertEquals(processed.getQuantity(), processed.getRemainingQuantity());
        assertEquals(processed.getCalculatedCosts(), processed.getPrice());
    }

    @Test
    @Transactional
    void testRollbackPrepared_RemovesOperation() {
        WarehouseOperation op = generateIncomingOperation();
        Long id = service.create(op);

        assertTrue(opres.existsById(id));

        service.rollback(id);

        assertFalse(opres.existsById(id));
    }

    @Test
    @Transactional
    void testRollbackNonPrepared_Throws() {
        WarehouseOperation op = generateIncomingOperation();
        Long id = service.create(op);
        service.process(id);

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> service.rollback(id)
        );

        assertTrue(ex.getMessage().contains("Cannot rollback operation in state"));
    }
}

