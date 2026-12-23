create table case_file (
    case_id           varchar(39)   primary key,           -- RC-{UUID}, RSD tr.14
    customer_name     varchar(200)  not null,
    customer_type     varchar(20)   not null,
    cif               varchar(20)   not null,
    debt_type         varchar(20)   not null,
    loan_count        integer       not null check (loan_count > 0),
    recovery_stage    varchar(40)   not null,
    priority          varchar(10)   not null,
    phone             varchar(20),
    officer_username  varchar(100),                        -- null: chưa giao cán bộ
    officer_name      varchar(200),
    unit_code         varchar(20)   not null,
    total_outstanding numeric(18,0) not null,
    overdue_principal numeric(18,0) not null,
    max_dpd           integer       not null,
    last_contact_at   timestamptz,
    row_version       bigint        not null default 0
);

create index idx_case_file_officer on case_file (officer_username);
create index idx_case_file_unit on case_file (unit_code);

create table contact (
    contact_id    uuid          primary key,
    case_id       varchar(39)   not null references case_file (case_id),
    contact_type  varchar(20)   not null,
    result        varchar(20)   not null,
    phone         text,
    content       varchar(4000) not null,
    follow_up_at  timestamptz,
    review_status varchar(20)   not null,
    recorded_by   varchar(100)  not null,
    recorded_at   timestamptz   not null
);

create index idx_contact_case on contact (case_id, recorded_at desc);
