-- Creates the database of the application.
CREATE DATABASE IF NOT EXISTS final_year_projects CHARACTER SET utf8mb4;
USE final_year_projects;

CREATE TABLE student (
    id         CHAR(8)      PRIMARY KEY,
    last_name  VARCHAR(60)  NOT NULL,
    first_name VARCHAR(60)  NOT NULL,
    email      VARCHAR(120) NOT NULL,
    program    VARCHAR(80)  NOT NULL
);

CREATE TABLE teacher (
    id         CHAR(8)      PRIMARY KEY,
    last_name  VARCHAR(60)  NOT NULL,
    first_name VARCHAR(60)  NOT NULL,
    email      VARCHAR(120) NOT NULL,
    position   VARCHAR(80)  NOT NULL
);

CREATE TABLE project (
    title         VARCHAR(150) PRIMARY KEY,
    supervisor_id CHAR(8)      NOT NULL,
    student1_id   CHAR(8)      NOT NULL,
    student2_id   CHAR(8),
    FOREIGN KEY (supervisor_id) REFERENCES teacher (id),
    FOREIGN KEY (student1_id)   REFERENCES student (id),
    FOREIGN KEY (student2_id)   REFERENCES student (id)
);

-- The supervisor of the project also sits on the jury, so it is not repeated here.
CREATE TABLE jury (
    project_title VARCHAR(150) PRIMARY KEY,
    president_id  CHAR(8)      NOT NULL,
    reviewer_id   CHAR(8)      NOT NULL,
    examiner_id   CHAR(8)      NOT NULL,
    guest         VARCHAR(120),
    FOREIGN KEY (project_title) REFERENCES project (title) ON DELETE CASCADE,
    FOREIGN KEY (president_id)  REFERENCES teacher (id),
    FOREIGN KEY (reviewer_id)   REFERENCES teacher (id),
    FOREIGN KEY (examiner_id)   REFERENCES teacher (id)
);

-- The grade stays empty until the defense has taken place.
CREATE TABLE defense (
    project_title VARCHAR(150) PRIMARY KEY,
    defense_date  DATE         NOT NULL,
    defense_time  TIME         NOT NULL,
    room          VARCHAR(40),
    grade         FLOAT,
    FOREIGN KEY (project_title) REFERENCES project (title) ON DELETE CASCADE
);
