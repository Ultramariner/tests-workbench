package by.delaidelo.tests.testworks.dto;

import by.delaidelo.tests.testworks.domain.WarehouseItemType;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ItemDto {

    private WarehouseItemType itemType;
    private Long amount;
    private BigDecimal pricePerPiece;
    private BigDecimal priceTotal;
}
