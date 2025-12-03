<!-- markdownlint-disable -->

# Financial Transaction Monitoring System (FTMS)

## Complete Project Documentation

---

## 📋 Table of Contents

1. [Project Overview](#project-overview)
2. [Business Requirements](#business-requirements)
3. [System Architecture](#system-architecture)
4. [Technical Stack](#technical-stack)
5. [Database Design](#database-design)
6. [API Endpoints](#api-endpoints)
7. [Features & Functionality](#features--functionality)
8. [Security Implementation](#security-implementation)
9. [Alert Rules & Logic](#alert-rules--logic)
10. [User Roles & Permissions](#user-roles--permissions)
11. [Implementation Roadmap](#implementation-roadmap)

---

## 🎯 Project Overview

### What is FTMS?

The Financial Transaction Monitoring System is a **RegTech (Regulatory Technology)** application designed to help financial institutions monitor, analyze, and flag suspicious financial transactions in real-time. This system assists compliance officers in detecting potential fraud, money laundering, and other financial crimes.

### Business Problem It Solves

- **Manual Monitoring is Slow**: Financial institutions process thousands of transactions daily
- **Compliance Requirements**: Banks must comply with AML (Anti-Money Laundering) regulations
- **Fraud Prevention**: Early detection of suspicious patterns prevents financial losses
- **Risk Management**: Categorizing and prioritizing high-risk transactions

### Target Users

1. **Compliance Officers**: Monitor and investigate flagged transactions
2. **System Administrators**: Manage users and configure alert rules
3. **Auditors**: Review transaction history and compliance reports
4. **Bank Managers**: View dashboards and analytics

---

## 📊 Business Requirements

### Functional Requirements

#### 1. Transaction Management

- Record all financial transactions with complete details
- Support multiple transaction types (transfer, deposit, withdrawal, payment)
- Track transaction status (pending, completed, failed, flagged)
- Maintain complete transaction history

#### 2. Alert System

- Automatic detection of suspicious transactions
- Real-time alert generation
- Alert prioritization (low, medium, high, critical)
- Alert assignment to compliance officers
- Alert investigation workflow

#### 3. User Management

- Multi-role user system
- Secure authentication and authorization
- User activity logging
- Password management

#### 4. Reporting & Analytics

- Transaction volume reports
- Alert statistics
- Trend analysis
- Compliance reports
- Export functionality (PDF, Excel)

#### 5. Dashboard

- Real-time transaction monitoring
- Alert overview
- Key performance indicators (KPIs)
- Visual charts and graphs

### Non-Functional Requirements

1. **Performance**
   - Handle 10,000+ transactions per day
   - Alert generation within 5 seconds
   - Dashboard load time < 3 seconds

2. **Security**
   - End-to-end encryption
   - JWT-based authentication
   - Role-based access control (RBAC)
   - Audit trail for all operations

3. **Scalability**
   - Support multiple branches/locations
   - Horizontal scaling capability
   - Database optimization

4. **Availability**
   - 99.9% uptime
   - Automated backups
   - Disaster recovery plan

---

## 🏗️ System Architecture

### Architecture Pattern

**Three-Tier Architecture**

```
┌─────────────────────────────────────────────────────┐
│                 Presentation Layer                   │
│            (Angular Frontend - Port 4200)            │
│  - User Interface                                    │
│  - Dashboards & Charts                               │
│  - Forms & Validation                                │
└─────────────────────────────────────────────────────┘
                         ↕ HTTP/REST
┌─────────────────────────────────────────────────────┐
│                  Application Layer                   │
│           (Spring Boot Backend - Port 8080)          │
│  - REST API Controllers                              │
│  - Business Logic Services                           │
│  - Security (JWT, Spring Security)                   │
│  - Alert Engine                                      │
└─────────────────────────────────────────────────────┘
                         ↕ JPA/JDBC
┌─────────────────────────────────────────────────────┐
│                    Data Layer                        │
│              (MySQL/PostgreSQL Database)             │
│  - Transaction Data                                  │
│  - User Data                                         │
│  - Alert Data                                        │
│  - Audit Logs                                        │
└─────────────────────────────────────────────────────┘
```

### Component Diagram

```
Backend Components:
├── Controllers (REST API)
│   ├── AuthController
│   ├── TransactionController
│   ├── AlertController
│   ├── UserController
│   └── ReportController
│
├── Services (Business Logic)
│   ├── AuthService
│   ├── TransactionService
│   ├── AlertService
│   ├── UserService
│   └── ReportService
│
├── Repositories (Data Access)
│   ├── UserRepository
│   ├── TransactionRepository
│   ├── AlertRepository
│   └── AuditLogRepository
│
├── Security
│   ├── JwtTokenProvider
│   ├── JwtAuthenticationFilter
│   └── SecurityConfig
│
├── DTOs (Data Transfer Objects)
│   ├── LoginRequest/Response
│   ├── TransactionDTO
│   ├── AlertDTO
│   └── UserDTO
│
└── Entities (Database Models)
    ├── User
    ├── Transaction
    ├── Alert
    └── AuditLog
```

---

## 💻 Technical Stack

### Backend (Spring Boot)

| Technology | Version | Purpose |
|------------|---------|---------|
| Java | 17 | Programming Language |
| Spring Boot | 3.3.x | Application Framework |
| Spring Security | 3.3.x | Authentication & Authorization |
| Spring Data JPA | 3.3.x | Database ORM |
| Hibernate | 6.x | JPA Implementation |
| PostgreSQL | 15.x/16.x | Relational Database |
| JWT (jjwt) | 0.12.3 | Token-based Authentication |
| Lombok | 1.18.x | Reduce Boilerplate Code |
| ModelMapper | 3.2.0 | Entity-DTO Mapping |
| Maven | 3.9.x | Build Tool |

### Frontend (Angular)

| Technology | Version | Purpose |
|------------|---------|---------|
| Angular | 17/18 | Frontend Framework |
| TypeScript | 5.x | Programming Language |
| RxJS | 7.x | Reactive Programming |
| Angular Material | 17/18 | UI Components |
| Chart.js | 4.x | Data Visualization |
| Bootstrap | 5.x | CSS Framework |
| NgRx (Optional) | 17.x | State Management |

### Development Tools

- **IDE**: IntelliJ IDEA / VS Code
- **API Testing**: Postman / Swagger
- **Version Control**: Git / GitHub
- **Database Tool**: MySQL Workbench / DBeaver
- **Docker**: For containerization (optional)

---

## 🗄️ Database Design

### Entity Relationship Diagram (ERD) - Complete with Data Types

```
┌─────────────────────────────────────┐
│            User                     │
├─────────────────────────────────────┤
│ PK: id                    BIGINT    │
│     username              VARCHAR(50) UNIQUE NOT NULL │
│     password              VARCHAR(255) NOT NULL │
│     email                 VARCHAR(100) UNIQUE NOT NULL │
│     full_name             VARCHAR(100) NOT NULL │
│     role                  ENUM NOT NULL │
│     is_active             BOOLEAN DEFAULT TRUE │
│     failed_login_attempts INT DEFAULT 0 │
│     account_locked        BOOLEAN DEFAULT FALSE │
│     lock_time             TIMESTAMP NULL │
│     created_at            TIMESTAMP NOT NULL │
│     updated_at            TIMESTAMP │
└─────────────────────────────────────┘
          │
          │ 1:N (created_by)
          ↓
┌─────────────────────────────────────────────┐
│           Transaction                       │
├─────────────────────────────────────────────┤
│ PK: id                      BIGINT          │
│     transaction_type        ENUM NOT NULL   │
│     amount                  DECIMAL(15,2) NOT NULL │
│     sender_account          VARCHAR(50) NOT NULL │
│     receiver_account        VARCHAR(50) NOT NULL │
│     sender_name             VARCHAR(100) NOT NULL │
│     receiver_name           VARCHAR(100) NOT NULL │
│     description             TEXT            │
│     status                  ENUM NOT NULL   │
│     risk_score              INT DEFAULT 0   │
│     transaction_date        TIMESTAMP NOT NULL │
│     currency                VARCHAR(3) DEFAULT 'USD' │
│     reference_number        VARCHAR(50)     │
│     country_code            VARCHAR(3)      │
│     is_flagged              BOOLEAN DEFAULT FALSE │
│ FK: created_by_id           BIGINT          │
│     created_at              TIMESTAMP NOT NULL │
└─────────────────────────────────────────────┘


---
          │
          │ 1:N
          ↓
┌─────────────────────────────────────────────┐
│             Alert                           │
├─────────────────────────────────────────────┤
│ PK: id                      BIGINT          │
│ FK: transaction_id          BIGINT NOT NULL │
│     alert_type              VARCHAR(50) NOT NULL │
│     severity                ENUM NOT NULL   │
│     description             TEXT NOT NULL   │
│     rule_triggered          VARCHAR(100)    │
│     status                  ENUM NOT NULL   │
│ FK: assigned_to_id          BIGINT NULL     │
│     investigation_notes     TEXT            │
│     resolution_summary      TEXT            │
│     resolved_at             TIMESTAMP NULL  │
│     created_at              TIMESTAMP NOT NULL │
│     updated_at              TIMESTAMP       │
└─────────────────────────────────────────────┘

┌─────────────────────────────────────────────┐
│           AuditLog                          │
├─────────────────────────────────────────────┤
│ PK: id                      BIGINT          │
│ FK: user_id                 BIGINT NOT NULL │
│     action                  VARCHAR(100) NOT NULL │
│     entity_type             VARCHAR(50)     │
│     entity_id               BIGINT          │
│     description             TEXT            │
│     ip_address              VARCHAR(45)     │
│     user_agent              TEXT            │
│     request_method          VARCHAR(10)     │
│     request_url             TEXT            │
│     status_code             INT             │
│     created_at              TIMESTAMP NOT NULL │
└─────────────────────────────────────────────┘

┌─────────────────────────────────────────────┐
│         RefreshToken                        │
├─────────────────────────────────────────────┤
│ PK: id                      BIGINT          │
│ FK: user_id                 BIGINT UNIQUE NOT NULL │
│     token                   VARCHAR(500) UNIQUE NOT NULL │
│     expiry_date             TIMESTAMP NOT NULL │
│     created_at              TIMESTAMP NOT NULL │
└─────────────────────────────────────────────┘

┌─────────────────────────────────────────────┐
│           AlertRule                         │
├─────────────────────────────────────────────┤
│ PK: id                      BIGINT          │
│     rule_name               VARCHAR(100) UNIQUE NOT NULL │
│     description             TEXT NOT NULL   │
│     default_severity        ENUM NOT NULL   │
│     is_active               BOOLEAN DEFAULT TRUE │
│     threshold_amount        DECIMAL(15,2)   │
│     time_window_minutes     INT             │
│     transaction_count_threshold INT         │
│     rule_type               VARCHAR(50)     │
│     priority                INT DEFAULT 1   │
│     created_at              TIMESTAMP NOT NULL │
│     updated_at              TIMESTAMP       │
└─────────────────────────────────────────────┘

┌─────────────────────────────────────────────┐
│       TransactionPattern                    │
├─────────────────────────────────────────────┤
│ PK: id                      BIGINT          │
│     account_number          VARCHAR(50) NOT NULL │
│     pattern_type            VARCHAR(50) NOT NULL │
│     occurrence_count        INT DEFAULT 1   │
│     first_detected          TIMESTAMP       │
│     last_detected           TIMESTAMP       │
│     pattern_data            TEXT            │
│     risk_level              INT             │
│     created_at              TIMESTAMP NOT NULL │
└─────────────────────────────────────────────┘
```

---
---

Naming conventions and schema alignment

- Tables: plural snake_case (users, transactions, alerts, audit_logs, refresh_tokens, alert_rules, transaction_patterns)
- Columns: snake_case with explicit mappings in entities
- Enums stored as VARCHAR via @Enumerated(EnumType.STRING)
- Reserved words: avoid table name "user"; using "users" instead

## 📊 Complete Table Schemas with All Data Types

### 1. Users Table - Complete Schema

```sql
CREATE TABLE users (
    -- Primary Key
    id BIGSERIAL PRIMARY KEY,
    
    -- Authentication Fields
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL, -- BCrypt hashed password
    email VARCHAR(100) UNIQUE NOT NULL,
    
    -- User Information
    full_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER' CHECK (role IN ('ADMIN', 'COMPLIANCE_OFFICER', 'AUDITOR', 'USER')),
    
    -- Account Status
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    failed_login_attempts INTEGER NOT NULL DEFAULT 0,
    account_locked BOOLEAN NOT NULL DEFAULT FALSE,
    lock_time TIMESTAMP,
    
    -- Timestamps
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role ON users(role);
CREATE INDEX idx_users_is_active ON users(is_active);

-- Create trigger for updated_at
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$ language 'plpgsql';

CREATE TRIGGER update_users_updated_at BEFORE UPDATE
    ON users FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
```

**PostgreSQL Data Type Explanation:**

- `BIGSERIAL` - Auto-incrementing BIGINT (replaces AUTO_INCREMENT)
- `VARCHAR(50)` - Variable length string, max 50 characters
- `VARCHAR(255)` - For BCrypt hashed passwords (60 chars + future-proofing)
- `VARCHAR with CHECK` - Replaces ENUM for type safety
- `BOOLEAN` - True/False values (native PostgreSQL boolean)
- `TIMESTAMP` - Date and time (use TIMESTAMPTZ for timezone support)
- `INTEGER` - Standard integer type in PostgreSQL

---

### 2. Transactions Table - Complete Schema

```sql
CREATE TABLE transactions (
    -- Primary Key
    id BIGSERIAL PRIMARY KEY,
    
    -- Transaction Details
    transaction_type VARCHAR(20) NOT NULL CHECK (transaction_type IN ('TRANSFER', 'DEPOSIT', 'WITHDRAWAL', 'PAYMENT')),
    amount NUMERIC(15, 2) NOT NULL, -- Max: 9,999,999,999,999.99
    currency VARCHAR(3) NOT NULL DEFAULT 'USD', -- ISO 4217 currency code
    
    -- Account Information
    sender_account VARCHAR(50) NOT NULL,
    receiver_account VARCHAR(50) NOT NULL,
    sender_name VARCHAR(100) NOT NULL,
    receiver_name VARCHAR(100) NOT NULL,
    
    -- Additional Information
    description TEXT,
    reference_number VARCHAR(50),
    country_code VARCHAR(3), -- ISO 3166-1 alpha-3
    
    -- Status and Risk
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'COMPLETED', 'FAILED', 'FLAGGED', 'UNDER_REVIEW', 'CANCELLED')),
    risk_score INTEGER NOT NULL DEFAULT 0, -- Risk score: 0-100
    is_flagged BOOLEAN NOT NULL DEFAULT FALSE,
    
    -- Temporal Data
    transaction_date TIMESTAMP NOT NULL,
    
    -- Foreign Keys
    created_by_id BIGINT,
    
    -- Timestamps
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Foreign Key Constraints
    CONSTRAINT fk_transactions_user FOREIGN KEY (created_by_id) REFERENCES users(id) ON DELETE SET NULL
);

-- Create indexes for performance
CREATE INDEX idx_transactions_amount ON transactions(amount);
CREATE INDEX idx_transactions_status ON transactions(status);
CREATE INDEX idx_transactions_transaction_date ON transactions(transaction_date);
CREATE INDEX idx_transactions_sender_account ON transactions(sender_account);
CREATE INDEX idx_transactions_receiver_account ON transactions(receiver_account);
CREATE INDEX idx_transactions_risk_score ON transactions(risk_score);
CREATE INDEX idx_transactions_is_flagged ON transactions(is_flagged);
CREATE INDEX idx_transactions_created_by ON transactions(created_by_id);
CREATE INDEX idx_transactions_composite_search ON transactions(status, transaction_date, amount);
```

**PostgreSQL Data Type Explanation:**

- `NUMERIC(15, 2)` - Fixed-point number (PostgreSQL equivalent of DECIMAL)
  - Max value: 9,999,999,999,999.99 (13 digits before decimal)
  - Perfect for financial calculations (no rounding errors)
- `TEXT` - Variable length text (unlimited in PostgreSQL)
- `INTEGER` - Standard integer (-2,147,483,648 to 2,147,483,647)

---

### 3. Alerts Table - Complete Schema

```sql
CREATE TABLE alerts (
    -- Primary Key
    id BIGSERIAL PRIMARY KEY,
    
    -- Foreign Keys
    transaction_id BIGINT NOT NULL,
    assigned_to_id BIGINT,
    
    -- Alert Information
    alert_type VARCHAR(50) NOT NULL, -- e.g., HIGH_VALUE, RAPID_CONSECUTIVE
    severity VARCHAR(20) NOT NULL DEFAULT 'MEDIUM' CHECK (severity IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    description TEXT NOT NULL,
    rule_triggered VARCHAR(100), -- Name of the rule that triggered alert
    
    -- Status and Investigation
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN' CHECK (status IN ('OPEN', 'INVESTIGATING', 'RESOLVED', 'FALSE_POSITIVE', 'ESCALATED')),
    investigation_notes TEXT,
    resolution_summary TEXT,
    resolved_at TIMESTAMP,
    
    -- Timestamps
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Foreign Key Constraints
    CONSTRAINT fk_alerts_transaction FOREIGN KEY (transaction_id) REFERENCES transactions(id) ON DELETE CASCADE,
    CONSTRAINT fk_alerts_user FOREIGN KEY (assigned_to_id) REFERENCES users(id) ON DELETE SET NULL
);

-- Create indexes
CREATE INDEX idx_alerts_transaction_id ON alerts(transaction_id);
CREATE INDEX idx_alerts_status ON alerts(status);
CREATE INDEX idx_alerts_severity ON alerts(severity);
CREATE INDEX idx_alerts_assigned_to ON alerts(assigned_to_id);
CREATE INDEX idx_alerts_alert_type ON alerts(alert_type);
CREATE INDEX idx_alerts_created_at ON alerts(created_at);
CREATE INDEX idx_alerts_composite_status ON alerts(status, severity, created_at);

-- Create trigger for updated_at
CREATE TRIGGER update_alerts_updated_at BEFORE UPDATE
    ON alerts FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
```

---

### 4. Audit Logs Table - Complete Schema

```sql
CREATE TABLE audit_logs (
    -- Primary Key
    id BIGSERIAL PRIMARY KEY,
    
    -- Foreign Key
    user_id BIGINT NOT NULL,
    
    -- Action Information
    action VARCHAR(100) NOT NULL, -- e.g., LOGIN, CREATE_TRANSACTION, UPDATE_ALERT
    entity_type VARCHAR(50), -- e.g., Transaction, Alert, User
    entity_id BIGINT, -- ID of the affected entity
    description TEXT,
    
    -- Request Information
    ip_address INET, -- PostgreSQL native IP address type (supports IPv4 and IPv6)
    user_agent TEXT,
    request_method VARCHAR(10), -- GET, POST, PUT, DELETE, PATCH
    request_url TEXT,
    status_code INTEGER, -- HTTP status code
    
    -- Timestamp
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Foreign Key Constraints
    CONSTRAINT fk_audit_logs_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Create indexes
CREATE INDEX idx_audit_logs_user_id ON audit_logs(user_id);
CREATE INDEX idx_audit_logs_action ON audit_logs(action);
CREATE INDEX idx_audit_logs_created_at ON audit_logs(created_at);
CREATE INDEX idx_audit_logs_entity ON audit_logs(entity_type, entity_id);
CREATE INDEX idx_audit_logs_composite_audit ON audit_logs(user_id, action, created_at);
```

**PostgreSQL Data Type Explanation:**

- `INET` - Native IP address type in PostgreSQL
  - Automatically handles both IPv4 and IPv6
  - More efficient than VARCHAR
  - Provides IP-specific functions and operators

---

### 5. Refresh Tokens Table - Complete Schema

```sql
CREATE TABLE refresh_tokens (
    -- Primary Key
    id BIGSERIAL PRIMARY KEY,
    
    -- Foreign Key
    user_id BIGINT NOT NULL UNIQUE,
    
    -- Token Information
    token VARCHAR(500) UNIQUE NOT NULL, -- Base64 encoded refresh token
    expiry_date TIMESTAMP NOT NULL,
    
    -- Timestamp
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- Foreign Key Constraints
    CONSTRAINT fk_refresh_tokens_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Create indexes
CREATE INDEX idx_refresh_tokens_token ON refresh_tokens(token);
CREATE INDEX idx_refresh_tokens_expiry_date ON refresh_tokens(expiry_date);
```

**PostgreSQL Data Type Explanation:**

- `VARCHAR(500)` - Large enough for JWT refresh tokens (typically 200-400 chars)

---

### 6. Alert Rules Table - Complete Schema

```sql
CREATE TABLE alert_rules (
    -- Primary Key
    id BIGSERIAL PRIMARY KEY,
    
    -- Rule Identification
    rule_name VARCHAR(100) UNIQUE NOT NULL,
    description TEXT NOT NULL,
    rule_type VARCHAR(50), -- HIGH_VALUE, RAPID_CONSECUTIVE, etc.
    
    -- Rule Configuration
    default_severity VARCHAR(20) NOT NULL DEFAULT 'MEDIUM' CHECK (default_severity IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    priority INTEGER NOT NULL DEFAULT 1, -- Execution priority (1=highest)
    
    -- Rule Parameters
    threshold_amount NUMERIC(15, 2), -- Amount threshold for triggering
    time_window_minutes INTEGER, -- Time window for pattern detection
    transaction_count_threshold INTEGER, -- Number of transactions to trigger
    
    -- Timestamps
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes
CREATE INDEX idx_alert_rules_rule_name ON alert_rules(rule_name);
CREATE INDEX idx_alert_rules_is_active ON alert_rules(is_active);
CREATE INDEX idx_alert_rules_priority ON alert_rules(priority);
CREATE INDEX idx_alert_rules_rule_type ON alert_rules(rule_type);

-- Create trigger for updated_at
CREATE TRIGGER update_alert_rules_updated_at BEFORE UPDATE
    ON alert_rules FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
```

---

### 7. Transaction Patterns Table - Complete Schema

```sql
CREATE TABLE transaction_patterns (
    -- Primary Key
    id BIGSERIAL PRIMARY KEY,
    
    -- Pattern Information
    account_number VARCHAR(50) NOT NULL,
    pattern_type VARCHAR(50) NOT NULL, -- ROUND_AMOUNTS, STRUCTURING, etc.
    occurrence_count INTEGER NOT NULL DEFAULT 1,
    risk_level INTEGER, -- Calculated risk: 0-100
    
    -- Temporal Data
    first_detected TIMESTAMP,
    last_detected TIMESTAMP,
    
    -- Pattern Details
    pattern_data TEXT, -- JSON or serialized pattern details
    
    -- Timestamp
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes
CREATE INDEX idx_transaction_patterns_account_number ON transaction_patterns(account_number);
CREATE INDEX idx_transaction_patterns_pattern_type ON transaction_patterns(pattern_type);
CREATE INDEX idx_transaction_patterns_risk_level ON transaction_patterns(risk_level);
CREATE INDEX idx_transaction_patterns_last_detected ON transaction_patterns(last_detected);
CREATE INDEX idx_transaction_patterns_composite ON transaction_patterns(account_number, pattern_type, last_detected);
```

---

## 📏 PostgreSQL Data Type Reference Guide

### Numeric Types

| PostgreSQL Type | Size | Range | Use Case |
|-----------------|------|-------|----------|
| `SMALLINT` | 2 bytes | -32,768 to 32,767 | Small numbers |
| `INTEGER` | 4 bytes | -2.1B to 2.1B | Counters, scores, standard integers |
| `BIGINT` | 8 bytes | -9.2E18 to 9.2E18 | Large numbers, foreign keys |
| `BIGSERIAL` | 8 bytes | Auto-increment | Primary keys (replaces AUTO_INCREMENT) |
| `NUMERIC(15,2)` | Variable | Fixed precision | Financial amounts (exact arithmetic) |
| `REAL` | 4 bytes | 6 decimal digits | Approximate (avoid for money) |
| `DOUBLE PRECISION` | 8 bytes | 15 decimal digits | Approximate (avoid for money) |

### String Types

| PostgreSQL Type | Max Size | Use Case |
|-----------------|----------|----------|
| `VARCHAR(n)` | n chars | Usernames, names, codes |
| `CHAR(n)` | n chars | Fixed-length (rarely used) |
| `TEXT` | Unlimited | Descriptions, notes, long text |

### Date/Time Types

| PostgreSQL Type | Format | Use Case |
|-----------------|--------|----------|
| `TIMESTAMP` | YYYY-MM-DD HH:MM:SS | Standard datetime |
| `TIMESTAMPTZ` | With timezone | Timezone-aware datetime |
| `DATE` | YYYY-MM-DD | Date only |
| `TIME` | HH:MM:SS | Time only |
| `INTERVAL` | Duration | Time differences |

### PostgreSQL-Specific Types

| Type | Description | Use Case |
|------|-------------|----------|
| `INET` | IP address | IPv4/IPv6 addresses |
| `CIDR` | Network address | IP ranges |
| `UUID` | Universally unique ID | Distributed systems |
| `JSON/JSONB` | JSON data | Structured documents |
| `ARRAY` | Array of values | Multiple values in one column |
| `BOOLEAN` | TRUE/FALSE | Native boolean (not TINYINT) |

### Key PostgreSQL vs MySQL Differences

| Feature | MySQL | PostgreSQL |
|---------|-------|------------|
| Auto-increment | `AUTO_INCREMENT` | `SERIAL`, `BIGSERIAL` |
| Fixed-point | `DECIMAL(15,2)` | `NUMERIC(15,2)` |
| Enum type | `ENUM('a','b')` | `VARCHAR CHECK` or custom TYPE |
| Boolean | `TINYINT(1)` | Native `BOOLEAN` |
| IP Address | `VARCHAR(45)` | Native `INET` |
| JSON | `JSON` | `JSON` or `JSONB` (binary, faster) |
| Comments | `COMMENT 'text'` | SQL comments `--` |
| Update timestamp | `ON UPDATE CURRENT_TIMESTAMP` | Trigger function |
| Engine | `ENGINE=InnoDB` | Not needed (single engine) |
| Charset | `CHARSET=utf8mb4` | UTF-8 by default |

---

## 🎯 Storage Capacity Estimates

### Record Size Calculations (PostgreSQL)

**Users Table (per record):**

- Fixed overhead: ~40 bytes (PostgreSQL tuple header)
- Data: ~110 bytes
- Variable (names, email): ~150 bytes
- **Total: ~300 bytes per user**

**Transactions Table (per record):**

- Fixed overhead: ~40 bytes
- Data: ~160 bytes
- Variable (descriptions): ~200 bytes
- **Total: ~400 bytes per transaction**

**Alerts Table (per record):**

- Fixed overhead: ~40 bytes
- Data: ~110 bytes
- Variable (notes): ~300 bytes
- **Total: ~450 bytes per alert**

### Capacity Estimates (1 GB Database)

- **Users**: ~3.3 million records
- **Transactions**: ~2.5 million records
- **Alerts**: ~2.2 million records

### Performance Benchmarks (PostgreSQL)

- **Index Size**: ~15-20% of table size (PostgreSQL B-tree indexes)
- **Query Speed**: <30ms for indexed queries
- **Insert Speed**: ~15,000 records/second (bulk COPY)
- **Full-text Search**: Native support with GIN/GiST indexes

---

## 🔧 PostgreSQL-Specific Optimization Tips

### Index Strategy

```sql
-- Composite indexes for common queries
CREATE INDEX idx_transaction_search 
ON transactions(status, transaction_date, amount);

-- Partial index (PostgreSQL-specific) - only index flagged transactions
CREATE INDEX idx_flagged_transactions 
ON transactions(transaction_date, amount) 
WHERE is_flagged = TRUE;

-- Expression index for case-insensitive searches
CREATE INDEX idx_users_username_lower 
ON users(LOWER(username));

-- GIN index for full-text search
CREATE INDEX idx_transactions_description_fts 
ON transactions USING GIN(to_tsvector('english', description));
```

### Partitioning Strategy (for large datasets)

```sql
-- Partition transactions by month (PostgreSQL 10+)
CREATE TABLE transactions (
    id BIGSERIAL,
    transaction_date TIMESTAMP NOT NULL,
    -- other columns...
) PARTITION BY RANGE (transaction_date);

-- Create partitions
CREATE TABLE transactions_2024_10 PARTITION OF transactions
    FOR VALUES FROM ('2024-10-01') TO ('2024-11-01');

CREATE TABLE transactions_2024_11 PARTITION OF transactions
    FOR VALUES FROM ('2024-11-01') TO ('2024-12-01');

CREATE TABLE transactions_2024_12 PARTITION OF transactions
    FOR VALUES FROM ('2024-12-01') TO ('2025-01-01');
```

### PostgreSQL Performance Features

```sql
-- VACUUM for maintaining table health
VACUUM ANALYZE transactions;

-- EXPLAIN ANALYZE for query optimization
EXPLAIN ANALYZE SELECT * FROM transactions WHERE status = 'FLAGGED';

-- Materialized view for dashboard (refresh periodically)
CREATE MATERIALIZED VIEW mv_transaction_stats AS
SELECT 
    DATE(transaction_date) as date,
    COUNT(*) as total_count,
    SUM(amount) as total_amount,
    AVG(risk_score) as avg_risk_score
FROM transactions
GROUP BY DATE(transaction_date);

CREATE INDEX ON mv_transaction_stats(date);

-- Refresh the materialized view
REFRESH MATERIALIZED VIEW mv_transaction_stats;
```

---

## 🔌 API Endpoints

### Authentication Endpoints

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/api/auth/register` | Register new user | No |
| POST | `/api/auth/login` | User login | No |
| POST | `/api/auth/refresh` | Refresh JWT token | Yes |
| POST | `/api/auth/logout` | User logout | Yes |
| GET | `/api/auth/profile` | Get current user profile | Yes |

**Example Request - Login:**

```json
POST /api/auth/login
{
    "username": "john.doe",
    "password": "SecurePass123!"
}
```

**Example Response:**

```json
{
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "type": "Bearer",
    "username": "john.doe",
    "email": "john.doe@bank.com",
    "role": "COMPLIANCE_OFFICER",
    "expiresIn": 86400
}
```

---

### Transaction Endpoints

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/api/transactions` | Create new transaction | Yes |
| GET | `/api/transactions` | Get all transactions (paginated) | Yes |
| GET | `/api/transactions/{id}` | Get transaction by ID | Yes |
| PUT | `/api/transactions/{id}` | Update transaction | Yes (ADMIN) |
| DELETE | `/api/transactions/{id}` | Delete transaction | Yes (ADMIN) |
| GET | `/api/transactions/search` | Search transactions | Yes |
| GET | `/api/transactions/flagged` | Get flagged transactions | Yes |
| GET | `/api/transactions/stats` | Get transaction statistics | Yes |

**Example Request - Create Transaction:**

```json
POST /api/transactions
{
    "transactionType": "TRANSFER",
    "amount": 25000.00,
    "senderAccount": "ACC-123456",
    "receiverAccount": "ACC-789012",
    "senderName": "John Doe",
    "receiverName": "Jane Smith",
    "description": "Business payment",
    "transactionDate": "2025-10-31T10:30:00"
}
```

**Example Response:**

```json
{
    "id": 1,
    "transactionType": "TRANSFER",
    "amount": 25000.00,
    "senderAccount": "ACC-123456",
    "receiverAccount": "ACC-789012",
    "senderName": "John Doe",
    "receiverName": "Jane Smith",
    "description": "Business payment",
    "status": "PENDING",
    "riskScore": 65,
    "transactionDate": "2025-10-31T10:30:00",
    "createdAt": "2025-10-31T10:30:05"
}
```

---

### Alert Endpoints

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/api/alerts` | Get all alerts (paginated) | Yes |
| GET | `/api/alerts/{id}` | Get alert by ID | Yes |
| PUT | `/api/alerts/{id}/assign` | Assign alert to officer | Yes (ADMIN/OFFICER) |
| PUT | `/api/alerts/{id}/status` | Update alert status | Yes |
| POST | `/api/alerts/{id}/investigate` | Add investigation notes | Yes |
| GET | `/api/alerts/stats` | Get alert statistics | Yes |
| GET | `/api/alerts/critical` | Get critical alerts | Yes |

**Example Request - Update Alert Status:**

```json
PUT /api/alerts/5/status
{
    "status": "RESOLVED",
    "investigationNotes": "Verified as legitimate business transaction. Customer documentation reviewed."
}
```

---

### User Management Endpoints

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/api/users` | Get all users | Yes (ADMIN) |
| GET | `/api/users/{id}` | Get user by ID | Yes (ADMIN) |
| PUT | `/api/users/{id}` | Update user | Yes (ADMIN) |
| DELETE | `/api/users/{id}` | Delete user | Yes (ADMIN) |
| PUT | `/api/users/{id}/activate` | Activate user | Yes (ADMIN) |
| PUT | `/api/users/{id}/deactivate` | Deactivate user | Yes (ADMIN) |

---

### Report Endpoints

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| GET | `/api/reports/daily` | Daily transaction report | Yes |
| GET | `/api/reports/monthly` | Monthly summary report | Yes |
| GET | `/api/reports/alerts` | Alert analysis report | Yes |
| GET | `/api/reports/export/pdf` | Export report as PDF | Yes |
| GET | `/api/reports/export/excel` | Export report as Excel | Yes |

---

## ⚡ Features & Functionality

### 1. Transaction Processing

- **Real-time Processing**: Transactions are processed and validated immediately
- **Multi-currency Support**: Handle different currencies with conversion
- **Batch Processing**: Import multiple transactions via CSV/Excel
- **Transaction History**: Complete audit trail of all transactions
- **Status Tracking**: Track transaction lifecycle from pending to completed

### 2. Alert Generation System

**Automatic Alert Rules:**

#### Rule 1: High-Value Transaction

- **Trigger**: Transaction amount > $10,000
- **Severity**: Medium to High (based on amount)
- **Description**: "High-value transaction detected"

#### Rule 2: Rapid Consecutive Transactions

- **Trigger**: More than 5 transactions from same account within 1 hour
- **Severity**: High
- **Description**: "Unusual transaction frequency detected"

#### Rule 3: Round Amount Pattern

- **Trigger**: Multiple transactions with round amounts (e.g., $10,000, $5,000)
- **Severity**: Medium
- **Description**: "Suspicious round-amount pattern detected"

#### Rule 4: Structuring Detection

- **Trigger**: Multiple transactions just below reporting threshold ($9,999)
- **Severity**: Critical
- **Description**: "Potential structuring/smurfing detected"

#### Rule 5: Dormant Account Activity

- **Trigger**: Sudden large transaction from previously inactive account
- **Severity**: High
- **Description**: "Dormant account activity detected"

#### Rule 6: Geographic Anomaly

- **Trigger**: Transactions from unusual locations
- **Severity**: Medium
- **Description**: "Geographic anomaly detected"

#### Rule 7: Velocity Check

- **Trigger**: Cumulative transaction amount > $50,000 in 24 hours
- **Severity**: Critical
- **Description**: "High velocity transaction pattern detected"

### 3. Risk Scoring Algorithm

```
Risk Score Calculation:
Base Score = 0

+ Amount Factor:
  - < $1,000: +5
  - $1,000 - $5,000: +10
  - $5,000 - $10,000: +20
  - $10,000 - $50,000: +40
  - > $50,000: +60

+ Frequency Factor:
  - 1-2 transactions/day: +0
  - 3-5 transactions/day: +10
  - 6-10 transactions/day: +25
  - > 10 transactions/day: +40

+ Pattern Factor:
  - Round amounts: +15
  - Just below threshold: +30
  - Dormant account: +25
  - Geographic anomaly: +20

Total Risk Score: 0-100
- 0-25: Low Risk (Green)
- 26-50: Medium Risk (Yellow)
- 51-75: High Risk (Orange)
- 76-100: Critical Risk (Red)
```

### 4. Dashboard Features

- **Real-time Metrics**:
  - Total transactions today
  - Active alerts count
  - Critical alerts requiring attention
  - Total transaction value
  - Average transaction amount

- **Visual Charts**:
  - Transaction volume over time (line chart)
  - Transaction type distribution (pie chart)
  - Alert severity breakdown (bar chart)
  - Risk score distribution (histogram)
  - Top 10 high-risk accounts (table)

- **Quick Actions**:
  - View pending investigations
  - Assign alerts to officers
  - Generate instant reports
  - Export data

### 5. Investigation Workflow

1. **Alert Created**: System automatically generates alert
2. **Assignment**: Admin/supervisor assigns to compliance officer
3. **Investigation**: Officer reviews transaction details, adds notes
4. **Request Information**: Officer can request additional documentation
5. **Resolution**: Mark as resolved or escalate
6. **Reporting**: Generate compliance report for regulators

---

## 🔐 Security Implementation

### 1. Authentication Flow

```
User Login Request
      ↓
Validate Credentials
      ↓
Generate JWT Token (Expires in 24 hours)
      ↓
Return Token + User Info
      ↓
Client Stores Token (sessionStorage/localStorage)
      ↓
Include Token in Authorization Header for API Requests
      ↓
Backend Validates Token on Each Request
```

### 2. JWT Token Structure

```json
{
  "header": {
    "alg": "HS256",
    "typ": "JWT"
  },
  "payload": {
    "sub": "john.doe",
    "userId": 1,
    "role": "COMPLIANCE_OFFICER",
    "iat": 1698753600,
    "exp": 1698840000
  },
  "signature": "HMACSHA256(...)"
}
```

### 3. Role-Based Access Control (RBAC)

| Role | Permissions |
|------|-------------|
| **ADMIN** | Full system access, user management, configuration |
| **COMPLIANCE_OFFICER** | View/investigate alerts, update transaction status, generate reports |
| **AUDITOR** | Read-only access to all transactions and reports |
| **USER** | Create transactions, view own transactions |

### 4. Security Best Practices Implemented

- ✅ Password hashing using BCrypt
- ✅ JWT token-based authentication
- ✅ HTTPS/TLS encryption (production)
- ✅ SQL injection prevention (JPA/Hibernate)
- ✅ XSS protection (Angular sanitization)
- ✅ CSRF protection (Spring Security)
- ✅ Rate limiting on login endpoint
- ✅ Account lockout after failed login attempts
- ✅ Audit logging of all sensitive operations
- ✅ Session timeout (30 minutes inactivity)

---

## 📅 Implementation Roadmap

### Phase 1: Core Backend (Week 1-2)

- ✅ Project setup with Spring Initializr
- ✅ Database design and creation
- ✅ Entity classes (User, Transaction, Alert)
- ✅ Repository layer
- ✅ Basic CRUD services
- ✅ JWT authentication implementation
- ✅ Basic REST API controllers

### Phase 2: Business Logic (Week 3)

- ✅ Alert generation engine
- ✅ Risk scoring algorithm
- ✅ Transaction validation rules
- ✅ Email notification service (optional)
- ✅ Exception handling
- ✅ Unit tests

### Phase 3: Frontend Setup (Week 4)

- ✅ Angular project setup
- ✅ Authentication module (login/register)
- ✅ Routing configuration
- ✅ HTTP interceptor for JWT
- ✅ Shared components (header, sidebar, footer)
- ✅ UI design with Angular Material

### Phase 4: Frontend Features (Week 5-6)

- ✅ Dashboard with charts
- ✅ Transaction management pages
- ✅ Alert management pages
- ✅ User management (admin)
- ✅ Search and filter functionality
- ✅ Pagination implementation
- ✅ Form validation

### Phase 5: Advanced Features (Week 7)

- ✅ Report generation
- ✅ Export to PDF/Excel
- ✅ Real-time notifications (WebSocket - optional)
- ✅ Advanced search with filters
- ✅ Data visualization improvements

### Phase 6: Testing & Deployment (Week 8)

- ✅ Integration testing
- ✅ End-to-end testing
- ✅ Performance optimization
- ✅ Security audit
- ✅ Docker containerization
- ✅ Deployment to cloud (AWS/Azure)
- ✅ Documentation

---

## 🎯 Key Learning Outcomes

By building this project, you will demonstrate:

### Backend Skills

1. ✅ RESTful API design
2. ✅ Spring Boot application development
3. ✅ Spring Security & JWT authentication
4. ✅ JPA/Hibernate ORM
5. ✅ Database design and optimization
6. ✅ Business logic implementation
7. ✅ Exception handling
8. ✅ Service layer architecture

### Frontend Skills

1. ✅ Angular component architecture
2. ✅ Reactive forms
3. ✅ HTTP client and API integration
4. ✅ State management
5. ✅ Data visualization
6. ✅ Responsive design
7. ✅ Authentication flow

### Domain Knowledge

1. ✅ Financial systems
2. ✅ Compliance and AML concepts
3. ✅ Fraud detection patterns
4. ✅ Risk management

---

## 📚 Additional Resources

### Documentation to Study

1. **Spring Boot**: <https://spring.io/guides>
2. **Spring Security**: <https://spring.io/guides/topicals/spring-security-architecture>
3. **Angular**: <https://angular.dev/>
4. **JWT**: <https://jwt.io/introduction>
5. **AML Regulations**: Basic understanding of anti-money laundering

### GitHub Repositories (for reference)

- Spring Boot + JWT examples
- Angular Material dashboard templates
- Financial application examples

---

## 🚀 Next Steps

1. **Set up the project** using Spring Initializr (as guided earlier)
2. **Create the database** schema using the SQL scripts provided
3. **Implement backend** entities, repositories, services, controllers
4. **Test APIs** using Postman
5. **Build Angular frontend** and integrate with backend
6. **Add features incrementally** following the roadmap
7. **Deploy and showcase** on GitHub with good README

---

## 💡 Interview Talking Points

When presenting this project:

1. **Business Value**: "This system helps banks comply with AML regulations and detect fraud early"
2. **Technical Challenges**: "Implemented real-time alert generation using complex rule engine"
3. **Scalability**: "Designed with microservices principles for future scaling"
4. **Security**: "Implemented JWT authentication and role-based access control"
5. **Best Practices**: "Used DTO pattern, service layer, and proper exception handling"

---

**Document Version**: 1.0  
**Last Updated**: October 31, 2025  
**Author**: Prepared for Interview Preparation

---

## Questions to Expect in Interview

1. **"Walk me through your project"**
   - Start with business problem → your solution → technical implementation

2. **"What challenges did you face?"**
   - Talk about implementing alert rules, JWT security, real-time updates

3. **"How did you handle security?"**
   - Explain JWT, password hashing, RBAC, Spring Security

4. **"How would you scale this system?"**
   - Discuss microservices, load balancing, database optimization

5. **"Why did you choose these technologies?"**
   - Spring Boot for rapid development, Angular for rich UI, MySQL for reliability

---

Good luck with your interviews! 🎉
