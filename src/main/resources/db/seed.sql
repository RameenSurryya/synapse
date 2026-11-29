INSERT INTO USERS (full_name, roll_number, email, password_hash, section) VALUES
('Ayesha Khan', '23I-0801', 'ayesha@nu.edu.pk', '$2a$10$DY9/MFIOwcG.vkp2V0HtZezBCzMHFWHpNdIuaEB97qz.ZNz4zCaX6', 'H'),
('Bilal Ahmed', '23I-0802', 'bilal@nu.edu.pk',  '$2a$10$DY9/MFIOwcG.vkp2V0HtZezBCzMHFWHpNdIuaEB97qz.ZNz4zCaX6', 'H'),
('Sara Malik',  '23I-0803', 'sara@nu.edu.pk',   '$2a$10$DY9/MFIOwcG.vkp2V0HtZezBCzMHFWHpNdIuaEB97qz.ZNz4zCaX6', 'H'),
('Hamza Raza',  '23I-0804', 'hamza@nu.edu.pk',  '$2a$10$DY9/MFIOwcG.vkp2V0HtZezBCzMHFWHpNdIuaEB97qz.ZNz4zCaX6', 'H'),
('Zainab Ali',  '23I-0805', 'zainab@nu.edu.pk', '$2a$10$DY9/MFIOwcG.vkp2V0HtZezBCzMHFWHpNdIuaEB97qz.ZNz4zCaX6', 'H');

INSERT INTO COURSES (course_code, course_name) VALUES
('CS3014', 'Software Design and Architecture'),
('CS2005', 'Database Systems');

INSERT INTO PROJECTS (title, description, project_code, deadline, course_id) VALUES
('Library Management System', 'Semester project for SDA', 'LMS7K2', date('now', 'localtime', '+20 days'), 1),
('University Portal Database', 'DB course project', 'UPD4Q9', date('now', 'localtime', '+35 days'), 2);

INSERT INTO MEMBERSHIPS (project_id, user_id, role) VALUES
(1, 1, 'LEADER'), (1, 2, 'MEMBER'), (1, 3, 'MEMBER'), (1, 4, 'MEMBER'),
(2, 3, 'LEADER'), (2, 1, 'MEMBER'), (2, 5, 'MEMBER');

INSERT INTO TASKS (project_id, title, description, priority, deadline, status, assignee_id, created_at) VALUES
(1, 'Write use case document', 'Fully dressed use cases',   'HIGH',   date('now', 'localtime', '-5 days'),  'DONE',        2,    datetime('now', 'localtime', '-20 days')),
(1, 'Design domain model',     'Conceptual classes',        'HIGH',   date('now', 'localtime', '-2 days'),  'DONE',        3,    datetime('now', 'localtime', '-18 days')),
(1, 'Draw sequence diagrams',  'One per use case',          'MEDIUM', date('now', 'localtime', '+1 day'),   'REVIEW',      4,    datetime('now', 'localtime', '-14 days')),
(1, 'Build login screen',      'JavaFX login and register', 'HIGH',   date('now', 'localtime', '+2 days'),  'IN_PROGRESS', 2,    datetime('now', 'localtime', '-10 days')),
(1, 'Create database schema',  'Tables and seed data',      'MEDIUM', date('now', 'localtime', '+4 days'),  'IN_PROGRESS', 3,    datetime('now', 'localtime', '-8 days')),
(1, 'Prepare demo slides',     'Slides for final demo',     'LOW',    date('now', 'localtime', '+10 days'), 'TO_DO',       1,    datetime('now', 'localtime', '-3 days')),
(1, 'Write final report',      'Follow course template',    'MEDIUM', date('now', 'localtime', '+15 days'), 'TO_DO',       NULL, datetime('now', 'localtime', '-1 days')),
(2, 'ER diagram',              'Entities and relationships','HIGH',   date('now', 'localtime', '+3 days'),  'IN_PROGRESS', 5,    datetime('now', 'localtime', '-6 days')),
(2, 'Normalize tables',        'Up to 3NF',                 'MEDIUM', date('now', 'localtime', '+12 days'), 'TO_DO',       1,    datetime('now', 'localtime', '-2 days'));

INSERT INTO STATUS_CHANGES (task_id, from_status, to_status, changed_by, changed_at) VALUES
(1, 'TO_DO', 'IN_PROGRESS', 2, datetime('now', 'localtime', '-15 days')),
(1, 'IN_PROGRESS', 'REVIEW', 2, datetime('now', 'localtime', '-8 days')),
(1, 'REVIEW', 'DONE', 1, datetime('now', 'localtime', '-6 days')),
(2, 'TO_DO', 'IN_PROGRESS', 3, datetime('now', 'localtime', '-12 days')),
(2, 'IN_PROGRESS', 'REVIEW', 3, datetime('now', 'localtime', '-5 days')),
(2, 'REVIEW', 'DONE', 1, datetime('now', 'localtime', '-3 days')),
(3, 'TO_DO', 'IN_PROGRESS', 4, datetime('now', 'localtime', '-9 days')),
(3, 'IN_PROGRESS', 'REVIEW', 4, datetime('now', 'localtime', '-1 days')),
(4, 'TO_DO', 'IN_PROGRESS', 2, datetime('now', 'localtime', '-4 days')),
(5, 'TO_DO', 'IN_PROGRESS', 3, datetime('now', 'localtime', '-3 days')),
(8, 'TO_DO', 'IN_PROGRESS', 5, datetime('now', 'localtime', '-2 days'));

INSERT INTO CONTRIBUTIONS (task_id, user_id, work_date, duration_minutes, description) VALUES
(1, 2, date('now', 'localtime', '-15 days'), 120, 'Drafted main scenarios'),
(1, 2, date('now', 'localtime', '-10 days'), 90,  'Added extensions'),
(1, 1, date('now', 'localtime', '-7 days'),  45,  'Reviewed use cases'),
(2, 3, date('now', 'localtime', '-12 days'), 150, 'Identified conceptual classes'),
(2, 3, date('now', 'localtime', '-6 days'),  60,  'Added associations'),
(3, 4, date('now', 'localtime', '-9 days'),  180, 'Drew first six diagrams'),
(3, 4, date('now', 'localtime', '-2 days'),  120, 'Drew remaining diagrams'),
(4, 2, date('now', 'localtime', '-3 days'),  100, 'Login form layout'),
(5, 3, date('now', 'localtime', '-2 days'),  75,  'Wrote CREATE TABLE statements'),
(8, 5, date('now', 'localtime', '-1 days'),  90,  'First draft of ER diagram');

INSERT INTO NOTIFICATIONS (user_id, task_id, type, message, is_read, created_at) VALUES
(2, 4, 'NEW_ASSIGNMENT', 'You were assigned "Build login screen"', 1, datetime('now', 'localtime', '-10 days')),
(1, 3, 'STATUS_CHANGE', 'Hamza Raza moved "Draw sequence diagrams" to Review', 0, datetime('now', 'localtime', '-1 days')),
(4, 3, 'DEADLINE_APPROACHING', '"Draw sequence diagrams" is due tomorrow', 0, datetime('now', 'localtime', '-2 hours')),
(1, 6, 'NEW_ASSIGNMENT', 'You were assigned "Prepare demo slides"', 0, datetime('now', 'localtime', '-3 days'));