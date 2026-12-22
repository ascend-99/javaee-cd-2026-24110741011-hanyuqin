-- 知衡 · 班级学业质量管理系统
-- JavaEE8 + MySQL8 数据库初始化脚本
-- 说明：应用首次启动也会自动创建数据库和数据表，本脚本用于手工复现和实验报告留档。

CREATE DATABASE IF NOT EXISTS grade_manager
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE grade_manager;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS classes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    grade_year VARCHAR(20) NOT NULL,
    major VARCHAR(100),
    advisor VARCHAR(50),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS students (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_no VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(50) NOT NULL,
    gender VARCHAR(10) NOT NULL DEFAULT '男',
    class_id BIGINT NOT NULL,
    phone VARCHAR(30),
    email VARCHAR(120),
    status VARCHAR(20) NOT NULL DEFAULT '在读',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_students_class (class_id),
    CONSTRAINT fk_students_class FOREIGN KEY (class_id) REFERENCES classes(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS courses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    credit DECIMAL(4,1) NOT NULL DEFAULT 3.0,
    teacher VARCHAR(50),
    semester VARCHAR(50),
    color VARCHAR(20) DEFAULT 'indigo',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role_code VARCHAR(20) NOT NULL,
    display_name VARCHAR(50) NOT NULL,
    student_id BIGINT,
    avatar_color VARCHAR(20) DEFAULT 'indigo',
    last_login_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_users_student (student_id),
    CONSTRAINT fk_users_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS grades (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    student_id BIGINT NOT NULL,
    course_id BIGINT NOT NULL,
    exam_name VARCHAR(50) NOT NULL,
    exam_date DATE,
    score DECIMAL(5,2) NOT NULL,
    recorded_by VARCHAR(50),
    recorded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    locked TINYINT(1) NOT NULL DEFAULT 0,
    KEY idx_grades_student (student_id),
    KEY idx_grades_course (course_id),
    KEY idx_grades_exam (exam_name),
    CONSTRAINT uk_grades_record UNIQUE (student_id, course_id, exam_name),
    CONSTRAINT fk_grades_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    CONSTRAINT fk_grades_course FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    CONSTRAINT ck_grades_score CHECK (score >= 0 AND score <= 100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS grade_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    grade_id BIGINT,
    student_id BIGINT NOT NULL,
    student_no VARCHAR(30),
    student_name VARCHAR(50),
    course_id BIGINT NOT NULL,
    course_name VARCHAR(100),
    exam_name VARCHAR(50),
    old_score DECIMAL(5,2),
    new_score DECIMAL(5,2),
    action_type VARCHAR(20) NOT NULL,
    changed_by VARCHAR(50),
    reason VARCHAR(300),
    changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_grade_logs_student (student_id),
    KEY idx_grade_logs_course (course_id),
    KEY idx_grade_logs_time (changed_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
