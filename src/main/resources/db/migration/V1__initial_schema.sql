-- V1__initial_schema.sql

CREATE TABLE IF NOT EXISTS material (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE,
    description VARCHAR(255) NOT NULL,
    category VARCHAR(50),
    factory_price NUMERIC(15,4),
    surcharge NUMERIC(10,4),
    active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS distribution_center (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(20) NOT NULL UNIQUE,
    description VARCHAR(255) NOT NULL,
    cnpj VARCHAR(18),
    is_pulmonary_center BOOLEAN DEFAULT false,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS stock (
    id BIGSERIAL PRIMARY KEY,
    material_id BIGINT NOT NULL,
    cd_id BIGINT NOT NULL,
    free_stock NUMERIC(15,4),
    quality_control_stock NUMERIC(15,4),
    consignment_balance NUMERIC(15,4),
    transit_balance NUMERIC(15,4),
    pending_delivery_balance NUMERIC(15,4),
    external_lead_time INT,
    internal_lead_time INT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (material_id) REFERENCES material(id),
    FOREIGN KEY (cd_id) REFERENCES distribution_center(id),
    UNIQUE(material_id, cd_id)
);

CREATE TABLE IF NOT EXISTS consumption (
    id BIGSERIAL PRIMARY KEY,
    material_id BIGINT NOT NULL,
    cd_id BIGINT NOT NULL,
    monthly_demand NUMERIC(15,4),
    forecast NUMERIC(15,4),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (material_id) REFERENCES material(id),
    FOREIGN KEY (cd_id) REFERENCES distribution_center(id),
    UNIQUE(material_id, cd_id)
);

CREATE TABLE IF NOT EXISTS premise (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    days_of_stock INT NOT NULL,
    maximum_stock_quantity NUMERIC(15,4),
    material_code VARCHAR(20),
    center_code VARCHAR(20),
    category VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS mrp_result (
    id BIGSERIAL PRIMARY KEY,
    execution_date DATE NOT NULL,
    material_id BIGINT NOT NULL,
    cd_id BIGINT NOT NULL,
    net_price NUMERIC(15,4),
    proposed_quantity NUMERIC(15,4),
    premise_id BIGINT,
    days_projected_stock NUMERIC(10,2),
    risk_level_30_days VARCHAR(20),
    risk_level_60_days VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (material_id) REFERENCES material(id),
    FOREIGN KEY (cd_id) REFERENCES distribution_center(id),
    FOREIGN KEY (premise_id) REFERENCES premise(id)
);

-- Performance indexes
CREATE INDEX idx_material_code ON material(code);
CREATE INDEX idx_material_category ON material(category);
CREATE INDEX idx_distribution_center_code ON distribution_center(code);
CREATE INDEX idx_stock_material_cd ON stock(material_id, cd_id);
CREATE INDEX idx_consumption_material_cd ON consumption(material_id, cd_id);
CREATE INDEX idx_premise_material_center ON premise(material_code, center_code);
CREATE INDEX idx_premise_category ON premise(category);
CREATE INDEX idx_mrp_result_date ON mrp_result(execution_date);
CREATE INDEX idx_mrp_result_material_cd_date ON mrp_result(material_id, cd_id, execution_date);
