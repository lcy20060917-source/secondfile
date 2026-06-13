insert ignore into sys_role(role_code, role_name) values ('ADMIN', '管理员');
insert ignore into sys_role(role_code, role_name) values ('OPERATOR', '操作员');
insert ignore into sys_role(role_code, role_name) values ('VIEWER', '只读用户');

insert ignore into sys_user(username, password, status) values ('admin', '$2a$10$J2N6UqZ9w5m4R4v5yb8hAOmV3lL4f8YI7gG8w8WwLsD4vFKtB6l0G', 'ACTIVE');
insert ignore into sys_user(username, password, status) values ('viewer', '$2a$10$J2N6UqZ9w5m4R4v5yb8hAOmV3lL4f8YI7gG8w8WwLsD4vFKtB6l0G', 'ACTIVE');

insert ignore into sys_user_role(user_id, role_id) values (1, 1);
insert ignore into sys_user_role(user_id, role_id) values (2, 3);

insert ignore into drone(drone_code, model, usage_scenario, payload_kg, endurance_minutes, ai_attributes_json, ai_source, ai_generated_at, status)
values ('DR-1001', 'Mavic-X', '巡检', 2.50, 45, '{"flightRange":"STANDARD"}', 'INIT_DATA', now(), 'ACTIVE');
