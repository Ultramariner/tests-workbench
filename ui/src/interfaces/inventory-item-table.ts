import {SelectListItemDto} from "./select-list-item-dto";

export interface Item {
    itemType: SelectListItemDto;
    amount: number;
    pricePerPiece: number;
    overallPrice: number;
}
