import { ContractService } from '@/pages/service/contract.service';
import { ContractorService } from '@/pages/service/contractor.service';
import { WarehouseService } from '@/pages/service/warehouse.service';
import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators, FormsModule, ReactiveFormsModule } from '@angular/forms';
import { AutoCompleteCompleteEvent, AutoComplete } from 'primeng/autocomplete';
import { DynamicDialogConfig, DynamicDialogRef } from 'primeng/dynamicdialog';
import { SelectListItemDto } from 'src/interfaces/select-list-item-dto';
import { FloatLabel } from "primeng/floatlabel";
import { InputText } from "primeng/inputtext";
import { Button } from "primeng/button";
import { DatePicker } from "primeng/datepicker";
import { EditorModule } from 'primeng/editor';
import {InventoryItemService} from "@/pages/service/inventory-item.service";
import {InventoryItem} from "../../../interfaces/inventory-item";
@Component({
    selector: 'app-inventory-item-editor',
    templateUrl: './inventory-item-editor.component.html',
    styleUrls: ['./inventory-item-editor.component.css'],
    imports: [FloatLabel, InputText, Button, FormsModule, ReactiveFormsModule, AutoComplete, DatePicker, EditorModule]
})
export class InventoryItemEditorComponent implements OnInit {
    inventoryItemId!: number;
    formGroup: FormGroup;
    contractors!: SelectListItemDto[];
    contracts!: SelectListItemDto[];
    warehouses!: SelectListItemDto[];
//todo отдавать только id через hiddenInput?

    constructor(
        private config: DynamicDialogConfig,
        private ref: DynamicDialogRef,
        private service: InventoryItemService,
        private contractorService: ContractorService,
        private contractService: ContractService,
        private warehouseService: WarehouseService,
        private fb: FormBuilder
    ) {
        this.formGroup = fb.group({
            documentDate: [undefined, Validators.required],
            documentNumber: [undefined, Validators.required],
            contractor: [undefined, Validators.required],
            contract: [undefined, Validators.required],
            warehouse: [undefined, Validators.required],
            //todo заменить description
            description: [undefined]
        });
    }

    ngOnInit() {
        this.inventoryItemId = this.config.data.inventoryItemId;
        if(this.inventoryItemId) {
            this.service.findById(this.inventoryItemId).subscribe(c=>{
                this.formGroup.patchValue(c);
            });
        }
    }

    save() {
        const c = this.formGroup.value as InventoryItem;
        if (this.inventoryItemId) {
            this.service.update(this.inventoryItemId, c).subscribe(()=>{
                this.ref.close(true);
            });
        } else {
            this.service.create(c).subscribe(()=>{
                this.ref.close(true);
            });
        }
    }

    cancel() {
        this.ref.close(false);
    }

    completeContractors(event: AutoCompleteCompleteEvent) {
        this.contractorService.findSimple(event.query).subscribe(res=>{
            this.contractors = res;
        });
    }

    completeContracts(event: AutoCompleteCompleteEvent) {
        this.contractService.findSimple(event.query).subscribe(res=>{
            this.contracts = res;
        });
    }

    completeWarehouses(event: AutoCompleteCompleteEvent) {
        this.warehouseService.findSimple(event.query).subscribe(res => {
            this.warehouses = res;
        });
    }

    clearSelection() {
        this.formGroup.controls["contractor"].setValue(undefined);
        this.formGroup.controls["contractNumber"].setValue(undefined);
        this.formGroup.controls["warehouse"].setValue(undefined);
    }
}
