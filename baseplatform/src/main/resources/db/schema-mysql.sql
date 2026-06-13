create table if not exists sys_user (
    id bigint primary key auto_increment,
    username varchar(64) not null unique,
    password varchar(128) not null,
    status varchar(16) not null,
    created_at datetime default current_timestamp
) engine=InnoDB default charset=utf8mb4;

create table if not exists sys_role (
    id bigint primary key auto_increment,
    role_code varchar(32) not null unique,
    role_name varchar(64) not null
) engine=InnoDB default charset=utf8mb4;

create table if not exists sys_user_role (
    id bigint primary key auto_increment,
    user_id bigint not null,
    role_id bigint not null
) engine=InnoDB default charset=utf8mb4;

create table if not exists drone (
    id bigint primary key auto_increment,
    drone_code varchar(64) not null unique,
    model varchar(100) not null,
    usage_scenario varchar(100) not null,
    payload_kg decimal(10,2) not null,
    endurance_minutes int not null,
    ai_attributes_json text,
    ai_source varchar(64),
    ai_generated_at datetime,
    status varchar(16) not null,
    created_at datetime default current_timestamp,
    updated_at datetime default current_timestamp on update current_timestamp
) engine=InnoDB default charset=utf8mb4;

create table if not exists operation_log (
    id bigint primary key auto_increment,
    operator varchar(64) not null,
    operation_type varchar(32) not null,
    entity_type varchar(32) not null,
    entity_id varchar(64) not null,
    summary varchar(500),
    created_at datetime default current_timestamp
) engine=InnoDB default charset=utf8mb4;

create table if not exists ai_generation_log (
    id bigint primary key auto_increment,
    source varchar(64) not null,
    input_payload text not null,
    output_payload text,
    status varchar(16) not null,
    error_message varchar(500),
    created_at datetime default current_timestamp
) engine=InnoDB default charset=utf8mb4;
