create table contracts (
                           id bigserial primary key not null,
                           version bigint,
                           contract_date date not null,
                           contract_number varchar(255) not null,
                           contractor_id bigint not null references contractors,
                           description text
);

INSERT INTO contracts(version, contractor_id, contract_date, contract_number, description) VALUES (0, 1, '2025-09-01', '13579', 'description');
