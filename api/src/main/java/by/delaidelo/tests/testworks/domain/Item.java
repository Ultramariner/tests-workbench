package by.delaidelo.tests.testworks.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "items")
@Getter
@Setter
public class Item extends AbstractEntity {

    @ManyToOne
    @JoinColumn(name = "item_type_id")
    private WarehouseItemType itemType;

    @Column
    private Long amount;

    @Column
    private BigDecimal pricePerPiece;

    @Column
    private BigDecimal priceTotal;
}
