package by.delaidelo.tests.testworks.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class WarehouseOperationDto {

    public Long itemId;
    public Long warehouseId;
    public Long itemTypeId;
    public String type;          // "INCOMING"/"OUTGOING"
    public String ownerDocType;  // "WAREHOUSE_INCOMING_DOCUMENT"
    public Long ownerDocId;
    public String ownerDocInfo;
    public LocalDate operationDate;
    public BigDecimal quantity;
    public BigDecimal price;
    public BigDecimal totalSum;
}
