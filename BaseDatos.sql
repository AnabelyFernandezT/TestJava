
-- =============================================
-- DATABASE CREATION
-- =============================================

-- Drop database if exists (use with caution)
IF DB_ID('BankTest') IS NOT NULL
BEGIN
    ALTER DATABASE BankTest SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE BankTest;
END
GO

-- Create the database
CREATE DATABASE BankTest
ON PRIMARY 
(
    NAME = N'BankTest',
    FILENAME = N'C:\Program Files\Microsoft SQL Server\MSSQL17.MSSQLSERVER\MSSQL\DATA\BankTest.mdf',
    SIZE = 10MB,
    MAXSIZE = UNLIMITED,
    FILEGROWTH = 10MB
)
LOG ON 
(
    NAME = N'BankTest_log',
    FILENAME = N'C:\Program Files\Microsoft SQL Server\MSSQL17.MSSQLSERVER\MSSQL\DATA\BankTest_log.ldf',
    SIZE = 5MB,
    MAXSIZE = 2GB,
    FILEGROWTH = 5MB
);
GO


USE BankTest;
GO

-- =============================================
-- CATALOG TABLES
-- =============================================

-- Create Account_Type catalog table
CREATE TABLE dbo.Account_Type (
    acount_type_id BIGINT IDENTITY(1,1) PRIMARY KEY,
    description NVARCHAR(50) NOT NULL UNIQUE
);
GO

-- Create Movement_Type catalog table
CREATE TABLE dbo.Movement_Type (
    movement_type_id BIGINT IDENTITY(1,1) PRIMARY KEY,
    description NVARCHAR(50) NOT NULL UNIQUE
);
GO

-- =============================================
-- MAIN TABLES
-- =============================================

-- Create Customer table (Users/Clients)
CREATE TABLE dbo.Customer (
    customer_id BIGINT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(100) NOT NULL,
    address NVARCHAR(200) NOT NULL,
    phone NVARCHAR(20) NOT NULL,
    password NVARCHAR(100) NOT NULL,
    status BIT NOT NULL DEFAULT 1,
    CONSTRAINT CK_Customer_Name_NotEmpty CHECK (LTRIM(RTRIM(name)) <> ''),
    CONSTRAINT CK_Customer_Phone_NotEmpty CHECK (LTRIM(RTRIM(phone)) <> '')
);
GO

-- Create index on customer name for faster searches
CREATE NONCLUSTERED INDEX IX_Customer_Name ON dbo.Customer(name);
GO

-- Create Account table
CREATE TABLE dbo.Account (
    account_id BIGINT IDENTITY(1,1) PRIMARY KEY,
    account_number NVARCHAR(20) NOT NULL,
    account_type BIGINT NOT NULL,
    initial_balance DECIMAL(18,2) NOT NULL DEFAULT 0,
    status BIT NOT NULL DEFAULT 1,
    customer_id BIGINT NOT NULL,
    created_date DATETIME NOT NULL DEFAULT GETDATE(),
    CONSTRAINT UK_Account_Number UNIQUE (account_number),
    CONSTRAINT FK_Account_Customer FOREIGN KEY (customer_id) 
        REFERENCES dbo.Customer(customer_id),
    CONSTRAINT FK_Account_AccountType FOREIGN KEY (account_type) 
        REFERENCES dbo.Account_Type(acount_type_id),
    CONSTRAINT CK_Account_InitialBalance_NonNegative CHECK (initial_balance >= 0)
);
GO

-- Create indexes for better performance
CREATE NONCLUSTERED INDEX IX_Account_Customer ON dbo.Account(customer_id);
CREATE NONCLUSTERED INDEX IX_Account_Type ON dbo.Account(account_type);
GO

-- Create Movement table (Transactions)
CREATE TABLE dbo.Movement (
    movement_id BIGINT IDENTITY(1,1) PRIMARY KEY,
    movement_date DATETIME NOT NULL DEFAULT GETDATE(),
    movement_type BIGINT NOT NULL,
    amount DECIMAL(18,2) NOT NULL,
    balance DECIMAL(18,2) NOT NULL,
    account_id BIGINT NOT NULL,
    description NVARCHAR(200) NULL,
    CONSTRAINT FK_Movement_Account FOREIGN KEY (account_id) 
        REFERENCES dbo.Account(account_id),
    CONSTRAINT FK_Movement_MovementType FOREIGN KEY (movement_type) 
        REFERENCES dbo.Movement_Type(movement_type_id),
    CONSTRAINT CK_Movement_Amount_Positive CHECK (amount > 0)
);
GO

-- Create indexes for better query performance
CREATE NONCLUSTERED INDEX IX_Movement_Account ON dbo.Movement(account_id);
CREATE NONCLUSTERED INDEX IX_Movement_Date ON dbo.Movement(movement_date);
CREATE NONCLUSTERED INDEX IX_Movement_Type ON dbo.Movement(movement_type);
GO

-- =============================================
-- INSERT CATALOG DATA
-- =============================================

-- Insert Account Types
INSERT INTO dbo.Account_Type (description) VALUES 
('Ahorros'),
('Corriente');
GO

-- Insert Movement Types
INSERT INTO dbo.Movement_Type (description) VALUES 
('Debito'),
('Credito');
GO

-- =============================================
-- INSERT SAMPLE DATA
-- =============================================

-- Insert sample customers
INSERT INTO dbo.Customer (name, address, phone, password, status) VALUES 
('Jose Lema', 'Otavalo sn y principal', '098254785', '1234', 1),
('Marianela Montalvo', 'Amazonas y NNUU', '097548965', '5678', 1),
('Juan Osorio', '13 junio y Equinoccial', '098874587', '1245', 1);
GO

-- Insert sample accounts
INSERT INTO dbo.Account (account_number, account_type, initial_balance, status, customer_id) VALUES 
('478758', 1, 2000.00, 1, 1),  -- Jose Lema - SAVINGS
('225487', 2, 100.00, 1, 2),   -- Marianela Montalvo - CURRENT
('495878', 1, 0.00, 1, 3),     -- Juan Osorio - SAVINGS
('496825', 2, 540.00, 1, 2);   -- Marianela Montalvo - CURRENT (second account)
GO

-- Insert sample movements
-- Movements for Jose Lema's account (478758)
INSERT INTO dbo.Movement (movement_date, movement_type, amount, balance, account_id, description) VALUES 
('2023-01-15', 1, 575.00, 1425.00, 1, 'Retiro ATM'),            -- Debito
('2023-02-20', 2, 1000.00, 2425.00, 1, 'Depósito en efectivo'), -- Credito
('2023-03-10', 1, 200.00, 2225.00, 1, 'Pago servicios');        -- Debito

-- Movements for Marianela Montalvo's accounts (225487 and 496825)
INSERT INTO dbo.Movement (movement_date, movement_type, amount, balance, account_id, description) VALUES 
('2023-01-10', 2, 600.00, 700.00, 2, 'Depósito cheque'),        -- Credito
('2023-02-15', 1, 150.00, 550.00, 2, 'Retiro ventanilla'),      -- Debito
('2023-01-20', 1, 540.00, 0.00, 4, 'Retiro total');             -- Debito

-- Movements for Juan Osorio's account (495878)
INSERT INTO dbo.Movement (movement_date, movement_type, amount, balance, account_id, description) VALUES 
('2023-01-05', 2, 150.00, 150.00, 3, 'Depósito inicial'),       -- Credito
('2023-02-10', 2, 300.00, 450.00, 3, 'Transferencia recibida'); -- Credito
GO

-- =============================================
-- STORED PROCEDURES
-- =============================================

-- Stored procedure to insert new accounts with validations
CREATE PROCEDURE dbo.usp_InsertAccount
    @account_number NVARCHAR(20),
    @account_type BIGINT,
    @initial_balance DECIMAL(18,2),
    @status BIT,
    @customer_id BIGINT,
    @success BIT OUTPUT,
    @message NVARCHAR(500) OUTPUT
AS
BEGIN
    SET NOCOUNT ON;
    
    -- Initialize output parameters
    SET @success = 0;
    SET @message = '';
    
    -- Start transaction
    BEGIN TRANSACTION;
    
    BEGIN TRY
        -- Validation 1: Check if customer exists
        IF NOT EXISTS (SELECT 1 FROM dbo.Customer WHERE customer_id = @customer_id)
        BEGIN
            SET @message = 'Error: Customer ID ' + CAST(@customer_id AS NVARCHAR(20)) + ' does not exist.';
            ROLLBACK TRANSACTION;
            SELECT @success AS success, @message AS message;
            RETURN;
        END
        
        -- Validation 2: Check if customer is active
        IF EXISTS (SELECT 1 FROM dbo.Customer WHERE customer_id = @customer_id AND status = 0)
        BEGIN
            SET @message = 'Error: Customer ID ' + CAST(@customer_id AS NVARCHAR(20)) + ' is inactive.';
            ROLLBACK TRANSACTION;
            SELECT @success AS success, @message AS message;
            RETURN;
        END
        
        -- Validation 3: Check if account number already exists
        IF EXISTS (SELECT 1 FROM dbo.Account WHERE account_number = @account_number)
        BEGIN
            SET @message = 'Error: Account number ' + @account_number + ' already exists.';
            ROLLBACK TRANSACTION;
            SELECT @success AS success, @message AS message;
            RETURN;
        END
        
        -- Validation 4: Validate account type exists
        IF NOT EXISTS (SELECT 1 FROM dbo.Account_Type WHERE acount_type_id = @account_type)
        BEGIN
            SET @message = 'Error: Invalid account type ID.';
            ROLLBACK TRANSACTION;
            SELECT @success AS success, @message AS message;
            RETURN;
        END
        
        -- Validation 5: Validate initial balance (must be >= 0)
        IF @initial_balance < 0
        BEGIN
            SET @message = 'Error: Initial balance cannot be negative.';
            ROLLBACK TRANSACTION;
            SELECT @success AS success, @message AS message;
            RETURN;
        END
        
        -- Validation 6: Validate account number is not empty
        IF @account_number IS NULL OR LTRIM(RTRIM(@account_number)) = ''
        BEGIN
            SET @message = 'Error: Account number cannot be empty.';
            ROLLBACK TRANSACTION;
            SELECT @success AS success, @message AS message;
            RETURN;
        END
        
        -- Insert the new account
        INSERT INTO dbo.Account (account_number, account_type, initial_balance, status, customer_id)
        VALUES (@account_number, @account_type, @initial_balance, @status, @customer_id);
        
        -- Set success output
        SET @success = 1;
        SET @message = 'Account created successfully. Account ID: ' + CAST(SCOPE_IDENTITY() AS NVARCHAR(20));
        
        -- Commit transaction if all validations pass
        COMMIT TRANSACTION;
        
        -- Return success result
        SELECT @success AS success, @message AS message;
            
    END TRY
    BEGIN CATCH
        -- Rollback transaction on error
        IF @@TRANCOUNT > 0
        BEGIN
            ROLLBACK TRANSACTION;
        END
        
        -- Set error output
        SET @success = 0;
        SET @message = 'Error: ' + ERROR_MESSAGE() + ' (Line: ' + CAST(ERROR_LINE() AS NVARCHAR(10)) + ')';
        
        -- Return error result
        SELECT @success AS success, @message AS message;
        
    END CATCH
END;
GO

-- Stored procedure to generate account statement report
CREATE PROCEDURE dbo.usp_GetAccountStatementReport
    @customer_id BIGINT,
    @start_date VARCHAR(50),
    @end_date VARCHAR(50)
AS
BEGIN
    SET NOCOUNT ON;
    
    -- Declare datetime variables for converted dates
    DECLARE @start_datetime DATETIME;
    DECLARE @end_datetime DATETIME;
    
    -- Convert string dates to datetime with explicit format
    BEGIN TRY
        SET @start_datetime = CONVERT(DATETIME, @start_date, 120);
        SET @end_datetime = CONVERT(DATETIME, @end_date, 120);
    END TRY
    BEGIN CATCH
        SELECT 
            0 AS success, 
            'Error: Invalid date format. Use YYYY-MM-DD or YYYYMMDD format.' AS message;
        RETURN;
    END CATCH
    
    -- Validate customer exists
    IF NOT EXISTS (SELECT 1 FROM dbo.Customer WHERE customer_id = @customer_id)
    BEGIN
        SELECT 
            0 AS success, 
            'Error: Customer ID ' + CAST(@customer_id AS NVARCHAR(20)) + ' does not exist.' AS message;
        RETURN;
    END
    
    -- Validate date range
    IF @start_datetime > @end_datetime
    BEGIN
        SELECT 
            0 AS success, 
            'Error: Start date cannot be greater than end date.' AS message;
        RETURN;
    END;
    
    WITH AccountBalances AS (
        SELECT 
            m.account_id,
            m.balance
        FROM dbo.Movement m
        INNER JOIN (
            SELECT 
                account_id, 
                MAX(movement_id) AS max_movement_id
            FROM dbo.Movement
            GROUP BY account_id
        ) latest ON m.account_id = latest.account_id 
            AND m.movement_id = latest.max_movement_id
    )
    -- Generate comprehensive account statement report
    SELECT 
        -- Customer Information
        c.customer_id,
        c.name AS customer_name,
        c.address,
        c.phone,
        -- Account Information
        a.account_id,
        a.account_number,
        at.description AS account_type,
        a.initial_balance,
        ISNULL(ab.balance, a.initial_balance) AS current_balance,
        CASE WHEN a.status = 1 THEN 'Active' ELSE 'Inactive' END AS account_status,
        -- Movement Information
        m.movement_id,
        m.movement_date,
        mt.description AS movement_type,
        m.amount,
        m.balance AS balance_after_movement,
        m.description AS movement_description
    FROM dbo.Customer c
    INNER JOIN dbo.Account a ON c.customer_id = a.customer_id
    INNER JOIN dbo.Account_Type at ON a.account_type = at.acount_type_id
    LEFT JOIN AccountBalances ab ON a.account_id = ab.account_id
    LEFT JOIN dbo.Movement m ON a.account_id = m.account_id
        AND m.movement_date >= @start_datetime
        AND m.movement_date < DATEADD(DAY, 1, @end_datetime)
    LEFT JOIN dbo.Movement_Type mt ON m.movement_type = mt.movement_type_id
    WHERE c.customer_id = @customer_id
    ORDER BY a.account_number, m.movement_date DESC, m.movement_id DESC;
        
END;
GO
