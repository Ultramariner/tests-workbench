package by.delaidelo.tests.testworks.dto;

import by.delaidelo.tests.testworks.enums.InventoryItemStatus;
import by.delaidelo.tests.testworks.enums.InventoryTransactionType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class InventoryItemDto {

    private Long id;
    private LocalDate documentDate;
    @Size(max = 10)
    private String documentNumber;
    @NotNull
    @Valid
    private SelectListItemDto contractor;;
    @NotNull
    @Valid
    private SelectListItemDto contract;
    @NotNull
    @Valid
    private SelectListItemDto warehouse;;
    private List<ItemDto> items;
    private InventoryTransactionType type;
    private InventoryItemStatus status;
}
