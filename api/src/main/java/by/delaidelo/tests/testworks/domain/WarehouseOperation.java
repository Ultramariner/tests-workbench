package by.delaidelo.tests.testworks.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

import by.delaidelo.tests.testworks.enums.OperationManagementDocumentType;
import by.delaidelo.tests.testworks.enums.WarehouseOperationState;
import by.delaidelo.tests.testworks.enums.WarehouseOperationType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "warehouse_operations")
@Getter
@Setter
public class WarehouseOperation extends AbstractEntity {

    /**
     * Склад, по которому совершается операция
     */
    @ManyToOne
    @JoinColumn(
            name = "warehouse_id",
            nullable = false,
            updatable = false
    )
    private Warehouse warehouse;

    /**
     * Вид ТМЦ, с которым совершается операция
     */
    @ManyToOne
    @JoinColumn(
            name = "item_type_id",
            nullable = false,
            updatable = false
    )
    private WarehouseItemType itemType;

    /**
     * Вид операции: входящая или исходящая
     */
    @Enumerated(EnumType.STRING)
    @Column(
            name = "operation_type",
            nullable = false,
            updatable = false
    )
    private WarehouseOperationType type;

    /**
     * Статус операции (PREPARED, CONFIRMED и т.д.).
     * При создании всегда PREPARED.
     */
    @Enumerated(EnumType.STRING)
    @Column(
            name = "operation_state",
            nullable = false
    )
    private WarehouseOperationState state = WarehouseOperationState.PREPARED;

    /**
     * Тип документа, создавшего операцию
     */
    @Column(
            name = "owner_doc_type",
            nullable = false,
            updatable = false
    )
    @Enumerated(EnumType.STRING)
    private OperationManagementDocumentType ownerDocType;

    /**
     * Идентификатор документа, создавшего операцию
     */
    @Column(
            name = "owner_doc_id",
            nullable = false,
            updatable = false
    )
    private long ownerDocId;

    /**
     * Дополнительная информация документа
     */
    @Column(
            name = "owner_doc_info",
            updatable = false
    )
    private String ownerDocInfo;

    /**
     * Дата операции
     */
    @Column(
            name = "operation_date",
            nullable = false,
            updatable = false
    )
    private LocalDate operationDate;

    /**
     * Количество единиц ТМЦ
     */
    @Column(
            nullable = false,
            updatable = false
    )
    private BigDecimal quantity = BigDecimal.ZERO;

    /**
     * Цена за единицу по документу
     */
    @Column(
            nullable = false,
            updatable = false
    )
    private BigDecimal price = BigDecimal.ZERO;

    /**
     * Общая стоимость операции
     */
    @Column(
            nullable = false,
            updatable = false
    )
    private BigDecimal totalSum = BigDecimal.ZERO;

    /**
     * Для исходящих операций: ссылка на исходную операцию
     */
    @ManyToOne
    @JoinColumn(
            name = "source_op_id",
            updatable = false
    )
    private WarehouseOperation source;

    /**
     * Для списания/распределения: ссылка на операцию-источник
     */
    @ManyToOne
    @JoinColumn(
            name = "reference_op_id",
            updatable = false
    )
    private WarehouseOperation reference;

    /**
     * Оставшееся количество после частичного распределения
     */
    @Column(name = "remaining_quantity")
    private BigDecimal remainingQuantity;

    /**
     * Себестоимость единицы ТМЦ (рассчитывается для распределения затрат)
     */
    @Column(name = "calculated_costs")
    private BigDecimal calculatedCosts;

    /**
     * Привязка к записи в таблице items:
     * один-к-одному, уникальный, только при создании
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "item_id",
            nullable = false,
            unique = true,
            updatable = false
    )
    private Item item;
}
