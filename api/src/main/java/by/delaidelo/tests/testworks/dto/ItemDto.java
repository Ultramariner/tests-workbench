package by.delaidelo.tests.testworks.dto;

import by.delaidelo.tests.testworks.domain.WarehouseItemType;
import by.delaidelo.tests.testworks.enums.ItemStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ItemDto {
    private Long id;
    @NotNull
    private SelectListItemDto itemType;
    private Long amount;
    private BigDecimal pricePerPiece;
    private BigDecimal priceTotal;
    private ItemStatus status;
    private Long operationId;
}
