package by.delaidelo.tests.testworks.domain;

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

    @ManyToOne
    @JoinColumn(name = "contractor_id")
    private Contractor contractor;

    @ManyToOne
    @JoinColumn(name = "contract_id")
    private Contract contract;

    @ManyToOne
    @JoinColumn(name = "warehouse_id")
    private Warehouse warehouse;

    @OneToMany(mappedBy = "inventoryItem",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<Item> items;
}
