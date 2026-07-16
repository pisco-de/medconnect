create table chat_messages (
    id             uuid primary key default gen_random_uuid(),
    appointment_id uuid        not null references appointments (id),
    sender_id      uuid        not null references users (id),
    content        text        not null,
    created_at     timestamptz not null default now()
);
create index idx_chat_appointment on chat_messages (appointment_id);
