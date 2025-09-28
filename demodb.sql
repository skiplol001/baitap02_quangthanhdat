-- T?o database 
CREATE DATABASE demodb;
GO

USE demodb;
GO

-- T?o table users
CREATE TABLE users (
  id INT IDENTITY(1,1) PRIMARY KEY,
  name NVARCHAR(150) NOT NULL,
  password NVARCHAR(150) NOT NULL,
  email NVARCHAR(150) NULL,
  country NVARCHAR(100) NULL
);
GO