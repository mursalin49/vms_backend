ALTER TABLE app_users
    ADD COLUMN display_name VARCHAR(120) NOT NULL DEFAULT '',
    ADD COLUMN document_notifications BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN maintenance_notifications BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN system_notifications BOOLEAN NOT NULL DEFAULT TRUE;

CREATE TABLE drivers (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    name           VARCHAR(120) NOT NULL,
    phone          VARCHAR(40)  NOT NULL,
    license_number VARCHAR(80)  NOT NULL,
    email          VARCHAR(255) NULL,
    vehicle_id     BIGINT       NULL,
    created_at     DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at     DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_drivers_license_number UNIQUE (license_number),
    CONSTRAINT fk_drivers_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles (id) ON DELETE SET NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE INDEX idx_drivers_vehicle ON drivers (vehicle_id);

CREATE TABLE maintenance_records (
    id               BIGINT         NOT NULL AUTO_INCREMENT,
    vehicle_id       BIGINT         NOT NULL,
    maintenance_type VARCHAR(30)    NOT NULL,
    cost             DECIMAL(12, 2) NOT NULL,
    workshop         VARCHAR(160)   NOT NULL,
    service_date     DATE           NOT NULL,
    notes            TEXT           NULL,
    created_at       DATETIME(6)    NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_maintenance_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE INDEX idx_maintenance_service_date ON maintenance_records (service_date);
CREATE INDEX idx_maintenance_vehicle_date ON maintenance_records (vehicle_id, service_date);

CREATE TABLE vehicle_documents (
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    vehicle_id        BIGINT       NOT NULL,
    document_type     VARCHAR(40)  NOT NULL,
    original_filename VARCHAR(255) NOT NULL,
    content_type      VARCHAR(120) NOT NULL,
    file_key          VARCHAR(500) NOT NULL,
    expiry_date       DATE         NOT NULL,
    created_at        DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_vehicle_documents_file_key UNIQUE (file_key),
    CONSTRAINT fk_documents_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE INDEX idx_documents_expiry_date ON vehicle_documents (expiry_date);
CREATE INDEX idx_documents_vehicle ON vehicle_documents (vehicle_id);

CREATE TABLE notifications (
    id                BIGINT        NOT NULL AUTO_INCREMENT,
    notification_type VARCHAR(30)   NOT NULL,
    title             VARCHAR(160)  NOT NULL,
    message           VARCHAR(500)  NOT NULL,
    resource_path     VARCHAR(255)  NULL,
    is_read           BOOLEAN       NOT NULL DEFAULT FALSE,
    created_at        DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_unicode_ci;

CREATE INDEX idx_notifications_read_created ON notifications (is_read, created_at);
