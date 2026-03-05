-- Execute these scripts in SQLPlus as C##ragendhu (after connecting to ORCLPDB1 or FREEPDB1 if required)

-- Drop Sequences if they exist
BEGIN
  EXECUTE IMMEDIATE 'DROP SEQUENCE admin_seq';
EXCEPTION
  WHEN OTHERS THEN
    IF SQLCODE != -2289 THEN RAISE; END IF;
END;
/
BEGIN
  EXECUTE IMMEDIATE 'DROP SEQUENCE customer_seq';
EXCEPTION
  WHEN OTHERS THEN
    IF SQLCODE != -2289 THEN RAISE; END IF;
END;
/
BEGIN
  EXECUTE IMMEDIATE 'DROP SEQUENCE vehicle_seq';
EXCEPTION
  WHEN OTHERS THEN
    IF SQLCODE != -2289 THEN RAISE; END IF;
END;
/
BEGIN
  EXECUTE IMMEDIATE 'DROP SEQUENCE service_seq';
EXCEPTION
  WHEN OTHERS THEN
    IF SQLCODE != -2289 THEN RAISE; END IF;
END;
/
BEGIN
  EXECUTE IMMEDIATE 'DROP SEQUENCE order_seq';
EXCEPTION
  WHEN OTHERS THEN
    IF SQLCODE != -2289 THEN RAISE; END IF;
END;
/
BEGIN
  EXECUTE IMMEDIATE 'DROP SEQUENCE order_detail_seq';
EXCEPTION
  WHEN OTHERS THEN
    IF SQLCODE != -2289 THEN RAISE; END IF;
END;
/

-- Drop Tables if they exist (child tables first due to FK constraints)
BEGIN EXECUTE IMMEDIATE 'DROP TABLE Order_Details CASCADE CONSTRAINTS'; EXCEPTION WHEN OTHERS THEN IF SQLCODE != -942 THEN RAISE; END IF; END; /
BEGIN EXECUTE IMMEDIATE 'DROP TABLE Orders CASCADE CONSTRAINTS'; EXCEPTION WHEN OTHERS THEN IF SQLCODE != -942 THEN RAISE; END IF; END; /
BEGIN EXECUTE IMMEDIATE 'DROP TABLE Service CASCADE CONSTRAINTS'; EXCEPTION WHEN OTHERS THEN IF SQLCODE != -942 THEN RAISE; END IF; END; /
BEGIN EXECUTE IMMEDIATE 'DROP TABLE Vehicle CASCADE CONSTRAINTS'; EXCEPTION WHEN OTHERS THEN IF SQLCODE != -942 THEN RAISE; END IF; END; /
BEGIN EXECUTE IMMEDIATE 'DROP TABLE Customer CASCADE CONSTRAINTS'; EXCEPTION WHEN OTHERS THEN IF SQLCODE != -942 THEN RAISE; END IF; END; /
BEGIN EXECUTE IMMEDIATE 'DROP TABLE AdminUsers CASCADE CONSTRAINTS'; EXCEPTION WHEN OTHERS THEN IF SQLCODE != -942 THEN RAISE; END IF; END; /

-- Create Sequences
CREATE SEQUENCE admin_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE customer_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE vehicle_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE service_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE order_seq START WITH 1 INCREMENT BY 1;
CREATE SEQUENCE order_detail_seq START WITH 1 INCREMENT BY 1;

-- NOTE: old AdminUsers table is no longer used for login, but we keep the definition for backward compatibility if needed.
-- You can drop it in production once all accounts migrated.
CREATE TABLE AdminUsers (
    user_id NUMBER PRIMARY KEY,
    username VARCHAR2(100) UNIQUE NOT NULL,
    password VARCHAR2(255) NOT NULL
);

-- Insert Default Admin (optional)
INSERT INTO AdminUsers (user_id, username, password) VALUES (admin_seq.NEXTVAL, 'admin', 'admin123');

-- Create Customer Table (contains both customers and service centre users)
CREATE TABLE Customer (
    customer_id NUMBER PRIMARY KEY,
    name VARCHAR2(100) NOT NULL,
    phone VARCHAR2(20) NOT NULL,
    email VARCHAR2(100),
    address VARCHAR2(255),
    username VARCHAR2(100) UNIQUE,
    password VARCHAR2(255),
    user_type VARCHAR2(20) CHECK (user_type IN ('CUSTOMER','SERVICE'))
);

-- Example service account
INSERT INTO Customer (customer_id, name, phone, email, address, username, password, user_type)
VALUES (customer_seq.NEXTVAL, 'Service Admin', '0000000000', 'service@example.com', 'Head Office', 'service', 'service123', 'SERVICE');

-- sample customer for testing
INSERT INTO Customer (customer_id, name, phone, email, address, username, password, user_type)
VALUES (customer_seq.NEXTVAL, 'John Doe', '1234567890', 'john@example.com', '123 Main St', 'johnd', 'pass123', 'CUSTOMER');

-- ALTER TABLE statements that would be used to update an existing schema:
-- ALTER TABLE Customer ADD (username VARCHAR2(50) UNIQUE, password VARCHAR2(100), user_type VARCHAR2(20));
-- ALTER TABLE Customer ADD CONSTRAINT ck_user_type CHECK (user_type IN ('CUSTOMER','SERVICE'));

-- Create Vehicle Table
CREATE TABLE Vehicle (
    vehicle_id NUMBER PRIMARY KEY,
    customer_id NUMBER NOT NULL,
    vehicle_type VARCHAR2(50),
    brand VARCHAR2(50) NOT NULL,
    model VARCHAR2(50) NOT NULL,
    year NUMBER(4),
    CONSTRAINT fk_vehicle_customer FOREIGN KEY (customer_id) REFERENCES Customer(customer_id) ON DELETE CASCADE
);

-- Create Service Table
CREATE TABLE Service (
    service_id NUMBER PRIMARY KEY,
    service_name VARCHAR2(100) NOT NULL,
    service_description VARCHAR2(500),
    price NUMBER(10, 2) NOT NULL
);

-- Create Orders Table
CREATE TABLE Orders (
    order_id NUMBER PRIMARY KEY,
    customer_id NUMBER NOT NULL,
    vehicle_id NUMBER NOT NULL,
    order_date DATE DEFAULT SYSDATE NOT NULL,
    total_amount NUMBER(12, 2) DEFAULT 0,
    CONSTRAINT fk_order_customer FOREIGN KEY (customer_id) REFERENCES Customer(customer_id) ON DELETE CASCADE,
    CONSTRAINT fk_order_vehicle FOREIGN KEY (vehicle_id) REFERENCES Vehicle(vehicle_id) ON DELETE CASCADE
);

-- Create Order_Details Table
CREATE TABLE Order_Details (
    order_detail_id NUMBER PRIMARY KEY,
    order_id NUMBER NOT NULL,
    service_id NUMBER NOT NULL,
    quantity NUMBER DEFAULT 1 NOT NULL,
    subtotal NUMBER(10, 2) NOT NULL,
    CONSTRAINT fk_detail_order FOREIGN KEY (order_id) REFERENCES Orders(order_id) ON DELETE CASCADE,
    CONSTRAINT fk_detail_service FOREIGN KEY (service_id) REFERENCES Service(service_id) ON DELETE CASCADE
);

COMMIT;
