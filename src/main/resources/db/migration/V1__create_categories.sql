-- Baseline: the table may already exist in environments created before Flyway.
IF OBJECT_ID('dbo.categories', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.categories (
        id          INT IDENTITY(1,1) PRIMARY KEY,
        name        NVARCHAR(100) NOT NULL,
        description NVARCHAR(255) NULL,
        url_key     NVARCHAR(120) NULL,
        status      CHAR(1)       NOT NULL CONSTRAINT df_categories_status DEFAULT 'A',
        created_at  DATETIME      NOT NULL CONSTRAINT df_categories_created_at DEFAULT GETDATE(),
        updated_at  DATETIME      NULL
    );
END
