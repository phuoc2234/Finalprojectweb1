USE [projectschool];
GO

SET NOCOUNT ON;
GO

/* =========================================================
   FULL DATABASE SETUP + SEED DATA FOR CURRENT SPRING PROJECT
   Covers:
   - users / roles / permissions
   - students / subjects
   - grade components / grade scales
   - student registrations / component grades / summaries
   - seeds 50 students and related grading data
   ========================================================= */

/* =========================
   1. CORE AUTH TABLES
   ========================= */

IF OBJECT_ID(N'dbo.permissions', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.permissions (
        id UNIQUEIDENTIFIER NOT NULL PRIMARY KEY,
        code VARCHAR(50) NOT NULL,
        description NVARCHAR(255) NULL
    );
END;
GO

IF OBJECT_ID(N'dbo.roles', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.roles (
        id UNIQUEIDENTIFIER NOT NULL PRIMARY KEY,
        code VARCHAR(50) NOT NULL,
        name NVARCHAR(100) NULL
    );
END;
GO

IF OBJECT_ID(N'dbo.users', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.users (
        id UNIQUEIDENTIFIER NOT NULL PRIMARY KEY,
        username VARCHAR(50) NOT NULL,
        password VARCHAR(255) NOT NULL,
        status VARCHAR(20) NULL
    );
END;
GO

IF OBJECT_ID(N'dbo.role_permissions', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.role_permissions (
        role_id UNIQUEIDENTIFIER NOT NULL,
        permission_id UNIQUEIDENTIFIER NOT NULL,
        CONSTRAINT PK_role_permissions PRIMARY KEY (role_id, permission_id)
    );
END;
GO

IF OBJECT_ID(N'dbo.user_roles', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.user_roles (
        user_id UNIQUEIDENTIFIER NOT NULL,
        role_id UNIQUEIDENTIFIER NOT NULL,
        CONSTRAINT PK_user_roles PRIMARY KEY (user_id, role_id)
    );
END;
GO

/* =========================
   2. ACADEMIC TABLES
   ========================= */

IF OBJECT_ID(N'dbo.students', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.students (
        id UNIQUEIDENTIFIER NOT NULL PRIMARY KEY,
        name NVARCHAR(100) NOT NULL,
        email NVARCHAR(100) NOT NULL,
        class_name NVARCHAR(50) NOT NULL
    );
END;
GO

IF COL_LENGTH('dbo.students', 'class_name') IS NULL
BEGIN
    ALTER TABLE dbo.students
    ADD class_name NVARCHAR(50) NULL;
END;
GO

IF COL_LENGTH('dbo.students', 'class_name') IS NOT NULL
BEGIN
    UPDATE dbo.students
    SET class_name = 'Chua phan lop'
    WHERE class_name IS NULL OR LTRIM(RTRIM(class_name)) = '';
END;
GO

IF COL_LENGTH('dbo.students', 'class_name') IS NOT NULL
BEGIN
    ALTER TABLE dbo.students
    ALTER COLUMN class_name NVARCHAR(50) NOT NULL;
END;
GO

IF OBJECT_ID(N'dbo.subjects', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.subjects (
        id UNIQUEIDENTIFIER NOT NULL PRIMARY KEY,
        code VARCHAR(50) NOT NULL,
        name NVARCHAR(150) NOT NULL,
        credit INT NOT NULL,
        is_active BIT NULL
    );
END;
GO

IF OBJECT_ID(N'dbo.grade_components', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.grade_components (
        id UNIQUEIDENTIFIER NOT NULL PRIMARY KEY,
        component_code VARCHAR(50) NOT NULL,
        component_name NVARCHAR(100) NOT NULL,
        weight_percentage DECIMAL(5,2) NOT NULL,
        is_active BIT NULL
    );
END;
GO

IF OBJECT_ID(N'dbo.grade_scales', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.grade_scales (
        id UNIQUEIDENTIFIER NOT NULL PRIMARY KEY,
        scale_code VARCHAR(10) NULL,
        min_score DECIMAL(4,2) NOT NULL,
        max_score DECIMAL(4,2) NOT NULL,
        letter_grade VARCHAR(5) NOT NULL,
        gpa_value DECIMAL(3,2) NOT NULL,
        is_active BIT NULL
    );
END;
GO

IF OBJECT_ID(N'dbo.student_registrations', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.student_registrations (
        id UNIQUEIDENTIFIER NOT NULL PRIMARY KEY,
        student_id UNIQUEIDENTIFIER NOT NULL,
        subject_id UNIQUEIDENTIFIER NOT NULL,
        registered_at DATETIME2 NULL,
        is_active BIT NULL
    );
END;
GO

IF OBJECT_ID(N'dbo.student_component_grades', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.student_component_grades (
        id UNIQUEIDENTIFIER NOT NULL PRIMARY KEY,
        registration_id UNIQUEIDENTIFIER NOT NULL,
        component_id UNIQUEIDENTIFIER NOT NULL,
        score DECIMAL(4,2) NOT NULL,
        graded_at DATETIME2 NULL,
        note NVARCHAR(255) NULL,
        is_active BIT NULL
    );
END;
GO

IF OBJECT_ID(N'dbo.student_summaries', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.student_summaries (
        id UNIQUEIDENTIFIER NOT NULL PRIMARY KEY,
        registration_id UNIQUEIDENTIFIER NOT NULL,
        total_score DECIMAL(4,2) NOT NULL,
        scale_id UNIQUEIDENTIFIER NULL,
        letter_grade VARCHAR(5) NULL,
        gpa_value DECIMAL(3,2) NULL,
        result VARCHAR(20) NULL,
        is_active BIT NULL
    );
END;
GO

/* =========================
   3. UNIQUE INDEXES
   ========================= */

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_permissions_code' AND object_id = OBJECT_ID(N'dbo.permissions'))
    CREATE UNIQUE INDEX UQ_permissions_code ON dbo.permissions(code);
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_roles_code' AND object_id = OBJECT_ID(N'dbo.roles'))
    CREATE UNIQUE INDEX UQ_roles_code ON dbo.roles(code);
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_users_username' AND object_id = OBJECT_ID(N'dbo.users'))
    CREATE UNIQUE INDEX UQ_users_username ON dbo.users(username);
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_students_email' AND object_id = OBJECT_ID(N'dbo.students'))
    CREATE UNIQUE INDEX UQ_students_email ON dbo.students(email);
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_subjects_code' AND object_id = OBJECT_ID(N'dbo.subjects'))
    CREATE UNIQUE INDEX UQ_subjects_code ON dbo.subjects(code);
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_grade_components_code' AND object_id = OBJECT_ID(N'dbo.grade_components'))
    CREATE UNIQUE INDEX UQ_grade_components_code ON dbo.grade_components(component_code);
GO

IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'UQ_grade_scales_code' AND object_id = OBJECT_ID(N'dbo.grade_scales'))
    CREATE UNIQUE INDEX UQ_grade_scales_code ON dbo.grade_scales(scale_code);
GO

/* =========================
   3.5 CLEAN ORPHAN DATA
   Required before adding foreign keys to an existing database
   ========================= */

DELETE g
FROM dbo.student_component_grades g
LEFT JOIN dbo.student_registrations r ON r.id = g.registration_id
WHERE r.id IS NULL;
GO

DELETE g
FROM dbo.student_component_grades g
LEFT JOIN dbo.grade_components c ON c.id = g.component_id
WHERE c.id IS NULL;
GO

DELETE s
FROM dbo.student_summaries s
LEFT JOIN dbo.student_registrations r ON r.id = s.registration_id
WHERE r.id IS NULL;
GO

DELETE s
FROM dbo.student_summaries s
LEFT JOIN dbo.grade_scales gs ON gs.id = s.scale_id
WHERE s.scale_id IS NOT NULL AND gs.id IS NULL;
GO

DELETE r
FROM dbo.student_registrations r
LEFT JOIN dbo.students st ON st.id = r.student_id
WHERE st.id IS NULL;
GO

DELETE r
FROM dbo.student_registrations r
LEFT JOIN dbo.subjects sb ON sb.id = r.subject_id
WHERE sb.id IS NULL;
GO
/* =========================
   4. FOREIGN KEYS
   ========================= */

IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'FK_role_permissions_role')
BEGIN
    ALTER TABLE dbo.role_permissions
    ADD CONSTRAINT FK_role_permissions_role
        FOREIGN KEY (role_id) REFERENCES dbo.roles(id);
END;
GO

IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'FK_role_permissions_permission')
BEGIN
    ALTER TABLE dbo.role_permissions
    ADD CONSTRAINT FK_role_permissions_permission
        FOREIGN KEY (permission_id) REFERENCES dbo.permissions(id);
END;
GO

IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'FK_user_roles_user')
BEGIN
    ALTER TABLE dbo.user_roles
    ADD CONSTRAINT FK_user_roles_user
        FOREIGN KEY (user_id) REFERENCES dbo.users(id);
END;
GO

IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'FK_user_roles_role')
BEGIN
    ALTER TABLE dbo.user_roles
    ADD CONSTRAINT FK_user_roles_role
        FOREIGN KEY (role_id) REFERENCES dbo.roles(id);
END;
GO

IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'FK_student_registrations_student')
BEGIN
    ALTER TABLE dbo.student_registrations
    ADD CONSTRAINT FK_student_registrations_student
        FOREIGN KEY (student_id) REFERENCES dbo.students(id);
END;
GO

IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'FK_student_registrations_subject')
BEGIN
    ALTER TABLE dbo.student_registrations
    ADD CONSTRAINT FK_student_registrations_subject
        FOREIGN KEY (subject_id) REFERENCES dbo.subjects(id);
END;
GO

IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'FK_student_component_grades_registration')
BEGIN
    ALTER TABLE dbo.student_component_grades
    ADD CONSTRAINT FK_student_component_grades_registration
        FOREIGN KEY (registration_id) REFERENCES dbo.student_registrations(id);
END;
GO

IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'FK_student_component_grades_component')
BEGIN
    ALTER TABLE dbo.student_component_grades
    ADD CONSTRAINT FK_student_component_grades_component
        FOREIGN KEY (component_id) REFERENCES dbo.grade_components(id);
END;
GO

IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'FK_student_summaries_registration')
BEGIN
    ALTER TABLE dbo.student_summaries
    ADD CONSTRAINT FK_student_summaries_registration
        FOREIGN KEY (registration_id) REFERENCES dbo.student_registrations(id);
END;
GO

IF NOT EXISTS (SELECT 1 FROM sys.foreign_keys WHERE name = N'FK_student_summaries_scale')
BEGIN
    ALTER TABLE dbo.student_summaries
    ADD CONSTRAINT FK_student_summaries_scale
        FOREIGN KEY (scale_id) REFERENCES dbo.grade_scales(id);
END;
GO

/* =========================
   5. SEED AUTH DATA
   ========================= */

MERGE dbo.permissions AS target
USING (VALUES
    ('4180b9c3-cbba-418b-98ee-12481aae1aac', 'USER_UPDATE', 'Update user'),
    ('fe125796-d141-4cc9-acb4-158325d3ce4a', 'STUDENT_CREATE', 'Create student'),
    ('dbf9ff16-fd22-4cbd-bb92-3171ae4849b5', 'USER_VIEW', 'View users'),
    ('5d683615-daa7-49d0-aa67-4a973a02b12c', 'USER_CREATE', 'Create user'),
    ('cdb24d9a-ef91-4dca-ba6e-61f8cc1f23fb', 'USER_DELETE', 'Delete user'),
    ('9ed69f49-0151-4221-a385-64cef9e75784', 'STUDENT_UPDATE', 'Update student'),
    ('a1ea4075-f240-40fa-9234-dc4a67b9d4f7', 'STUDENT_VIEW', 'View students'),
    ('786a3235-b0ef-4a27-8682-ebe48c805003', 'STUDENT_DELETE', 'Delete student')
) AS src(id, code, description)
ON target.code = src.code
WHEN NOT MATCHED THEN
    INSERT (id, code, description) VALUES (CAST(src.id AS UNIQUEIDENTIFIER), src.code, src.description);
GO

MERGE dbo.roles AS target
USING (VALUES
    ('f0c2fe61-440a-4ea3-871d-26cf4d59a622', 'ADVISOR', 'Advisor'),
    ('554c9045-4f97-4b9c-aa4a-36860e959509', 'LECTURER', 'Lecturer'),
    ('9cc82053-2b58-4b88-af7c-57a5cd7dac1d', 'ADMIN', 'Administrator'),
    ('964e4ffc-9866-4a41-9c77-c87a4bb1e714', 'STUDENT', 'Student'),
    ('92b20c29-0373-417f-8820-d22f33683ddd', 'ACADEMIC_STAFF', 'Academic staff'),
    ('9bade642-05f2-4704-9b68-fcba80f14748', 'GUEST', 'Guest')
) AS src(id, code, name)
ON target.code = src.code
WHEN NOT MATCHED THEN
    INSERT (id, code, name) VALUES (CAST(src.id AS UNIQUEIDENTIFIER), src.code, src.name);
GO

MERGE dbo.users AS target
USING (VALUES
    ('712232b2-4ca5-4c73-9922-036d416635f6', 'student01', '123123', 'ACTIVE'),
    ('18ce0b3b-bb4c-45d9-a045-11e867002512', 'student02', '123123', 'ACTIVE'),
    ('44337ddc-80fc-402e-8df5-f9d50f9cba3c', 'student03', '123123', 'ACTIVE'),
    ('4bca4588-b785-49de-a962-038ab00db9a4', 'student04', '123123', 'INACTIVE'),
    ('f16d55b6-1061-46c9-b8d3-f957337ba0f5', 'student05', '123123', 'INACTIVE')
) AS src(id, username, password, status)
ON target.username = src.username
WHEN NOT MATCHED THEN
    INSERT (id, username, password, status)
    VALUES (CAST(src.id AS UNIQUEIDENTIFIER), src.username, src.password, src.status);
GO

MERGE dbo.role_permissions AS target
USING (VALUES
    ('964e4ffc-9866-4a41-9c77-c87a4bb1e714', '9ed69f49-0151-4221-a385-64cef9e75784'),
    ('964e4ffc-9866-4a41-9c77-c87a4bb1e714', 'a1ea4075-f240-40fa-9234-dc4a67b9d4f7'),
    ('9cc82053-2b58-4b88-af7c-57a5cd7dac1d', '5d683615-daa7-49d0-aa67-4a973a02b12c'),
    ('9cc82053-2b58-4b88-af7c-57a5cd7dac1d', '4180b9c3-cbba-418b-98ee-12481aae1aac'),
    ('9cc82053-2b58-4b88-af7c-57a5cd7dac1d', 'cdb24d9a-ef91-4dca-ba6e-61f8cc1f23fb'),
    ('9cc82053-2b58-4b88-af7c-57a5cd7dac1d', 'dbf9ff16-fd22-4cbd-bb92-3171ae4849b5')
) AS src(role_id, permission_id)
ON target.role_id = CAST(src.role_id AS UNIQUEIDENTIFIER)
   AND target.permission_id = CAST(src.permission_id AS UNIQUEIDENTIFIER)
WHEN NOT MATCHED THEN
    INSERT (role_id, permission_id)
    VALUES (CAST(src.role_id AS UNIQUEIDENTIFIER), CAST(src.permission_id AS UNIQUEIDENTIFIER));
GO

MERGE dbo.user_roles AS target
USING (VALUES
    ('712232b2-4ca5-4c73-9922-036d416635f6', '964e4ffc-9866-4a41-9c77-c87a4bb1e714'),
    ('18ce0b3b-bb4c-45d9-a045-11e867002512', '964e4ffc-9866-4a41-9c77-c87a4bb1e714'),
    ('44337ddc-80fc-402e-8df5-f9d50f9cba3c', '964e4ffc-9866-4a41-9c77-c87a4bb1e714'),
    ('4bca4588-b785-49de-a962-038ab00db9a4', '964e4ffc-9866-4a41-9c77-c87a4bb1e714'),
    ('f16d55b6-1061-46c9-b8d3-f957337ba0f5', '964e4ffc-9866-4a41-9c77-c87a4bb1e714')
) AS src(user_id, role_id)
ON target.user_id = CAST(src.user_id AS UNIQUEIDENTIFIER)
   AND target.role_id = CAST(src.role_id AS UNIQUEIDENTIFIER)
WHEN NOT MATCHED THEN
    INSERT (user_id, role_id)
    VALUES (CAST(src.user_id AS UNIQUEIDENTIFIER), CAST(src.role_id AS UNIQUEIDENTIFIER));
GO

/* =========================
   6. SEED SUBJECTS / COMPONENTS / SCALES
   ========================= */

MERGE dbo.subjects AS target
USING (VALUES
    ('11111111-1111-1111-1111-111111111111', 'WEB101', 'Web Programming', 3, 1),
    ('22222222-2222-2222-2222-222222222222', 'DB201', 'Database Systems', 3, 1),
    ('33333333-3333-3333-3333-333333333333', 'JAVA301', 'Java Programming', 4, 1),
    ('44444444-4444-4444-4444-444444444444', 'SE302', 'Software Engineering', 3, 1),
    ('55555555-5555-5555-5555-555555555555', 'API401', 'REST API Development', 3, 1)
) AS src(id, code, name, credit, is_active)
ON target.code = src.code
WHEN NOT MATCHED THEN
    INSERT (id, code, name, credit, is_active)
    VALUES (CAST(src.id AS UNIQUEIDENTIFIER), src.code, src.name, src.credit, src.is_active);
GO

MERGE dbo.grade_components AS target
USING (VALUES
    ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1', 'CC', 'Chuyen can', 10.00, 1),
    ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa2', 'TX', 'Thuc hanh', 25.00, 1),
    ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa3', 'GK', 'Giua ky', 15.00, 1),
    ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa4', 'CK', 'Cuoi ky', 50.00, 1)
) AS src(id, component_code, component_name, weight_percentage, is_active)
ON target.component_code = src.component_code
WHEN MATCHED THEN
    UPDATE SET
        component_name = src.component_name,
        weight_percentage = src.weight_percentage,
        is_active = src.is_active
WHEN NOT MATCHED THEN
    INSERT (id, component_code, component_name, weight_percentage, is_active)
    VALUES (CAST(src.id AS UNIQUEIDENTIFIER), src.component_code, src.component_name, src.weight_percentage, src.is_active);
GO

MERGE dbo.grade_scales AS target
USING (VALUES
    ('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbb1', 'A', 8.50, 10.00, 'A', 4.00, 1),
    ('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbb2', 'B', 7.00, 8.49, 'B', 3.00, 1),
    ('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbb3', 'C', 5.50, 6.99, 'C', 2.00, 1),
    ('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbb4', 'D', 4.00, 5.49, 'D', 1.00, 1),
    ('bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbb5', 'F', 0.00, 3.99, 'F', 0.00, 1)
) AS src(id, scale_code, min_score, max_score, letter_grade, gpa_value, is_active)
ON target.scale_code = src.scale_code
WHEN MATCHED THEN
    UPDATE SET
        min_score = src.min_score,
        max_score = src.max_score,
        letter_grade = src.letter_grade,
        gpa_value = src.gpa_value,
        is_active = src.is_active
WHEN NOT MATCHED THEN
    INSERT (id, scale_code, min_score, max_score, letter_grade, gpa_value, is_active)
    VALUES (CAST(src.id AS UNIQUEIDENTIFIER), src.scale_code, src.min_score, src.max_score, src.letter_grade, src.gpa_value, src.is_active);
GO

/* =========================
   7. SEED 50 STUDENTS
   ========================= */

DECLARE @i INT = 1;
DECLARE @email NVARCHAR(100);
DECLARE @name NVARCHAR(100);
DECLARE @class_name NVARCHAR(50);

WHILE @i <= 50
BEGIN
    SET @name = CONCAT('Student ', RIGHT('00' + CAST(@i AS VARCHAR(2)), 2));
    SET @email = CONCAT(LOWER(REPLACE(@name, ' ', '')), '@donga.edu.vn');
    SET @class_name = CONCAT('CNTT', RIGHT('0' + CAST((((@i - 1) / 10) + 1) AS VARCHAR(2)), 2));

    IF NOT EXISTS (SELECT 1 FROM dbo.students WHERE email = @email)
    BEGIN
        INSERT INTO dbo.students (id, name, email, class_name)
        VALUES (NEWID(), @name, @email, @class_name);
    END;
    ELSE
    BEGIN
        UPDATE dbo.students
        SET class_name = ISNULL(NULLIF(class_name, ''), @class_name)
        WHERE email = @email;
    END;

    SET @i = @i + 1;
END;
GO

/* =========================
   7.1 GROUP STUDENTS INTO CLASSES
   Every 10 students are assigned to one class
   ========================= */

;WITH StudentGroups AS (
    SELECT
        id,
        CONCAT('CNTT', RIGHT('0' + CAST((((ROW_NUMBER() OVER (ORDER BY name, email, id)) - 1) / 10) + 1 AS VARCHAR(2)), 2)) AS target_class
    FROM dbo.students
)
UPDATE s
SET s.class_name = sg.target_class
FROM dbo.students s
INNER JOIN StudentGroups sg ON sg.id = s.id;
GO

/* =========================
   8. STUDENT REGISTRATIONS
   Each seeded student is registered to 3 subjects
   ========================= */

INSERT INTO dbo.student_registrations (id, student_id, subject_id, registered_at, is_active)
SELECT
    NEWID(),
    s.id,
    sub.id,
    DATEADD(DAY, -ABS(CHECKSUM(s.email + sub.code)) % 60, SYSDATETIME()),
    1
FROM dbo.students s
CROSS JOIN dbo.subjects sub
WHERE s.email LIKE '%@donga.edu.vn'
  AND sub.code IN ('WEB101', 'DB201', 'JAVA301')
  AND NOT EXISTS (
      SELECT 1
      FROM dbo.student_registrations r
      WHERE r.student_id = s.id
        AND r.subject_id = sub.id
  );
GO

/* =========================
   9. COMPONENT GRADES
   Generate grades for all registrations and all components
   ========================= */

INSERT INTO dbo.student_component_grades (id, registration_id, component_id, score, graded_at, note, is_active)
SELECT
    NEWID(),
    r.id,
    gc.id,
    CAST(
        CASE gc.component_code
            WHEN 'CC' THEN 7.0 + (ABS(CHECKSUM(CONVERT(VARCHAR(36), r.id) + 'CC')) % 25) / 10.0
            WHEN 'TX' THEN 6.5 + (ABS(CHECKSUM(CONVERT(VARCHAR(36), r.id) + 'TX')) % 30) / 10.0
            WHEN 'GK' THEN 5.5 + (ABS(CHECKSUM(CONVERT(VARCHAR(36), r.id) + 'GK')) % 35) / 10.0
            WHEN 'CK' THEN 4.5 + (ABS(CHECKSUM(CONVERT(VARCHAR(36), r.id) + 'CK')) % 45) / 10.0
            ELSE 5.0
        END
        AS DECIMAL(4,2)
    ) AS score,
    DATEADD(DAY, ABS(CHECKSUM(CONVERT(VARCHAR(36), r.id) + gc.component_code)) % 15, r.registered_at),
    CONCAT('Seeded ', gc.component_code, ' grade'),
    1
FROM dbo.student_registrations r
INNER JOIN dbo.students s ON s.id = r.student_id
CROSS JOIN dbo.grade_components gc
WHERE s.email LIKE '%@donga.edu.vn'
  AND NOT EXISTS (
      SELECT 1
      FROM dbo.student_component_grades g
      WHERE g.registration_id = r.id
        AND g.component_id = gc.id
  );
GO

/* =========================
   10. STUDENT SUMMARIES
   ========================= */

;WITH SummarySource AS (
    SELECT
        r.id AS registration_id,
        CAST(SUM(g.score * gc.weight_percentage / 100.0) AS DECIMAL(4,2)) AS total_score
    FROM dbo.student_registrations r
    INNER JOIN dbo.students s ON s.id = r.student_id
    INNER JOIN dbo.student_component_grades g ON g.registration_id = r.id
    INNER JOIN dbo.grade_components gc ON gc.id = g.component_id
    WHERE s.email LIKE '%@donga.edu.vn'
    GROUP BY r.id
),
SummaryMapped AS (
    SELECT
        ss.registration_id,
        ss.total_score,
        gs.id AS scale_id,
        gs.letter_grade,
        gs.gpa_value,
        CASE WHEN ss.total_score >= 4.0 THEN 'Dat' ELSE 'Khong dat' END AS result
    FROM SummarySource ss
    INNER JOIN dbo.grade_scales gs
        ON ss.total_score BETWEEN gs.min_score AND gs.max_score
)
MERGE dbo.student_summaries AS target
USING SummaryMapped AS src
ON target.registration_id = src.registration_id
WHEN MATCHED THEN
    UPDATE SET
        total_score = src.total_score,
        scale_id = src.scale_id,
        letter_grade = src.letter_grade,
        gpa_value = src.gpa_value,
        result = src.result,
        is_active = 1
WHEN NOT MATCHED THEN
    INSERT (id, registration_id, total_score, scale_id, letter_grade, gpa_value, result, is_active)
    VALUES (NEWID(), src.registration_id, src.total_score, src.scale_id, src.letter_grade, src.gpa_value, src.result, 1);
GO

/* =========================
   11. VERIFY COUNTS
   ========================= */

SELECT
    (SELECT COUNT(*) FROM dbo.students WHERE email LIKE '%@donga.edu.vn') AS seeded_students,
    (SELECT COUNT(*) FROM dbo.subjects) AS total_subjects,
    (SELECT COUNT(*) FROM dbo.grade_components) AS total_grade_components,
    (SELECT COUNT(*) FROM dbo.student_registrations r
        INNER JOIN dbo.students s ON s.id = r.student_id
        WHERE s.email LIKE '%@donga.edu.vn') AS seeded_registrations,
    (SELECT COUNT(*) FROM dbo.student_component_grades g
        INNER JOIN dbo.student_registrations r ON r.id = g.registration_id
        INNER JOIN dbo.students s ON s.id = r.student_id
        WHERE s.email LIKE '%@donga.edu.vn') AS seeded_component_grades,
    (SELECT COUNT(*) FROM dbo.student_summaries sm
        INNER JOIN dbo.student_registrations r ON r.id = sm.registration_id
        INNER JOIN dbo.students s ON s.id = r.student_id
        WHERE s.email LIKE '%@donga.edu.vn') AS seeded_summaries;
GO

/* =========================================================
   12. UTILITY SCRIPTS
   Run these blocks manually in SSMS when needed.
   They are intentionally separated from the default seed flow.
   ========================================================= */

/* =========================
   12.1 DELETE ALL STUDENTS AND RELATED DATA
   =========================

USE [projectschool];
GO

DELETE FROM dbo.student_component_grades;
GO

DELETE FROM dbo.student_summaries;
GO

DELETE FROM dbo.student_registrations;
GO

DELETE FROM dbo.students;
GO
*/

/* =========================
   12.2 RESEED 50 STUDENTS WITH RANDOM VIETNAMESE NAMES
   Also assigns @donga.edu.vn emails and class groups of 10 students
   =========================

USE [projectschool];
GO

DELETE FROM dbo.student_component_grades;
DELETE FROM dbo.student_summaries;
DELETE FROM dbo.student_registrations;
DELETE FROM dbo.students;
GO

CREATE TABLE #Names (
    id INT IDENTITY(1,1) PRIMARY KEY,
    full_name NVARCHAR(100) NOT NULL
);

INSERT INTO #Names (full_name)
VALUES
(N'Nguyen Van An'),
(N'Tran Minh Khoa'),
(N'Le Quoc Bao'),
(N'Pham Gia Huy'),
(N'Vo Thanh Dat'),
(N'Dang Hoang Nam'),
(N'Bui Tuan Kiet'),
(N'Hoang Minh Tri'),
(N'Phan Duc Long'),
(N'Nguyen Gia Bao'),
(N'Tran Quang Huy'),
(N'Le Minh Thuan'),
(N'Pham Thanh Nhan'),
(N'Vo Quoc Khanh'),
(N'Do Minh Quan'),
(N'Nguyen Huu Phuc'),
(N'Tran Duc Tai'),
(N'Le Tien Dat'),
(N'Pham Anh Kiet'),
(N'Vo Minh Hieu'),
(N'Dang Quoc Viet'),
(N'Bui Gia Huy'),
(N'Hoang Duc Anh'),
(N'Phan Minh Tam'),
(N'Nguyen Thanh Luan'),
(N'Tran Bao Khang'),
(N'Le Hoang Phuc'),
(N'Pham Minh Nhat'),
(N'Vo Tuan Anh'),
(N'Do Thanh Binh'),
(N'Nguyen Quoc Cuong'),
(N'Tran Anh Duy'),
(N'Le Minh Hoang'),
(N'Pham Gia Khanh'),
(N'Vo Duc Huy'),
(N'Dang Minh Khang'),
(N'Bui Quoc An'),
(N'Hoang Thanh Phat'),
(N'Phan Gia Bao'),
(N'Nguyen Tuan Kiet'),
(N'Tran Duc Hieu'),
(N'Le Thanh Nam'),
(N'Pham Minh Quan'),
(N'Vo Gia Huy'),
(N'Do Quang Minh'),
(N'Nguyen Thanh Dat'),
(N'Tran Hoang Long'),
(N'Le Gia Han'),
(N'Pham Tuan Anh'),
(N'Vo Minh Khoa');

;WITH SeedData AS (
    SELECT
        ROW_NUMBER() OVER (ORDER BY id) AS rn,
        full_name
    FROM #Names
)
INSERT INTO dbo.students (id, name, email, class_name)
SELECT
    NEWID(),
    full_name,
    LOWER(REPLACE(full_name, ' ', '')) + '@donga.edu.vn',
    CONCAT('CNTT', RIGHT('0' + CAST((((rn - 1) / 10) + 1) AS VARCHAR(2)), 2))
FROM SeedData;

DROP TABLE #Names;
GO
*/

/* =========================
   12.3 NORMALIZE ALL EXISTING STUDENT EMAILS TO @donga.edu.vn
   If duplicated names exist, adds numeric suffixes to keep emails unique
   =========================

USE [projectschool];
GO

;WITH NormalizedEmails AS (
    SELECT
        id,
        LOWER(REPLACE(name, ' ', '')) + '@donga.edu.vn' AS new_email
    FROM dbo.students
),
ResolvedEmails AS (
    SELECT
        id,
        CASE
            WHEN ROW_NUMBER() OVER (PARTITION BY new_email ORDER BY id) = 1
                THEN new_email
            ELSE LEFT(new_email, CHARINDEX('@', new_email) - 1)
                 + CAST(ROW_NUMBER() OVER (PARTITION BY new_email ORDER BY id) AS VARCHAR(10))
                 + '@donga.edu.vn'
        END AS final_email
    FROM NormalizedEmails
)
UPDATE s
SET s.email = r.final_email
FROM dbo.students s
INNER JOIN ResolvedEmails r ON r.id = s.id;
GO
*/

/* =========================
   12.4 RANDOM SCORES FOR TOP 10 STUDENTS
   Registers 3 subjects, inserts 4 component grades, then recomputes summaries
   =========================

USE [projectschool];
GO

;WITH TopStudents AS (
    SELECT TOP 10 id
    FROM dbo.students
    ORDER BY name
)
INSERT INTO dbo.student_registrations (id, student_id, subject_id, registered_at, is_active)
SELECT
    NEWID(),
    s.id,
    sub.id,
    SYSDATETIME(),
    1
FROM TopStudents s
CROSS JOIN dbo.subjects sub
WHERE sub.code IN ('WEB101', 'DB201', 'JAVA301')
  AND NOT EXISTS (
      SELECT 1
      FROM dbo.student_registrations r
      WHERE r.student_id = s.id
        AND r.subject_id = sub.id
  );
GO

;WITH TopRegistrations AS (
    SELECT r.id
    FROM dbo.student_registrations r
    INNER JOIN dbo.students s ON s.id = r.student_id
    INNER JOIN dbo.subjects sub ON sub.id = r.subject_id
    WHERE s.id IN (
        SELECT TOP 10 id
        FROM dbo.students
        ORDER BY name
    )
      AND sub.code IN ('WEB101', 'DB201', 'JAVA301')
)
INSERT INTO dbo.student_component_grades (
    id,
    registration_id,
    component_id,
    score,
    graded_at,
    note,
    is_active
)
SELECT
    NEWID(),
    r.id,
    gc.id,
    CAST(
        CASE gc.component_code
            WHEN 'CC' THEN 7.0 + RAND(CHECKSUM(NEWID())) * 3.0
            WHEN 'TX' THEN 6.0 + RAND(CHECKSUM(NEWID())) * 4.0
            WHEN 'GK' THEN 5.0 + RAND(CHECKSUM(NEWID())) * 5.0
            WHEN 'CK' THEN 4.0 + RAND(CHECKSUM(NEWID())) * 6.0
            ELSE 5.0
        END
        AS DECIMAL(4,2)
    ),
    SYSDATETIME(),
    N'Nhap diem ngau nhien',
    1
FROM TopRegistrations r
CROSS JOIN dbo.grade_components gc
WHERE NOT EXISTS (
    SELECT 1
    FROM dbo.student_component_grades g
    WHERE g.registration_id = r.id
      AND g.component_id = gc.id
);
GO

;WITH SummarySource AS (
    SELECT
        r.id AS registration_id,
        CAST(SUM(g.score * gc.weight_percentage / 100.0) AS DECIMAL(4,2)) AS total_score
    FROM dbo.student_registrations r
    INNER JOIN dbo.student_component_grades g ON g.registration_id = r.id
    INNER JOIN dbo.grade_components gc ON gc.id = g.component_id
    WHERE r.student_id IN (
        SELECT TOP 10 id
        FROM dbo.students
        ORDER BY name
    )
    GROUP BY r.id
),
SummaryMapped AS (
    SELECT
        ss.registration_id,
        ss.total_score,
        gs.id AS scale_id,
        gs.letter_grade,
        gs.gpa_value,
        CASE WHEN ss.total_score >= 4.0 THEN 'Dat' ELSE 'Khong dat' END AS result
    FROM SummarySource ss
    INNER JOIN dbo.grade_scales gs
        ON ss.total_score BETWEEN gs.min_score AND gs.max_score
)
MERGE dbo.student_summaries AS target
USING SummaryMapped AS src
ON target.registration_id = src.registration_id
WHEN MATCHED THEN
    UPDATE SET
        total_score = src.total_score,
        scale_id = src.scale_id,
        letter_grade = src.letter_grade,
        gpa_value = src.gpa_value,
        result = src.result,
        is_active = 1
WHEN NOT MATCHED THEN
    INSERT (id, registration_id, total_score, scale_id, letter_grade, gpa_value, result, is_active)
    VALUES (NEWID(), src.registration_id, src.total_score, src.scale_id, src.letter_grade, src.gpa_value, src.result, 1);
GO
*/


