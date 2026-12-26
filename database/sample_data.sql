-- Invented people and projects, to try the application.
USE final_year_projects;

INSERT INTO student (id, last_name, first_name, email, program) VALUES
    ('10000001', 'Trabelsi',  'Amine',   'amine.trabelsi@example.com',   'Bachelor: Computer Science'),
    ('10000002', 'Gharbi',    'Salma',   'salma.gharbi@example.com',     'Bachelor: Computer Science'),
    ('10000003', 'Jaziri',    'Yassine', 'yassine.jaziri@example.com',   'Bachelor: Computer Science'),
    ('10000004', 'Mansour',   'Ines',    'ines.mansour@example.com',     'Professional Master: Software Engineering'),
    ('10000005', 'Khelifi',   'Omar',    'omar.khelifi@example.com',     'Professional Master: Software Engineering'),
    ('10000006', 'Bouzid',    'Nour',    'nour.bouzid@example.com',      'Research Master: Software Engineering'),
    ('10000007', 'Ferchichi', 'Rami',    'rami.ferchichi@example.com',   'Engineering Degree: Software Engineering'),
    ('10000008', 'Saidi',     'Farah',   'farah.saidi@example.com',      'Engineering Degree: Software Engineering');

INSERT INTO teacher (id, last_name, first_name, email, position) VALUES
    ('20000001', 'Hamdi',   'Leila',  'leila.hamdi@example.com',   'Full Professor'),
    ('20000002', 'Chaabane','Karim',  'karim.chaabane@example.com','Associate Professor'),
    ('20000003', 'Zouari',  'Hela',   'hela.zouari@example.com',   'Assistant Professor'),
    ('20000004', 'Mejri',   'Tarek',  'tarek.mejri@example.com',   'Assistant Professor'),
    ('20000005', 'Dridi',   'Sonia',  'sonia.dridi@example.com',   'Assistant');

INSERT INTO project (title, supervisor_id, student1_id, student2_id) VALUES
    ('Library booking website',     '20000003', '10000001', '10000002'),
    ('Clinic appointment app',      '20000004', '10000004', NULL),
    ('Road sign recognition',       '20000001', '10000006', NULL),
    ('Smart irrigation dashboard',  '20000002', '10000007', '10000008');

INSERT INTO jury (project_title, president_id, reviewer_id, examiner_id, guest) VALUES
    ('Library booking website',    '20000001', '20000002', '20000004', NULL),
    ('Clinic appointment app',     '20000002', '20000003', '20000005', NULL),
    ('Smart irrigation dashboard', '20000001', '20000003', '20000004', 'Walid Ayari');

INSERT INTO defense (project_title, defense_date, defense_time, room, grade) VALUES
    ('Library booking website',    '2026-06-15', '09:00', 'A12', 15.5),
    ('Clinic appointment app',     '2026-06-15', '10:30', 'A12', 13),
    ('Smart irrigation dashboard', '2026-06-16', '09:00', 'B04', 16.5);
