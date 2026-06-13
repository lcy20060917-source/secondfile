insert or ignore into sys_role (id, role_code, role_name) values (1, 'ADMIN', '管理员');
insert or ignore into sys_role (id, role_code, role_name) values (2, 'OPERATOR', '操作员');
insert or ignore into sys_role (id, role_code, role_name) values (3, 'VIEWER', '只读用户');

insert or ignore into sys_user (id, username, password, status) values (1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'ACTIVE');

insert or ignore into sys_user_role (id, user_id, role_id) values (1, 1, 1);
