import { WarehouseOperationType } from '@/models/enums';

export interface WarehouseOperationDto {
    warehouseId: number;
    itemTypeId:   number;
    type:         WarehouseOperationType;
    ownerDocType: string;
    ownerDocId:   number;
    ownerDocInfo: string;
    operationDate: string;
    quantity:     number;
    price:        number;
    totalSum:     number;
    itemId:       number;
}
