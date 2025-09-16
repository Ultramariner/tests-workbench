package by.delaidelo.tests.testworks.dao;

import by.delaidelo.tests.testworks.domain.Item;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemRepository extends JpaRepository<Item, Long> {
}
