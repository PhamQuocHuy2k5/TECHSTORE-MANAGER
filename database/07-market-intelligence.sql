-- TECHSTORE MANAGER V3.3: OPTIONAL DEMOGRAPHIC CONSENT & VOLUNTARY SURVEYS
-- NON-DESTRUCTIVE MIGRATION: no DROP, no invented ages, no survey seed.
-- Back up existing SQL Server database before applying any migration.
USE TechStoreManagerDemo;
GO
IF OBJECT_ID(N'dbo.DemoCustomerSegments',N'U') IS NULL
BEGIN
 CREATE TABLE dbo.DemoCustomerSegments (
   MaKH varchar(20) NOT NULL PRIMARY KEY,
   AgeGroup varchar(12) NULL,
   Consent bit NOT NULL CONSTRAINT DF_DemoCustomerSegments_Consent DEFAULT(0),
   RecordedAt datetime2(0) NOT NULL CONSTRAINT DF_DemoCustomerSegments_RecordedAt DEFAULT(SYSDATETIME()),
   CONSTRAINT FK_DemoCustomerSegments_Customers FOREIGN KEY(MaKH) REFERENCES dbo.DemoCustomers(MaKH),
   CONSTRAINT CK_DemoCustomerSegments_AgeGroup CHECK(AgeGroup IS NULL OR AgeGroup IN ('18-24','25-34','35-44','45+'))
 );
END;
GO
IF OBJECT_ID(N'dbo.DemoMarketSurveys',N'U') IS NULL
BEGIN
 CREATE TABLE dbo.DemoMarketSurveys (
   SurveyId bigint IDENTITY(1,1) NOT NULL PRIMARY KEY,
   RecordedAt datetime2(0) NOT NULL CONSTRAINT DF_DemoMarketSurveys_RecordedAt DEFAULT(SYSDATETIME()),
   AgeGroup varchar(12) NULL,
   Category nvarchar(80) NOT NULL,
   InterestScore tinyint NOT NULL,
   IsSynthetic bit NOT NULL CONSTRAINT DF_DemoMarketSurveys_IsSynthetic DEFAULT(0),
   Consent bit NOT NULL,
   CONSTRAINT CK_DemoMarketSurveys_AgeGroup CHECK (AgeGroup IS NULL OR AgeGroup IN ('18-24','25-34','35-44','45+')),
   CONSTRAINT CK_DemoMarketSurveys_Score CHECK (InterestScore BETWEEN 1 AND 5),
   CONSTRAINT CK_DemoMarketSurveys_Consent CHECK (Consent=1)
 );
 CREATE INDEX IX_DemoMarketSurveys_Report ON dbo.DemoMarketSurveys(IsSynthetic,Category,AgeGroup);
END;
GO
-- Sanity checks (safe for repeated execution):
SELECT COUNT(*) AS VoluntaryAgeGroups FROM dbo.DemoCustomerSegments WHERE Consent=1 AND AgeGroup IS NOT NULL;
SELECT COUNT(*) AS SurveyResponses FROM dbo.DemoMarketSurveys;
GO
