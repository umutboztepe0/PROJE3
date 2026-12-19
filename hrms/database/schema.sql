-- İK Yönetim Sistemi - PostgreSQL referans şeması
-- Not: Uygulama tabloları Hibernate (spring.jpa.hibernate.ddl-auto) ile otomatik oluşturur.
-- Bu dosya veri modelini belgelemek, DBA incelemesi ve Flyway/Liquibase'e geçiş için başlangıç noktasıdır.

CREATE TABLE departments (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255)
);

CREATE TABLE employees (
    id                BIGSERIAL PRIMARY KEY,
    first_name        VARCHAR(60)    NOT NULL,
    last_name         VARCHAR(60)    NOT NULL,
    email             VARCHAR(120)   NOT NULL UNIQUE,
    phone             VARCHAR(30),
    title             VARCHAR(100),
    hire_date         DATE           NOT NULL,
    gross_salary      NUMERIC(14, 2) NOT NULL CHECK (gross_salary > 0),
    annual_leave_days INTEGER        NOT NULL DEFAULT 14,
    department_id     BIGINT REFERENCES departments (id),
    manager_id        BIGINT REFERENCES employees (id),
    active            BOOLEAN        NOT NULL DEFAULT TRUE
);

CREATE INDEX idx_employees_department ON employees (department_id);
CREATE INDEX idx_employees_manager    ON employees (manager_id);

CREATE TABLE users (
    id          BIGSERIAL PRIMARY KEY,
    username    VARCHAR(60) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,            -- BCrypt hash
    role        VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN', 'HR', 'MANAGER', 'EMPLOYEE')),
    enabled     BOOLEAN     NOT NULL DEFAULT TRUE,
    employee_id BIGINT UNIQUE REFERENCES employees (id)
);

CREATE TABLE leave_requests (
    id          BIGSERIAL PRIMARY KEY,
    employee_id BIGINT      NOT NULL REFERENCES employees (id),
    type        VARCHAR(20) NOT NULL CHECK (type IN ('ANNUAL', 'SICK', 'UNPAID', 'EXCUSE')),
    start_date  DATE        NOT NULL,
    end_date    DATE        NOT NULL,
    days        INTEGER     NOT NULL CHECK (days > 0),
    reason      VARCHAR(500),
    status      VARCHAR(20) NOT NULL CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED', 'CANCELLED')),
    reviewed_by VARCHAR(60),
    review_note VARCHAR(500),
    reviewed_at TIMESTAMPTZ,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CHECK (end_date >= start_date)
);

CREATE INDEX idx_leave_employee_status ON leave_requests (employee_id, status);
CREATE INDEX idx_leave_dates           ON leave_requests (start_date, end_date);

CREATE TABLE payrolls (
    id                     BIGSERIAL PRIMARY KEY,
    employee_id            BIGINT         NOT NULL REFERENCES employees (id),
    period_year            INTEGER        NOT NULL,
    period_month           INTEGER        NOT NULL CHECK (period_month BETWEEN 1 AND 12),
    gross_salary           NUMERIC(14, 2) NOT NULL,
    sgk_employee           NUMERIC(14, 2) NOT NULL,
    unemployment_employee  NUMERIC(14, 2) NOT NULL,
    tax_base               NUMERIC(14, 2) NOT NULL,
    income_tax             NUMERIC(14, 2) NOT NULL,
    stamp_tax              NUMERIC(14, 2) NOT NULL,
    net_salary             NUMERIC(14, 2) NOT NULL,
    created_at             TIMESTAMPTZ    NOT NULL DEFAULT NOW(),
    UNIQUE (employee_id, period_year, period_month)
);
