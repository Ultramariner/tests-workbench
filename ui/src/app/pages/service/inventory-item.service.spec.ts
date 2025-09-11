/* tslint:disable:no-unused-variable */

import { TestBed, async, inject } from '@angular/core/testing';
import { InventoryItemService } from './inventory-item.service';

describe('Service: Contract', () => {
    beforeEach(() => {
        TestBed.configureTestingModule({
            providers: [InventoryItemService]
        });
    });

    it('should ...', inject([InventoryItemService], (service: InventoryItemService) => {
        expect(service).toBeTruthy();
    }));
});
