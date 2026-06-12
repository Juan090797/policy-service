CREATE TABLE IF NOT EXISTS policies (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    policy_number    VARCHAR(20)    NOT NULL UNIQUE,
    insured_name     VARCHAR(120)   NOT NULL,
    insured_document VARCHAR(20)    NOT NULL,
    coverage_type    VARCHAR(20)    NOT NULL,
    premium          DECIMAL(12,2)  NOT NULL,
    start_date       DATE           NOT NULL,
    end_date         DATE           NOT NULL,
    status           VARCHAR(20)    NOT NULL DEFAULT 'ACTIVE'
);

CREATE INDEX IF NOT EXISTS idx_policies_status ON policies (status);
CREATE INDEX IF NOT EXISTS idx_policies_document ON policies (insured_document);
