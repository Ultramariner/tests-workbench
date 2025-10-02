package by.delaidelo.tests.testworks.domain;

import by.delaidelo.tests.testworks.enums.ItemStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "items")
@Getter
@Setter
public class Item extends AbstractEntity {

    /**
     * Ссылка на родительскую ведомость
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "inventory_item_id",
            nullable = false
    )
    private InventoryItem inventoryItem;

    @ManyToOne
    @JoinColumn(name = "item_type_id")
    private WarehouseItemType itemType;

    @Column
    private Long amount;

    @Column
    private BigDecimal pricePerPiece;

    @Column
    private BigDecimal priceTotal;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ItemStatus status;

    /**
     * Операция на складе, связанная с данной позицией.
     * One-to-one, каскадное удаление при удалении Item
     */
    @OneToOne(
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY,
            optional = true
    )
    @JoinColumn(
            name = "warehouse_operation_id",
            unique = true,
            updatable = true,
            nullable = true
    )
    private WarehouseOperation warehouseOperation;
}

