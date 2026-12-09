CREATE TABLE categories (
    id          INT IDENTITY(1,1) NOT NULL CONSTRAINT pk_categories PRIMARY KEY,
    name        NVARCHAR(100)     NOT NULL,
    description NVARCHAR(255)     NULL,
    url_key     NVARCHAR(150)     NULL,
    status      CHAR(1)           NOT NULL CONSTRAINT df_categories_status DEFAULT 'A',
    created_at  DATETIME          NOT NULL CONSTRAINT df_categories_created_at DEFAULT GETDATE(),
    updated_at  DATETIME          NULL
);
