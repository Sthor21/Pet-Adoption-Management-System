-- PawPath Pet Adoption System - Database Initialization
-- This runs automatically when MySQL container starts for the first time

CREATE DATABASE IF NOT EXISTS security_db;
CREATE DATABASE IF NOT EXISTS petadoption;
CREATE DATABASE IF NOT EXISTS medical_service_db;
CREATE DATABASE IF NOT EXISTS adoption_db;
CREATE DATABASE IF NOT EXISTS adopter_db;

-- Grant full access to root
GRANT ALL PRIVILEGES ON security_db.* TO 'root'@'%';
GRANT ALL PRIVILEGES ON petadoption.* TO 'root'@'%';
GRANT ALL PRIVILEGES ON medical_service_db.* TO 'root'@'%';
GRANT ALL PRIVILEGES ON adoption_db.* TO 'root'@'%';
GRANT ALL PRIVILEGES ON adopter_db.* TO 'root'@'%';

FLUSH PRIVILEGES;