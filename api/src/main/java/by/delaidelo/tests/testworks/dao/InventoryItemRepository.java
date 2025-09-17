package by.delaidelo.tests.testworks.dao;

import by.delaidelo.tests.testworks.domain.InventoryItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {

    Page<InventoryItem> findAll(Pageable pageable);

    Page<InventoryItem>
    findByContractorId(Long contractorId, Pageable pageable);

    Page<InventoryItem>
    findByDocumentNumberContainingIgnoreCase(String documentNumber, Pageable pageable);

    Page<InventoryItem>
    findByContractorIdAndDocumentNumberContainingIgnoreCase(
            Long contractorId, String documentNumber, Pageable pageable);

    Page<InventoryItem> findAllByContractor_TitleContainingIgnoreCase(String name,
                                                                      Pageable pageable);
}
