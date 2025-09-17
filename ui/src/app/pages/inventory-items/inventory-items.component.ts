import { Component, OnInit } from '@angular/core';
import { DialogService } from 'primeng/dynamicdialog';
import { InventoryItemService } from '../service/inventory-item.service';
import { InventoryItem } from 'src/interfaces/inventory-item';
import { InventoryItemEditorComponent } from '@/components/inventory-item-editor/inventory-item-editor.component';
import { TableLazyLoadEvent, TableModule } from 'primeng/table';
import { Button } from "primeng/button";
import { FormsModule } from '@angular/forms';
import { InputText } from "primeng/inputtext";
import { AutoCompleteCompleteEvent, AutoCompleteModule } from 'primeng/autocomplete';
import { SelectListItemDto } from 'src/interfaces/select-list-item-dto';
import { ContractorService } from '../service/contractor.service';
import { StyleClass } from "primeng/styleclass";

@Component({
    selector: 'app-inventory-items',
    templateUrl: './inventory-items.component.html',
    styleUrls: ['./inventory-items.component.css'],
    providers: [DialogService],
    imports: [Button, TableModule, FormsModule, InputText, AutoCompleteModule]
})
export class InventoryItemsComponent {
    data!: InventoryItem[];
    totalRows!: number;
    query = '';
    first = 0;
    pageSize = 10;
    contractor: SelectListItemDto|undefined;
    contractors!: SelectListItemDto[];
    constructor(
        private inventoryItemService: InventoryItemService,
        private dialogService: DialogService,
        private contractorService: ContractorService
    ) {}

    loadData(event: TableLazyLoadEvent) {
        if (event.first !== undefined) {
            this.first = event.first;
        }
        if (event.rows != null && event.rows !== 0) {
            this.pageSize = event.rows;
        }
        const pageNumber = this.first / this.pageSize;
        this.inventoryItemService.find(this.query, this.contractor?.id, pageNumber, this.pageSize).subscribe((res) => {
            this.data = res.content;
            this.totalRows = res.page.totalElements;
            if (event.forceUpdate) event.forceUpdate();
        });
    }

    onFilterChange() {
        this.first = 0;
        this.loadData({ first: 0, rows: this.pageSize });
    }

    edit(inventoryItemId?: number) {
        this.dialogService
            .open(InventoryItemEditorComponent, {
                width: '50vw',
                modal: true,
                breakpoints: {
                    '960px': '75vw',
                    '640px': '90vw'
                },
                data: {
                    inventoryItemId  // ✅ передаём именно тот ключ, который ждёт редактор
                },
            })
            .onClose.subscribe(updated => {
            if (updated) {
                this.loadData({});
            }
        });
    }

    delete(id: number) {
        this.inventoryItemService.delete(id).subscribe(() => {
            this.loadData({});
        });
    }

    completeContractors(event: AutoCompleteCompleteEvent) {
        this.contractorService.findSimple(event.query).subscribe(res=>{
            this.contractors = res;
        });
    }

    clearSelection() {
        this.contractor = undefined;
        this.loadData({});
    }
}
