import {SelectListItemDto} from "./select-list-item-dto";
import {ItemStatus} from "@/models/enums";

export interface Item {
    itemType: SelectListItemDto;
    amount: number;
    pricePerPiece: number;
    overallPrice: number;
    status: ItemStatus;
}
