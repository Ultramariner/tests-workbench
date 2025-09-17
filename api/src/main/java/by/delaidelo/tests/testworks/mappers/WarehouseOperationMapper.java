package by.delaidelo.tests.testworks.mappers;

import by.delaidelo.tests.testworks.domain.WarehouseOperation;
import by.delaidelo.tests.testworks.dto.WarehouseOperationDto;
import by.delaidelo.tests.testworks.enums.OperationManagementDocumentType;
import by.delaidelo.tests.testworks.enums.WarehouseOperationType;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = {
                WarehouseEntityMapper.class,
                WarehouseItemTypeEntityMapper.class
        },
        imports = {
                WarehouseOperationType.class,
                OperationManagementDocumentType.class
        }
)
public interface WarehouseOperationMapper {

    @Mapping(target = "warehouse", source = "warehouseId")
    @Mapping(target = "itemType", source = "itemTypeId")
    @Mapping(
            target = "type",
            expression = "java(WarehouseOperationType.valueOf(dto.type))"
    )
    @Mapping(
            target = "ownerDocType",
            expression = "java(OperationManagementDocumentType.valueOf(dto.ownerDocType))"
    )
    @Mapping(target = "ownerDocId", source = "ownerDocId")
    @Mapping(target = "ownerDocInfo", source = "ownerDocInfo")
    @Mapping(target = "operationDate", source = "operationDate")
    @Mapping(target = "quantity", source = "quantity")
    @Mapping(target = "price", source = "price")
    @Mapping(target = "totalSum", source = "totalSum")
    WarehouseOperation toEntity(WarehouseOperationDto dto);

    @Mapping(target = "warehouseId", source = "warehouse.id")
    @Mapping(target = "itemTypeId", source = "itemType.id")
    WarehouseOperationDto toDto(WarehouseOperation entity);
}

