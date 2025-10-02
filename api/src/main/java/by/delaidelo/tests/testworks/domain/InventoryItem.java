package by.delaidelo.tests.testworks.domain;

import by.delaidelo.tests.testworks.enums.InventoryItemStatus;
import by.delaidelo.tests.testworks.enums.InventoryTransactionType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "inventory_items")
@Getter
@Setter
public class InventoryItem extends AbstractEntity {

    @Column
    private LocalDate documentDate;

    @Column(length = 10)
    private String documentNumber;

    //todo not null
    @ManyToOne
    @JoinColumn(name = "contractor_id")
    private Contractor contractor;

    @ManyToOne
    @JoinColumn(name = "contract_id")
    private Contract contract;

    @ManyToOne
    @JoinColumn(name = "warehouse_id")
    private Warehouse warehouse;

    /**
     * Позиции ведомости:
     * каскадное сохранение/удаление, orphanRemoval удаляет связи без parent
     */
    @OneToMany(
            mappedBy = "inventoryItem",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<Item> items;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private InventoryTransactionType type;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private InventoryItemStatus status;
}

