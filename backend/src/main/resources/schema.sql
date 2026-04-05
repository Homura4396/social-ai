-- Run this once to create the database (if it doesn't exist yet)
-- psql -U postgres -c "CREATE DATABASE socialai;"

-- Tables are auto-created by Hibernate (spring.jpa.hibernate.ddl-auto=update)
-- This script is provided for reference / manual setup.

CREATE TABLE IF NOT EXISTS users (
                                     id         BIGSERIAL PRIMARY KEY,
                                     username   VARCHAR(50)  NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    created_at TIMESTAMP    NOT NULL DEFAULT NOW()
    );

CREATE TABLE IF NOT EXISTS posts (
                                     id         VARCHAR(36)  PRIMARY KEY,   -- UUID
    type       VARCHAR(10)  NOT NULL,       -- 'image' | 'video'
    url        VARCHAR(500) NOT NULL,
    message    TEXT,
    user_id    BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    created_at TIMESTAMP    NOT NULL DEFAULT NOW()
    );

CREATE INDEX IF NOT EXISTS idx_posts_user_id    ON posts(user_id);
CREATE INDEX IF NOT EXISTS idx_posts_created_at ON posts(created_at DESC);

CREATE TABLE IF NOT EXISTS job_applications (
    id           BIGSERIAL    PRIMARY KEY,
    company_name VARCHAR(200) NOT NULL,
    status       VARCHAR(20)  NOT NULL,   -- APPLIED | ASSESSED | INTERVIEWED | OFFER_RECEIVED
    applied_date DATE,
    user_id      BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    created_at   TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at   TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_job_apps_user_id ON job_applications(user_id);