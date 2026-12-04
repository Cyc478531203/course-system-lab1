-- PostgreSQL，UTF-8。仅在独立的 course_system 实验数据库执行。
-- 首次建表并导入统一虚构数据；重复执行将恢复这 2 个账号和 4 门课程。
-- 不删除数据库、不删除其他表，也不清空整张表。
BEGIN;
CREATE TABLE IF NOT EXISTS student_accounts (
    student_id VARCHAR(20) PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    password VARCHAR(100) NOT NULL
);
CREATE TABLE IF NOT EXISTS courses (
    course_id VARCHAR(20) PRIMARY KEY,
    course_name VARCHAR(100) NOT NULL,
    teacher_name VARCHAR(100) NOT NULL,
    credits INTEGER NOT NULL CHECK (credits > 0),
    capacity INTEGER NOT NULL CHECK (capacity >= 0),
    remaining INTEGER NOT NULL CHECK (remaining >= 0 AND remaining <= capacity)
);
INSERT INTO student_accounts (student_id, student_name, password) VALUES
    ('20260001', '张三', 'demo123'),
    ('20260002', '李四', 'demo456')
ON CONFLICT (student_id) DO UPDATE SET
    student_name = EXCLUDED.student_name, password = EXCLUDED.password;
INSERT INTO courses (course_id, course_name, teacher_name, credits, capacity, remaining) VALUES
    ('CS001', 'Web应用开发', '王老师', 3, 40, 15),
    ('CS002', '计算机网络', '李老师', 4, 50, 8),
    ('CS003', '数据库原理', '张老师', 3, 40, 0),
    ('CS004', '操作系统', '刘老师', 4, 60, 20)
ON CONFLICT (course_id) DO UPDATE SET
    course_name = EXCLUDED.course_name, teacher_name = EXCLUDED.teacher_name,
    credits = EXCLUDED.credits, capacity = EXCLUDED.capacity, remaining = EXCLUDED.remaining;
COMMIT;
