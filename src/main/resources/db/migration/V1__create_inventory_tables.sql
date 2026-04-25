create table users (
    id bigserial primary key,
    email varchar(255) not null unique,
    full_name varchar(255) not null,
    password_hash varchar(255) not null,
    role varchar(32) not null,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create table categories (
    id bigserial primary key,
    name varchar(255) not null unique,
    description varchar(500),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create table suppliers (
    id bigserial primary key,
    name varchar(255) not null unique,
    contact_email varchar(255) not null,
    contact_phone varchar(255) not null,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create table products (
    id bigserial primary key,
    sku varchar(255) not null unique,
    name varchar(255) not null,
    description varchar(500),
    category_id bigint not null references categories(id),
    supplier_id bigint not null references suppliers(id),
    unit_price numeric(12,2) not null,
    quantity_on_hand integer not null,
    reorder_level integer not null,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create table stock_movements (
    id bigserial primary key,
    product_id bigint not null references products(id),
    movement_type varchar(32) not null,
    quantity integer not null,
    resulting_quantity integer not null,
    reason varchar(500),
    performed_by_id bigint not null references users(id),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create table auth_tokens (
    id bigserial primary key,
    user_id bigint not null references users(id) on delete cascade,
    token_hash varchar(64) not null unique,
    expires_at timestamptz not null,
    revoked boolean not null default false,
    created_at timestamptz not null default now(),
    last_used_at timestamptz
);

create table idempotency_records (
    id bigserial primary key,
    actor varchar(255) not null,
    idempotency_key varchar(255) not null,
    http_method varchar(16) not null,
    request_path varchar(255) not null,
    request_hash varchar(64) not null,
    response_status integer not null,
    response_body text,
    content_type varchar(255),
    created_at timestamptz not null default now(),
    unique (actor, idempotency_key, http_method, request_path)
);

create index idx_products_reorder on products (quantity_on_hand, reorder_level);
create index idx_stock_movements_product on stock_movements (product_id, created_at desc);
