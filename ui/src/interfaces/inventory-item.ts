import { BaseDto }              from './base-dto';
import { SelectListItemDto }    from './select-list-item-dto';
import { Item }             from './inventory-item-table';
import {InventoryItemStatus, InventoryTransactionType} from "@/models/enums";

export interface InventoryItem extends BaseDto {
    documentDate: Date;
    documentNumber: number;
    contractor: SelectListItemDto;
    contract: SelectListItemDto;
    warehouse: SelectListItemDto;
    items: Item[];
    type: InventoryTransactionType;
    status: InventoryItemStatus;
}
