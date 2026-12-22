-- ============================================================
-- GENAI USAGE GOVERNANCE AND PROMPT LIBRARY HUB
-- Complete MySQL setup script (Java + MySQL track)
-- Execute this entire file in MySQL Workbench.
-- Sections are ordered: database -> tables -> view -> sample data
-- -> reports -> verification -> transaction demonstration.
-- ============================================================


-- ============================================================
-- SOURCE SECTION: 01_database/01_create_database.sql
-- ============================================================

-- 01. Create and select the project database
CREATE DATABASE IF NOT EXISTS genai_governance_hub;
USE genai_governance_hub;


-- ============================================================
-- SOURCE SECTION: 02_tables/01_master_tables.sql
-- ============================================================

-- 02.1 Master tables
USE genai_governance_hub;

CREATE TABLE IF NOT EXISTS department (
    department_id INT AUTO_INCREMENT PRIMARY KEY,
    department_name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS app_user (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    department_id INT NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    role VARCHAR(40) NOT NULL,
    CONSTRAINT fk_user_department FOREIGN KEY (department_id)
        REFERENCES department(department_id)
);

CREATE TABLE IF NOT EXISTS ai_model (
    model_id INT AUTO_INCREMENT PRIMARY KEY,
    model_name VARCHAR(100) NOT NULL UNIQUE,
    provider VARCHAR(100) NOT NULL,
    price_per_1000_tokens DECIMAL(12,6) NOT NULL,
    approved BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT chk_model_price CHECK (price_per_1000_tokens > 0)
);

CREATE TABLE IF NOT EXISTS tag (
    tag_id INT AUTO_INCREMENT PRIMARY KEY,
    tag_name VARCHAR(80) NOT NULL UNIQUE
);


-- ============================================================
-- SOURCE SECTION: 02_tables/02_prompt_and_budget_tables.sql
-- ============================================================

-- 02.2 Prompt, tag junction and budget tables
USE genai_governance_hub;

CREATE TABLE IF NOT EXISTS prompt_template (
    prompt_id INT AUTO_INCREMENT PRIMARY KEY,
    author_id INT NOT NULL,
    title VARCHAR(150) NOT NULL,
    prompt_text TEXT NOT NULL,
    status ENUM('Draft', 'InReview', 'Approved', 'Retired') NOT NULL DEFAULT 'Draft',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_prompt_author FOREIGN KEY (author_id)
        REFERENCES app_user(user_id)
);

-- Junction table implements the many-to-many relationship between prompts and tags.
CREATE TABLE IF NOT EXISTS prompt_tag (
    prompt_id INT NOT NULL,
    tag_id INT NOT NULL,
    PRIMARY KEY (prompt_id, tag_id),
    CONSTRAINT fk_prompt_tag_prompt FOREIGN KEY (prompt_id)
        REFERENCES prompt_template(prompt_id) ON DELETE CASCADE,
    CONSTRAINT fk_prompt_tag_tag FOREIGN KEY (tag_id)
        REFERENCES tag(tag_id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS budget (
    budget_id INT AUTO_INCREMENT PRIMARY KEY,
    department_id INT NOT NULL,
    budget_month DATE NOT NULL,
    budget_amount DECIMAL(14,2) NOT NULL,
    CONSTRAINT uq_department_budget_month UNIQUE (department_id, budget_month),
    CONSTRAINT chk_budget_amount CHECK (budget_amount > 0),
    CONSTRAINT fk_budget_department FOREIGN KEY (department_id)
        REFERENCES department(department_id)
);


-- ============================================================
-- SOURCE SECTION: 02_tables/03_transaction_tables.sql
-- ============================================================

-- 02.3 Transaction and governance tables
USE genai_governance_hub;

CREATE TABLE IF NOT EXISTS usage_event (
    usage_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    department_id INT NOT NULL,
    user_id INT NOT NULL,
    model_id INT NOT NULL,
    prompt_id INT NOT NULL,
    input_tokens INT NOT NULL,
    output_tokens INT NOT NULL,
    total_cost DECIMAL(14,6) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_input_tokens CHECK (input_tokens >= 0),
    CONSTRAINT chk_output_tokens CHECK (output_tokens >= 0),
    CONSTRAINT chk_usage_cost CHECK (total_cost >= 0),
    CONSTRAINT fk_usage_department FOREIGN KEY (department_id)
        REFERENCES department(department_id),
    CONSTRAINT fk_usage_user FOREIGN KEY (user_id)
        REFERENCES app_user(user_id),
    CONSTRAINT fk_usage_model FOREIGN KEY (model_id)
        REFERENCES ai_model(model_id),
    CONSTRAINT fk_usage_prompt FOREIGN KEY (prompt_id)
        REFERENCES prompt_template(prompt_id)
);

CREATE TABLE IF NOT EXISTS violation (
    violation_id INT AUTO_INCREMENT PRIMARY KEY,
    usage_id BIGINT NOT NULL,
    violation_type VARCHAR(80) NOT NULL,
    description VARCHAR(500) NOT NULL,
    status ENUM('Open', 'Resolved') NOT NULL DEFAULT 'Open',
    resolution_note VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_violation_usage FOREIGN KEY (usage_id)
        REFERENCES usage_event(usage_id)
);


-- ============================================================
-- SOURCE SECTION: 03_views/01_reporting_views.sql
-- ============================================================

-- 03. Create views used by reports R1 and R2
USE genai_governance_hub;

CREATE OR REPLACE VIEW vw_department_monthly_cost AS
SELECT
    d.department_name,
    DATE_FORMAT(u.created_at, '%Y-%m') AS month_label,
    CAST(SUM(u.total_cost) AS DECIMAL(14,6)) AS total_cost
FROM usage_event u
JOIN department d ON d.department_id = u.department_id
GROUP BY d.department_id, d.department_name,
         DATE_FORMAT(u.created_at, '%Y-%m');

CREATE OR REPLACE VIEW vw_prompt_usage AS
SELECT
    p.prompt_id,
    p.title,
    COUNT(u.usage_id) AS usage_count
FROM prompt_template p
LEFT JOIN usage_event u ON u.prompt_id = p.prompt_id
GROUP BY p.prompt_id, p.title;


-- ============================================================
-- SOURCE SECTION: 04_sample_data/01_departments_users_models.sql
-- ============================================================

-- 04.1 Sample master data: departments, users and AI models
USE genai_governance_hub;

INSERT INTO department (department_id, department_name, description) VALUES
(1, 'Engineering', 'Product engineering'),
(2, 'Marketing', 'Campaign and content'),
(3, 'Finance', 'Financial operations'),
(4, 'Human Resources', 'People operations'),
(5, 'Customer Support', 'Customer experience');

INSERT INTO app_user (user_id, department_id, full_name, email, role) VALUES
(1, 1, 'Asha Kumar', 'asha@demo.com', 'Prompt Author'),
(2, 1, 'Rahul Das', 'rahul@demo.com', 'Employee'),
(3, 2, 'Meera Nair', 'meera@demo.com', 'Reviewer'),
(4, 3, 'Arun Raj', 'arun@demo.com', 'Employee'),
(5, 4, 'Divya S', 'divya@demo.com', 'Admin'),
(6, 5, 'Kiran P', 'kiran@demo.com', 'Employee');

INSERT INTO ai_model (model_id, model_name, provider, price_per_1000_tokens, approved) VALUES
(1, 'Model Alpha', 'Provider A', 0.020000, TRUE),
(2, 'Model Beta', 'Provider B', 0.015000, TRUE),
(3, 'Model Gamma', 'Provider C', 0.010000, FALSE),
(4, 'Model Delta', 'Provider D', 0.025000, TRUE),
(5, 'Model Epsilon', 'Provider E', 0.018000, TRUE);


-- ============================================================
-- SOURCE SECTION: 04_sample_data/02_prompts_and_tags.sql
-- ============================================================

-- 04.2 Sample prompt templates, tags and prompt-tag mappings
USE genai_governance_hub;

INSERT INTO prompt_template (prompt_id, author_id, title, prompt_text, status) VALUES
(1, 1, 'Summarise report', 'Summarise the supplied report in five points.', 'Approved'),
(2, 1, 'Draft email', 'Draft a professional email from these notes.', 'Approved'),
(3, 3, 'Classify feedback', 'Classify feedback by sentiment.', 'Approved'),
(4, 5, 'Hiring FAQ', 'Answer questions using the approved HR FAQ.', 'InReview'),
(5, 1, 'Old campaign', 'Create campaign ideas.', 'Retired');

INSERT INTO tag (tag_id, tag_name) VALUES
(1, 'summarisation'), (2, 'email'), (3, 'classification'),
(4, 'hr'), (5, 'marketing');

INSERT INTO prompt_tag (prompt_id, tag_id) VALUES
(1, 1), (2, 2), (3, 3), (4, 4), (5, 5), (1, 5);


-- ============================================================
-- SOURCE SECTION: 04_sample_data/03_budgets.sql
-- ============================================================

-- 04.3 Sample monthly budgets (first day of current month)
USE genai_governance_hub;

INSERT INTO budget (department_id, budget_month, budget_amount) VALUES
(1, DATE_FORMAT(CURRENT_DATE, '%Y-%m-01'), 100.00),
(2, DATE_FORMAT(CURRENT_DATE, '%Y-%m-01'), 80.00),
(3, DATE_FORMAT(CURRENT_DATE, '%Y-%m-01'), 75.00),
(4, DATE_FORMAT(CURRENT_DATE, '%Y-%m-01'), 60.00),
(5, DATE_FORMAT(CURRENT_DATE, '%Y-%m-01'), 90.00);


-- ============================================================
-- SOURCE SECTION: 04_sample_data/04_usage_and_violations.sql
-- ============================================================

-- 04.4 Sample transaction data: 15 usage events and 5 violations
USE genai_governance_hub;

INSERT INTO usage_event
(department_id, user_id, model_id, prompt_id, input_tokens, output_tokens, total_cost, created_at) VALUES
(1, 1, 1, 1, 1000, 500, 0.030000, NOW()),
(1, 2, 2, 2, 1200, 300, 0.022500, NOW()),
(1, 1, 1, 1, 900, 400, 0.026000, NOW()),
(2, 3, 2, 3, 800, 200, 0.015000, NOW()),
(2, 3, 4, 3, 1000, 500, 0.037500, NOW()),
(3, 4, 1, 1, 2000, 500, 0.050000, NOW()),
(3, 4, 2, 2, 1000, 500, 0.022500, NOW()),
(4, 5, 5, 1, 700, 300, 0.018000, NOW()),
(4, 5, 1, 2, 800, 200, 0.020000, NOW()),
(5, 6, 2, 3, 500, 500, 0.015000, NOW()),
(5, 6, 4, 1, 900, 100, 0.025000, NOW()),
(1, 2, 5, 2, 600, 400, 0.018000, NOW()),
(2, 3, 1, 3, 1000, 1000, 0.040000, NOW()),
(3, 4, 4, 1, 500, 500, 0.025000, NOW()),
(5, 6, 5, 2, 1000, 500, 0.027000, NOW());

INSERT INTO violation (usage_id, violation_type, description, status, resolution_note) VALUES
(1, 'Sensitive data', 'Sensitive data was detected in a sample prompt.', 'Open', NULL),
(2, 'Policy review', 'Usage requires reviewer confirmation.', 'Open', NULL),
(3, 'Retention', 'Review data retention classification.', 'Resolved', 'Reviewed; retention period confirmed.'),
(4, 'Prompt quality', 'Prompt needs quality review.', 'Open', NULL),
(5, 'Model policy', 'Check model policy mapping.', 'Resolved', 'Model use was verified.');


-- ============================================================
-- SOURCE SECTION: 05_reports/01_cost_by_department_month.sql
-- ============================================================

-- R1: Cost per department per month
USE genai_governance_hub;
SELECT department_name, month_label, total_cost
FROM vw_department_monthly_cost
ORDER BY month_label, department_name;


-- ============================================================
-- SOURCE SECTION: 05_reports/02_most_used_prompts.sql
-- ============================================================

-- R2: Most-used prompt templates
USE genai_governance_hub;
SELECT prompt_id, title, usage_count
FROM vw_prompt_usage
ORDER BY usage_count DESC, title;


-- ============================================================
-- SOURCE SECTION: 05_reports/03_violations_by_type.sql
-- ============================================================

-- R3: Violations grouped by type
USE genai_governance_hub;
SELECT violation_type, COUNT(*) AS violation_count
FROM violation
GROUP BY violation_type
ORDER BY violation_type;


-- ============================================================
-- SOURCE SECTION: 06_demo/01_verify_database.sql
-- ============================================================

-- Run after schema and sample data scripts to verify the setup
USE genai_governance_hub;

SELECT 'department' AS table_name, COUNT(*) AS row_count FROM department
UNION ALL SELECT 'app_user', COUNT(*) FROM app_user
UNION ALL SELECT 'ai_model', COUNT(*) FROM ai_model
UNION ALL SELECT 'prompt_template', COUNT(*) FROM prompt_template
UNION ALL SELECT 'tag', COUNT(*) FROM tag
UNION ALL SELECT 'prompt_tag', COUNT(*) FROM prompt_tag
UNION ALL SELECT 'budget', COUNT(*) FROM budget
UNION ALL SELECT 'usage_event', COUNT(*) FROM usage_event
UNION ALL SELECT 'violation', COUNT(*) FROM violation;


-- ============================================================
-- SOURCE SECTION: 06_demo/02_transaction_rollback_demo.sql
-- ============================================================

-- Optional transaction demonstration. This transaction is rolled back,
-- so it does not leave a test row in the database.
USE genai_governance_hub;
START TRANSACTION;

INSERT INTO department (department_name, description)
VALUES ('Rollback Demo', 'Temporary row for transaction demonstration');

SELECT * FROM department WHERE department_name = 'Rollback Demo';
ROLLBACK;

SELECT * FROM department WHERE department_name = 'Rollback Demo';
-- The final query should return no rows.
