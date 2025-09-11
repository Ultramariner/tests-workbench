import { BaseDto }              from './base-dto';
import { SelectListItemDto }    from './select-list-item-dto';
import { Item }             from './inventory-item-table';

export interface InventoryItem extends BaseDto {
    inventoryDate: Date;
    inventoryNumber: number;
    contractor: SelectListItemDto;
    contract: SelectListItemDto;
    storage: SelectListItemDto;
    itemTable: Item[];
}
