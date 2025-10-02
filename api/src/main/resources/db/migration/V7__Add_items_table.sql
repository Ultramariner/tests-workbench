create table items(
                                         id bigserial primary key not null,
                                         version bigint,
                                         inventory_item_id bigint not null references inventory_items,
                                         item_type_id bigint not null references warehouse_item_types,
                                         amount bigint,
                                         price_per_piece numeric(18,2),
                                         price_total numeric(18,2),
                                         status varchar(255),
                                         warehouse_operation_id bigint references warehouse_operations
);