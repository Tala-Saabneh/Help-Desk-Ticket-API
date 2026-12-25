
-- Help Desk Ticket API
-- SQL Server Database Schema

IF DB_ID('helpdesk_db') IS NULL
BEGIN
    CREATE DATABASE helpdesk_db;
END;
GO

USE helpdesk_db;
GO

-- Users table
IF OBJECT_ID('dbo.users', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.users (
        id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
        email VARCHAR(255) NULL,
        name VARCHAR(255) NULL,
        role VARCHAR(255) NULL
    );
END;
GO

-- Tickets table
IF OBJECT_ID('dbo.tickets', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.tickets (
        id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
        created_at DATETIME2(7) NULL,
        description VARCHAR(255) NULL,
        due_at DATETIME2(7) NULL,
        priority VARCHAR(255) NULL,
        status VARCHAR(255) NULL,
        title VARCHAR(255) NULL,
        agent_id BIGINT NULL,
        requester_id BIGINT NOT NULL,

        CONSTRAINT FK_tickets_agent
            FOREIGN KEY (agent_id)
            REFERENCES dbo.users(id),

        CONSTRAINT FK_tickets_requester
            FOREIGN KEY (requester_id)
            REFERENCES dbo.users(id)
    );
END;
GO
