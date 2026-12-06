 
 
CREATE DATABASE IF NOT EXISTS unifind_db
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE unifind_db;

CREATE TABLE IF NOT EXISTS reports (
  id            BIGINT        NOT NULL AUTO_INCREMENT,
  type          ENUM('LOST','FOUND')              NOT NULL,
  title         VARCHAR(100)  NOT NULL,
  category      VARCHAR(50)   NOT NULL,
  description   VARCHAR(1000) NOT NULL,
  location      VARCHAR(100)  NOT NULL,
  incident_date DATE          NOT NULL,
  reporter_name VARCHAR(100)  NOT NULL,
  contact_email VARCHAR(150)  NOT NULL,
  contact_phone VARCHAR(20)   NULL,
  status        ENUM('OPEN','MATCHED','RESOLVED') NOT NULL DEFAULT 'OPEN',
  created_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT chk_reports_title CHECK (CHAR_LENGTH(title) >= 3),
  INDEX idx_reports_type (type),
  INDEX idx_reports_status (status),
  INDEX idx_reports_category (category),
  INDEX idx_reports_date (incident_date)
) ENGINE=InnoDB;
