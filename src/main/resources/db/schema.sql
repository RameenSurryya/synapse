CREATE TABLE IF NOT EXISTS USERS (
    user_id               INTEGER PRIMARY KEY AUTOINCREMENT,
    full_name             TEXT    NOT NULL,
    roll_number           TEXT    NOT NULL UNIQUE,
    email                 TEXT    NOT NULL UNIQUE,
    password_hash         TEXT    NOT NULL,
    section               TEXT,
    failed_login_attempts INTEGER NOT NULL DEFAULT 0,
    locked_until          TEXT,
    created_at            TEXT    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS COURSES (
    course_id   INTEGER PRIMARY KEY AUTOINCREMENT,
    course_code TEXT NOT NULL,
    course_name TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS PROJECTS (
    project_id   INTEGER PRIMARY KEY AUTOINCREMENT,
    title        TEXT    NOT NULL,
    description  TEXT,
    project_code TEXT    NOT NULL UNIQUE,
    deadline     TEXT    NOT NULL,
    course_id    INTEGER NOT NULL REFERENCES COURSES(course_id),
    created_at   TEXT    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS MEMBERSHIPS (
    membership_id INTEGER PRIMARY KEY AUTOINCREMENT,
    project_id    INTEGER NOT NULL REFERENCES PROJECTS(project_id) ON DELETE CASCADE,
    user_id       INTEGER NOT NULL REFERENCES USERS(user_id),
    role          TEXT    NOT NULL CHECK (role IN ('LEADER', 'MEMBER')),
    joined_at     TEXT    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (project_id, user_id)
);

CREATE TABLE IF NOT EXISTS TASKS (
    task_id           INTEGER PRIMARY KEY AUTOINCREMENT,
    project_id        INTEGER NOT NULL REFERENCES PROJECTS(project_id) ON DELETE CASCADE,
    title             TEXT    NOT NULL,
    description       TEXT,
    priority          TEXT    NOT NULL CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH')),
    deadline          TEXT    NOT NULL,
    status            TEXT    NOT NULL DEFAULT 'TO_DO' CHECK (status IN ('TO_DO', 'IN_PROGRESS', 'REVIEW', 'DONE')),
    assignee_id       INTEGER REFERENCES USERS(user_id) ON DELETE SET NULL,
    created_at        TEXT    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status_updated_at TEXT    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS STATUS_CHANGES (
    change_id   INTEGER PRIMARY KEY AUTOINCREMENT,
    task_id     INTEGER NOT NULL REFERENCES TASKS(task_id) ON DELETE CASCADE,
    from_status TEXT    NOT NULL,
    to_status   TEXT    NOT NULL,
    changed_by  INTEGER NOT NULL REFERENCES USERS(user_id),
    changed_at  TEXT    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS CONTRIBUTIONS (
    contribution_id  INTEGER PRIMARY KEY AUTOINCREMENT,
    task_id          INTEGER NOT NULL REFERENCES TASKS(task_id) ON DELETE CASCADE,
    user_id          INTEGER NOT NULL REFERENCES USERS(user_id),
    work_date        TEXT    NOT NULL,
    duration_minutes INTEGER NOT NULL CHECK (duration_minutes > 0 AND duration_minutes <= 1440),
    description      TEXT    NOT NULL,
    logged_at        TEXT    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS NOTIFICATIONS (
    notification_id INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id         INTEGER NOT NULL REFERENCES USERS(user_id),
    task_id         INTEGER REFERENCES TASKS(task_id) ON DELETE SET NULL,
    type            TEXT    NOT NULL CHECK (type IN ('DEADLINE_APPROACHING', 'NEW_ASSIGNMENT', 'STATUS_CHANGE')),
    message         TEXT    NOT NULL,
    is_read         INTEGER NOT NULL DEFAULT 0 CHECK (is_read IN (0, 1)),
    created_at      TEXT    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS REPORTS (
    report_id    INTEGER PRIMARY KEY AUTOINCREMENT,
    project_id   INTEGER NOT NULL REFERENCES PROJECTS(project_id) ON DELETE CASCADE,
    generated_by INTEGER NOT NULL REFERENCES USERS(user_id),
    report_type  TEXT    NOT NULL CHECK (report_type IN ('PROJECT_PROGRESS', 'INDIVIDUAL_CONTRIBUTION')),
    start_date   TEXT    NOT NULL,
    end_date     TEXT    NOT NULL,
    file_format  TEXT    NOT NULL CHECK (file_format IN ('PDF', 'CSV')),
    file_path    TEXT    NOT NULL,
    generated_at TEXT    NOT NULL DEFAULT CURRENT_TIMESTAMP
);