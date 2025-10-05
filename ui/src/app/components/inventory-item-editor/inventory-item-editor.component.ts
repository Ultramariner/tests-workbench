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
import {Item} from "../../../interfaces/item";
import { CommonModule, DecimalPipe } from '@angular/common';
import readXlsxFile from 'read-excel-file';
import { forkJoin, Observable} from 'rxjs';
import { map } from 'rxjs/operators';
import {InventoryTransactionType, ItemStatus, WarehouseOperationType} from "@/models/enums";
import {WarehouseOperationDto} from "../../../interfaces/warehouse-operation-dto";
import {TooltipModule} from "primeng/tooltip";

@Component({
    selector: 'app-inventory-item-editor',
    templateUrl: './inventory-item-editor.component.html',
    styleUrls: ['./inventory-item-editor.component.css'],
    imports: [
        FloatLabel,
        InputText,
        Button,
        FormsModule,
        ReactiveFormsModule,
        AutoComplete,
        DatePicker,
        EditorModule,
        CommonModule,
        DecimalPipe,
        TooltipModule
    ]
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
    transactionTypeOptions: { value: InventoryTransactionType; label: string }[] = [
        { value: InventoryTransactionType.Incoming, label: 'Приходная' }
        // { value: InventoryTransactionType.Outgoing, label: 'Отгрузочная' }
    ];
    // todo отдавать только id через hiddenInput?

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
            documentDate:   [undefined, Validators.required],
            documentNumber: [undefined, Validators.required],
            contractor:     [undefined, Validators.required],
            contract:       [undefined, Validators.required],
            warehouse:      [undefined, Validators.required],
            items:          this.fb.array([]),
            type:           [undefined, Validators.required]
        });
    }

    excelTooltipHtml = `
    <div>
      <strong>Требуемый файл</strong><br>
      Формат: <em>.xls / .xlsx</em><br>
      Структура: <em>шапка + записи</em><br>
      <strong>Колонки</strong>: Полное наименование, Количество, Цена за шт.
      <hr style="margin:6px 0;">
      <table>
        <thead>
          <tr><th>Полное наименование</th><th>Количество</th><th>Цена за шт.</th></tr>
        </thead>
        <tbody>
          <tr><td>Товар А</td><td style="text-align:right">10</td><td style="text-align:right">12.50</td></tr>
          <tr><td>Товар Б</td><td style="text-align:right">5</td><td style="text-align:right">99.00</td></tr>
        </tbody>
      </table>
    </div>
    `;

    ngOnInit() {
        const id = this.config.data.inventoryItemId;
        if (id) {
            this.inventoryItemId = id;
            this.service.findById(id).subscribe(dto => {
                dto.documentDate = new Date(dto.documentDate);
                this.formGroup.patchValue({
                    documentDate:   dto.documentDate,
                    documentNumber: dto.documentNumber,
                    contractor:     dto.contractor,
                    contract:       dto.contract,
                    warehouse:      dto.warehouse,
                    type:           dto.type
                });
                this.setItems(dto.items || []);
            });
        }
    }

    get items(): FormArray {
        return this.formGroup.get('items') as FormArray;
    }

    /**
     * Формирует группы контролов для массива позиций
     */
    private setItems(list: Item[]) {
        const groups = list.map(it =>
            this.fb.group({
                id:            [it.id ?? null],
                itemType:      [it.itemType, Validators.required],
                amount:        [it.amount, [Validators.required, Validators.min(1)]],
                pricePerPiece: [it.pricePerPiece, [Validators.required, Validators.min(0)]],
                status:        [it.status || ItemStatus.New],
                operationId:   [it.operationId || null]
            })
        );
        this.formGroup.setControl('items', this.fb.array(groups));
    }

    addItem() {
        this.items.push(
            this.fb.group({
                id:            [null],
                itemType:      [null, Validators.required],
                amount:        [0, [Validators.required, Validators.min(1)]],
                pricePerPiece: [0, [Validators.required, Validators.min(0)]],
                status:        [ItemStatus.New],
                operationId:   [null]
            })
        );
    }

    removeItem(index: number) {
        this.items.removeAt(index);
    }

    /**
     * Подтверждение строки: создание операции на складе
     */
    //todo выполнять process вместо создания
    confirmRow(index: number) {
        const row       = this.items.at(index);
        const itemType  = row.get('itemType')!.value;
        const warehouse = this.formGroup.get('warehouse')!.value;
        const amount    = row.get('amount')!.value;
        const price     = row.get('pricePerPiece')!.value;
        const itemId    = row.get('id')!.value;

        const dto: WarehouseOperationDto = {
            warehouseId:   warehouse.id,
            itemTypeId:    itemType.id,
            type:          this.formGroup.get('type')!.value === InventoryTransactionType.Incoming
                ? WarehouseOperationType.Incoming
                : WarehouseOperationType.Outgoing,
            ownerDocType:  'WAREHOUSE_INCOMING_DOCUMENT',
            ownerDocId:    this.inventoryItemId,
            ownerDocInfo:  '',
            operationDate: this.formGroup.get('documentDate')!.value.toISOString(),
            quantity:      amount,
            price:         price,
            totalSum:      amount * price,
            itemId:        itemId
        };

        this.warehouseService.createOperation(dto).subscribe({
            next: opId => {
                row.patchValue({
                    status:      ItemStatus.Confirmed,
                    operationId: opId
                });
            },
            error: err => console.error('Не удалось создать операцию:', err)
        });
    }

    /**
     * Отмена операции: rollback или просто пометка Cancelled
     */
    //todo выполнять rollback вместо удаления
    cancelRow(index: number) {
        const row  = this.items.at(index);
        const opId = row.get('operationId')!.value;

        if (opId) {
            this.warehouseService.rollbackOperation(opId).subscribe({
                next: () => {
                    row.patchValue({
                        status:      ItemStatus.Cancelled,
                        operationId: null
                    });
                },
                error: err => console.error('Не удалось отменить операцию:', err)
            });
        } else {
            row.patchValue({ status: ItemStatus.Cancelled });
        }
    }

    /**
     * Обработка загрузки Excel-файла и создание позиций
     */
    onFileSelected(evt: Event) {
        const input = evt.target as HTMLInputElement;
        const file  = input.files?.[0];
        if (!file) {
            return;
        }

        readXlsxFile(file)
            .then((rows: unknown[][]) => {
                const dataRows = rows.slice(1);
                const rawItems = dataRows.map(row => {
                    const [title, units, amount, pricePerPiece] = row;
                    return {
                        title:         String(title || '').trim(),
                        units:         String(units || '').trim(),
                        amount:        Number(amount) || 0,
                        pricePerPiece: Number(pricePerPiece) || 0
                    };
                });

                // Обогащаем rawItems, запрашивая типы товаров
                const enriched$: Observable<Item>[] = rawItems.map(raw =>
                    this.warehouseItemTypeService.findSimple(raw.title).pipe(
                        map(suggestions => {
                            const match = suggestions.find(s => s.title === raw.title);
                            if (!match) {
                                throw new Error(`Тип товара не найден: ${raw.title}`);
                            }
                            return {
                                itemType:      match,
                                amount:        raw.amount,
                                pricePerPiece: raw.pricePerPiece,
                                overallPrice:  raw.amount * raw.pricePerPiece
                            } as Item;
                        })
                    )
                );

                // Ждём завершения всех запросов и устанавливаем массив контролов
                forkJoin(enriched$).subscribe({
                    next: items => this.setItems(items),
                    error: err => console.error('Ошибка при обогащении типов товаров:', err)
                });
            })
            .catch(err => {
                console.error('Ошибка при чтении Excel:', err);
            });

        input.value = '';
    }

    // Методы автокомплита
    completeWarehouseItemTypes(event: AutoCompleteCompleteEvent) {
        this.warehouseItemTypeService.findSimple(event.query).subscribe(res => {
            this.warehouseItemTypes = res;
        });
    }

    completeContractors(event: AutoCompleteCompleteEvent) {
        this.contractorService.findSimple(event.query).subscribe(res => {
            this.contractors = res;
        });
    }

    completeContracts(event: AutoCompleteCompleteEvent) {
        this.contractService.findSimple(event.query).subscribe(res => {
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

    get typeControl(): FormControl {
        return this.formGroup.get('type') as FormControl;
    }

    //todo создавать и складские операции
    save() {
        const payload = this.formGroup.getRawValue() as InventoryItem;
        if (this.inventoryItemId) {
            this.service.update(this.inventoryItemId, payload).subscribe(() => this.ref.close(true));
        } else {
            this.service.create(payload).subscribe(() => this.ref.close(true));
        }
    }

    cancel() {
        this.ref.close(false);
    }

    protected readonly ItemStatus = ItemStatus;
}

