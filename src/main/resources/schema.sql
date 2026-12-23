create table if not exists links
(
    id          serial primary key,
    link        varchar,
    title       varchar,
    description varchar
);
-- jadval oldindan bor bo'lsa, fayl ustunlarini qo'shadi
alter table links add column if not exists file_name varchar;
alter table links add column if not exists original_name varchar;
