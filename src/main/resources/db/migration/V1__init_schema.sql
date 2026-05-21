CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TYPE user_role AS ENUM ('EMPLOYEE', 'MANAGER');
CREATE TYPE leave_status AS ENUM ('PENDING', 'APPROVED', 'REJECTED');

CREATE TABLE users (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name        VARCHAR(100)        NOT NULL,
    email       VARCHAR(150)        NOT NULL UNIQUE,
    password    VARCHAR(255)        NOT NULL,
    role        user_role           NOT NULL DEFAULT 'EMPLOYEE',
    created_at  TIMESTAMP           NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP           NOT NULL DEFAULT NOW()
);

CREATE TABLE leave_balances (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id     UUID        NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    year            INTEGER     NOT NULL,
    total_quota     INTEGER     NOT NULL DEFAULT 12,
    used_days       INTEGER     NOT NULL DEFAULT 0,
    remaining_days  INTEGER     NOT NULL DEFAULT 12,
    UNIQUE (employee_id, year)
);

CREATE TABLE leave_requests (
    id               UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id      UUID         NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    start_date       DATE         NOT NULL,
    end_date         DATE         NOT NULL,
    total_days       INTEGER      NOT NULL,
    reason           TEXT         NOT NULL,
    status           leave_status NOT NULL DEFAULT 'PENDING',
    reviewed_by      UUID         REFERENCES users(id),
    rejection_reason TEXT,
    reviewed_at      TIMESTAMP,
    created_at       TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_leave_requests_employee_id ON leave_requests(employee_id);
CREATE INDEX idx_leave_requests_status ON leave_requests(status);
CREATE INDEX idx_leave_balances_employee_year ON leave_balances(employee_id, year);
