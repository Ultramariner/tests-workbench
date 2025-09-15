import { ContractService } from '@/pages/service/contract.service';
import { ContractorService } from '@/pages/service/contractor.service';
import { WarehouseService } from '@/pages/service/warehouse.service';
import {Component, ElementRef, OnInit, ViewChild} from '@angular/core';
import {
    FormBuilder,
    FormGroup,
    Validators,
    FormsModule,
    ReactiveFormsModule,
    FormArray,
    FormControl
} from '@angular/forms';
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
import {WarehouseItemTypeService} from "@/pages/service/warehouse-item-type.service";
import {Item} from "../../../interfaces/inventory-item-table";
import { CommonModule, DecimalPipe } from '@angular/common';
import readXlsxFile from 'read-excel-file';
import { forkJoin, Observable} from 'rxjs';
import { map } from 'rxjs/operators';
import {InventoryTransactionType, ItemStatus} from "@/models/enums";

@Component({
    selector: 'app-inventory-item-editor',
    templateUrl: './inventory-item-editor.component.html',
    styleUrls: ['./inventory-item-editor.component.css'],
    imports: [FloatLabel, InputText, Button, FormsModule, ReactiveFormsModule, AutoComplete, DatePicker, EditorModule,
        CommonModule, DecimalPipe]
})
export class InventoryItemEditorComponent implements OnInit {
    @ViewChild('fileInput', { static: true })
    fileInput!: ElementRef<HTMLInputElement>;
    inventoryItemId!: number;
    formGroup: FormGroup;
    contractors!: SelectListItemDto[];
    contracts!: SelectListItemDto[];
    warehouses!: SelectListItemDto[];
    warehouseItemTypes: SelectListItemDto[] = [];
    private originalItems: Item[] = [];
    InventoryTransactionType = InventoryTransactionType;
    transactionTypeOptions: { value: InventoryTransactionType; label: string }[] = [
        { value: InventoryTransactionType.Incoming, label: 'Приходная' },
        { value: InventoryTransactionType.Outgoing, label: 'Отгрузочная' }
    ];
//todo отдавать только id через hiddenInput?

    constructor(
        private config: DynamicDialogConfig,
        private ref: DynamicDialogRef,
        private service: InventoryItemService,
        private warehouseItemTypeService: WarehouseItemTypeService,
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
            items: this.fb.array([]),
            type: [undefined, Validators.required]
        });
    }

    ngOnInit() {
        const id = this.config.data.inventoryItemId;
        if (id) {
            this.inventoryItemId = id;
            this.service.findById(id).subscribe(dto => {
                dto.documentDate = new Date(dto.documentDate);
                this.formGroup.patchValue({
                    documentDate: dto.documentDate,
                    documentNumber: dto.documentNumber,
                    contractor: dto.contractor,
                    contract: dto.contract,
                    warehouse: dto.warehouse,
                    type: dto.type
                });
                this.setItems(dto.items || []);
            });
        }
    }

    get items(): FormArray {
        return this.formGroup.get('items') as FormArray;
    }

    private setItems(list: Item[]) {
        const groups = list.map(it =>
            this.fb.group({
                itemType: [it.itemType, Validators.required],
                amount: [it.amount, [Validators.required, Validators.min(1)]],
                pricePerPiece: [it.pricePerPiece, [Validators.required, Validators.min(0)]],
                status:        [it.status || ItemStatus.New]
            })
        );
        this.formGroup.setControl('items', this.fb.array(groups));
    }

    addItem() {
        this.items.push(
            this.fb.group({
                itemType: [null, Validators.required],
                amount: [0, [Validators.required, Validators.min(1)]],
                pricePerPiece: [0, [Validators.required, Validators.min(0)]],
                status:        [ItemStatus.New]
            })
        );
    }

    removeItem(index: number) {
        this.items.removeAt(index);
    }

    confirmRow(index: number) {
        this.items.at(index).patchValue({ status: ItemStatus.Confirmed });
    }

    cancelRow(index: number) {
        this.items.at(index).patchValue({ status: ItemStatus.Cancelled });
    }

    onFileSelected(evt: Event) {
        const input = evt.target as HTMLInputElement;
        const file = input.files?.[0];
        if (!file) {
            return;
        }

        readXlsxFile(file).then((rows: unknown[][]) => {
            const dataRows = rows.slice(1);
            const rawItems = dataRows.map(row => {
                const [title, units, amount, pricePerPiece] = row;
                return {
                    title:    String(title || '').trim(),
                    units:    String(units || '').trim(),
                    amount:   Number(amount) || 0,
                    pricePerPiece: Number(pricePerPiece) || 0
                };
            });
            const enriched$: Observable<Item>[] = rawItems.map(raw => {
                return this.warehouseItemTypeService
                    .findSimple(raw.title)
                    .pipe(
                        map(suggestions => {
                            const match = suggestions.find(s => s.title === raw.title);
                            if (!match) {
                                throw new Error(`Тип товара не найден: ${raw.title}`);
                            }
                            return {
                                itemType:    match,
                                amount:      raw.amount,
                                pricePerPiece: raw.pricePerPiece,
                                overallPrice: raw.amount * raw.pricePerPiece
                            } as Item;
                        })
                    );
            });

            forkJoin(enriched$).subscribe({
                next: (items: Item[]) => {
                    this.setItems(items);
                },
                error: err => {
                    console.error('Ошибка при обогащении типов товаров:', err);
                }
            });
        }).catch(err => {
            console.error('Ошибка при чтении Excel:', err);
        });
        input.value = '';
    }

    completeWarehouseItemTypes(event: AutoCompleteCompleteEvent) {
        this.warehouseItemTypeService
            .findSimple(event.query)
            .subscribe(res => {
                this.warehouseItemTypes = res;
            });
    }

    get typeControl(): FormControl {
        return this.formGroup.get('type') as FormControl;
    }

    save() {
        const payload = this.formGroup.getRawValue() as InventoryItem;
        if (this.inventoryItemId) {
            this.service.update(this.inventoryItemId, payload)
                .subscribe(() => this.ref.close(true));
        } else {
            this.service.create(payload)
                .subscribe(() => this.ref.close(true));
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
