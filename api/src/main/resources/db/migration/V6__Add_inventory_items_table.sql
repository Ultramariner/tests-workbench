create table inventory_items(
                          id bigserial primary key not null,
                          version bigint,
                          document_date date,
                          document_number varchar(255),
                          contractor_id bigint references contractors,
                          contract_id bigint references contracts,
                          warehouse_id bigint references warehouses,
                          type varchar(255),
                          status varchar(255)
);