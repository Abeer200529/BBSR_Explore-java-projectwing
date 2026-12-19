-- USER ACCOUNT STATUS
ALTER TABLE users
    ADD COLUMN is_active BOOLEAN NOT NULL DEFAULT TRUE;

ALTER TABLE users
    ADD COLUMN deactivated_at TIMESTAMP NULL DEFAULT NULL;

-- USER PROFILE SETTINGS
CREATE TABLE user_profile_settings (
    user_id BIGINT PRIMARY KEY,
    budget_min DECIMAL(10,2),
    budget_max DECIMAL(10,2),
    max_distance_km DECIMAL(5,2),
    requires_accessibility BOOLEAN NOT NULL DEFAULT FALSE,
    mood VARCHAR(50),
    track_recommendation_interactions BOOLEAN NOT NULL DEFAULT TRUE,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT chk_budget_min
        CHECK (budget_min IS NULL OR budget_min >= 0),
    CONSTRAINT chk_budget_range
        CHECK (budget_min IS NULL OR budget_max IS NULL OR budget_min <= budget_max),
    CONSTRAINT chk_max_distance
        CHECK (max_distance_km IS NULL OR (max_distance_km > 0 AND max_distance_km <= 100)),
    CONSTRAINT fk_profile_settings_users
        FOREIGN KEY (user_id)
        REFERENCES users(user_id)
        ON DELETE CASCADE
);