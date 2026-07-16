create extension if not exists "pgcrypto";

create table users (
    id         uuid primary key default gen_random_uuid(),
    email      varchar(255) not null unique,
    password   varchar(255) not null,
    full_name  varchar(255) not null,
    role       varchar(20)  not null default 'PATIENT',
    enabled    boolean      not null default true,
    created_at timestamptz  not null default now()
);

create table doctor_profiles (
    id         uuid primary key default gen_random_uuid(),
    doctor_id  uuid         not null unique references users (id),
    specialty  varchar(255) not null,
    bio        text,
    created_at timestamptz  not null default now()
);

create table availability_slots (
    id         uuid primary key default gen_random_uuid(),
    doctor_id  uuid        not null references users (id),
    start_time timestamptz not null,
    end_time   timestamptz not null,
    status     varchar(20) not null default 'OPEN',
    version    bigint      not null default 0,
    created_at timestamptz not null default now()
);
create index idx_slots_doctor on availability_slots (doctor_id);
create index idx_slots_doctor_status on availability_slots (doctor_id, status);

create table appointments (
    id          uuid primary key default gen_random_uuid(),
    slot_id     uuid        not null references availability_slots (id),
    doctor_id   uuid        not null references users (id),
    patient_id  uuid        not null references users (id),
    status      varchar(20) not null default 'BOOKED',
    reason      text,
    start_time  timestamptz not null,
    end_time    timestamptz not null,
    created_at  timestamptz not null default now()
);
create index idx_appt_patient on appointments (patient_id);
create index idx_appt_doctor on appointments (doctor_id);
