create table app_user (
    id bigserial primary key,
    created_at timestamp not null,
    updated_at timestamp not null,
    name varchar(255) not null,
    username varchar(100) not null unique,
    password varchar(255) not null,
    role varchar(20) not null,
    blocked boolean not null default false,
    deleted_at timestamp null
);

create table author (
    id bigserial primary key,
    created_at timestamp not null,
    updated_at timestamp not null,
    name varchar(255) not null unique
);

create table category (
    id bigserial primary key,
    created_at timestamp not null,
    updated_at timestamp not null,
    name varchar(255) not null unique
);

create table book (
    id bigserial primary key,
    created_at timestamp not null,
    updated_at timestamp not null,
    title varchar(255) not null,
    category_id bigint references category(id),
    deleted_at timestamp null
);


create table book_author (
    book_id bigint not null references book(id),
    author_id bigint not null references author(id),
    primary key (book_id, author_id)
);

create table book_copy (
    id bigserial primary key,
    created_at timestamp not null,
    updated_at timestamp not null,
    book_id bigint not null references book(id),
    barcode varchar(255) not null unique,
    status varchar(20) not null,
    reserved_by_user_id bigint null references app_user(id)
);

create table borrow (
    id bigserial primary key,
    created_at timestamp not null,
    updated_at timestamp not null,
    user_id bigint not null references app_user(id),
    book_copy_id bigint not null references book_copy(id),
    borrowed_at date not null,
    due_date date not null,
    returned_at date null,
    penalty_amount numeric(10, 2) not null default 0
);

create table reservation (
    id bigserial primary key,
    created_at timestamp not null,
    updated_at timestamp not null,
    user_id bigint not null references app_user(id),
    book_id bigint not null references book(id),
    status varchar(30) not null
);

create index idx_book_copy_book_status on book_copy(book_id, status);
create index idx_borrow_active on borrow(book_copy_id, returned_at);
create index idx_reservation_book_status_created on reservation(book_id, status, created_at);