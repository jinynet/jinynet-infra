create table if not exists "user" (
    id serial primary key,
    username varchar(255) not null unique,
    password varchar(255) not null,
    email varchar(255) not null unique,
    role varchar(255) not null default 'user',
    created_at timestamp not null default current_timestamp,
    updated_at timestamp not null default current_timestamp
);

comment on table "user" is '用户表';
comment on column "user".id is '用户ID';
comment on column "user".username is '用户名';
comment on column "user".password is '密码';
comment on column "user".email is '邮箱';
comment on column "user".role is '角色';
comment on column "user".created_at is '创建时间';
comment on column "user".updated_at is '更新时间';
