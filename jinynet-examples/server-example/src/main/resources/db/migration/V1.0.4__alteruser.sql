-- 增加身份证
alter table "user" add column if not exists id_card varchar(255);