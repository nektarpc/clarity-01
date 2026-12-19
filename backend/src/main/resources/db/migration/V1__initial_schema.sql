CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    email VARCHAR(254) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    display_name VARCHAR(120) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id), UNIQUE KEY uk_users_email (email),
    CONSTRAINT chk_users_role CHECK (role IN ('USER', 'FAMILY_ADMIN'))
) ENGINE=InnoDB;

CREATE TABLE households (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    created_by BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id), KEY idx_households_created_by (created_by),
    CONSTRAINT fk_households_creator FOREIGN KEY (created_by) REFERENCES users(id)
) ENGINE=InnoDB;

CREATE TABLE household_members (
    id BIGINT NOT NULL AUTO_INCREMENT,
    household_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    member_role VARCHAR(20) NOT NULL DEFAULT 'MEMBER',
    joined_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id), UNIQUE KEY uk_household_member (household_id, user_id),
    KEY idx_household_members_user (user_id),
    CONSTRAINT chk_member_role CHECK (member_role IN ('ADMIN', 'MEMBER')),
    CONSTRAINT fk_members_household FOREIGN KEY (household_id) REFERENCES households(id) ON DELETE CASCADE,
    CONSTRAINT fk_members_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE categories (
    id BIGINT NOT NULL AUTO_INCREMENT,
    owner_user_id BIGINT NULL,
    name VARCHAR(80) NOT NULL,
    transaction_type VARCHAR(10) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id), UNIQUE KEY uk_category_owner_name_type (owner_user_id, name, transaction_type),
    KEY idx_categories_type (transaction_type),
    CONSTRAINT chk_category_type CHECK (transaction_type IN ('INCOME', 'EXPENSE')),
    CONSTRAINT fk_categories_owner FOREIGN KEY (owner_user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE financial_transactions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    owner_user_id BIGINT NOT NULL,
    household_id BIGINT NULL,
    category_id BIGINT NOT NULL,
    transaction_type VARCHAR(10) NOT NULL,
    amount DECIMAL(15,2) NOT NULL,
    description VARCHAR(500) NOT NULL,
    transaction_date DATE NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id), KEY idx_tx_owner_date (owner_user_id, transaction_date),
    KEY idx_tx_household_date (household_id, transaction_date), KEY idx_tx_category_date (category_id, transaction_date),
    CONSTRAINT chk_tx_type CHECK (transaction_type IN ('INCOME', 'EXPENSE')),
    CONSTRAINT chk_tx_amount CHECK (amount > 0),
    CONSTRAINT fk_tx_owner FOREIGN KEY (owner_user_id) REFERENCES users(id),
    CONSTRAINT fk_tx_household FOREIGN KEY (household_id) REFERENCES households(id) ON DELETE SET NULL,
    CONSTRAINT fk_tx_category FOREIGN KEY (category_id) REFERENCES categories(id)
) ENGINE=InnoDB;

CREATE TABLE budgets (
    id BIGINT NOT NULL AUTO_INCREMENT,
    owner_user_id BIGINT NOT NULL,
    household_id BIGINT NULL,
    category_id BIGINT NULL,
    budget_month DATE NOT NULL,
    spending_limit DECIMAL(15,2) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id), UNIQUE KEY uk_budget_user_household_category_month (owner_user_id, household_id, category_id, budget_month),
    KEY idx_budgets_month (budget_month),
    CONSTRAINT chk_budget_limit CHECK (spending_limit > 0),
    CONSTRAINT chk_budget_month CHECK (DAYOFMONTH(budget_month) = 1),
    CONSTRAINT fk_budgets_owner FOREIGN KEY (owner_user_id) REFERENCES users(id),
    CONSTRAINT fk_budgets_household FOREIGN KEY (household_id) REFERENCES households(id) ON DELETE CASCADE,
    CONSTRAINT fk_budgets_category FOREIGN KEY (category_id) REFERENCES categories(id)
) ENGINE=InnoDB;

CREATE TABLE savings_goals (
    id BIGINT NOT NULL AUTO_INCREMENT,
    owner_user_id BIGINT NOT NULL,
    household_id BIGINT NULL,
    title VARCHAR(160) NOT NULL,
    description VARCHAR(1000) NULL,
    target_amount DECIMAL(15,2) NOT NULL,
    current_saved_amount DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deadline DATE NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    PRIMARY KEY (id), KEY idx_goals_owner_status (owner_user_id, status),
    KEY idx_goals_household (household_id),
    CONSTRAINT chk_goal_target CHECK (target_amount > 0),
    CONSTRAINT chk_goal_saved CHECK (current_saved_amount >= 0),
    CONSTRAINT chk_goal_status CHECK (status IN ('ACTIVE', 'COMPLETED', 'CANCELLED')),
    CONSTRAINT fk_goals_owner FOREIGN KEY (owner_user_id) REFERENCES users(id),
    CONSTRAINT fk_goals_household FOREIGN KEY (household_id) REFERENCES households(id) ON DELETE CASCADE
) ENGINE=InnoDB;
