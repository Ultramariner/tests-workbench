import {SelectListItemDto} from "./select-list-item-dto";

export interface Item {
    inventoryItem: SelectListItemDto;
    amount: number;
    pricePerPiece: number;
    overallPrice: number;
}
