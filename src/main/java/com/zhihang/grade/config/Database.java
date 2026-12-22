package com.zhihang.grade.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * MySQL8 连接与建表。
 * 默认连接本机 grade_manager 数据库；可通过环境变量或 JVM 参数覆盖：
 * GRADE_DB_URL / GRADE_DB_USER / GRADE_DB_PASSWORD
 */
public final class Database {

    private static final String DB_NAME = "grade_manager";
    private static final String HOST = "localhost:3306";
    private static final String PARAMS =
            "?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai"
                    + "&useSSL=false&allowPublicKeyRetrieval=true";
    private static final String SERVER_URL = "jdbc:mysql://" + HOST + "/" + PARAMS;
    private static final String DEFAULT_URL = "jdbc:mysql://" + HOST + "/" + DB_NAME + PARAMS;

    private static volatile boolean initialized;

    private Database() {
    }

    public static String url() {
        String custom = System.getProperty("grade.db.url");
        if (custom != null && !custom.isBlank()) {
            return custom;
        }
        String env = System.getenv("GRADE_DB_URL");
        if (env != null && !env.isBlank()) {
            return env;
        }
        return DEFAULT_URL;
    }

    public static String user() {
        String value = System.getProperty("grade.db.user");
        if (value == null || value.isBlank()) {
            value = System.getenv("GRADE_DB_USER");
        }
        return value == null || value.isBlank() ? "root" : value;
    }

    public static String password() {
        String value = System.getProperty("grade.db.password");
        if (value == null) {
            value = System.getenv("GRADE_DB_PASSWORD");
        }
        return value == null ? "123456" : value;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url(), user(), password());
    }

    public static synchronized void initialize() {
        if (initialized) {
            return;
        }
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            ensureDatabase();
            try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
                for (String ddl : schema()) {
                    statement.execute(ddl);
                }
            }
            try (Connection connection = getConnection()) {
                ensureColumn(connection, "grades", "locked",
                        "ALTER TABLE grades ADD COLUMN locked TINYINT(1) NOT NULL DEFAULT 0");
            }
            initialized = true;
        } catch (ClassNotFoundException ex) {
            throw new IllegalStateException("未找到 MySQL8 驱动", ex);
        } catch (SQLException ex) {
            throw new IllegalStateException("MySQL 初始化失败：" + ex.getMessage(), ex);
        }
    }

    private static void ensureColumn(Connection connection, String table, String column, String ddl)
            throws SQLException {
        try (ResultSet columns = connection.getMetaData().getColumns(
                connection.getCatalog(), null, table, column)) {
            if (columns.next()) {
                return;
            }
        }
        try (Statement statement = connection.createStatement()) {
            statement.execute(ddl);
        }
    }

    private static void ensureDatabase() throws SQLException {
        String configured = url();
        if (!configured.equals(DEFAULT_URL)) {
            return;
        }
        try (Connection connection = DriverManager.getConnection(SERVER_URL, user(), password());
             Statement statement = connection.createStatement()) {
            statement.execute("CREATE DATABASE IF NOT EXISTS " + DB_NAME
                    + " CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        }
    }

    private static List<String> schema() {
        List<String> list = new ArrayList<>();
        list.add("CREATE TABLE IF NOT EXISTS classes ("
                + " id BIGINT AUTO_INCREMENT PRIMARY KEY,"
                + " name VARCHAR(100) NOT NULL,"
                + " grade_year VARCHAR(20) NOT NULL,"
                + " major VARCHAR(100),"
                + " advisor VARCHAR(50),"
                + " created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        list.add("CREATE TABLE IF NOT EXISTS students ("
                + " id BIGINT AUTO_INCREMENT PRIMARY KEY,"
                + " student_no VARCHAR(30) NOT NULL UNIQUE,"
                + " name VARCHAR(50) NOT NULL,"
                + " gender VARCHAR(10) NOT NULL DEFAULT '男',"
                + " class_id BIGINT NOT NULL,"
                + " phone VARCHAR(30),"
                + " email VARCHAR(120),"
                + " status VARCHAR(20) NOT NULL DEFAULT '在读',"
                + " created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                + " KEY idx_students_class (class_id),"
                + " CONSTRAINT fk_students_class FOREIGN KEY (class_id) REFERENCES classes(id)"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        list.add("CREATE TABLE IF NOT EXISTS courses ("
                + " id BIGINT AUTO_INCREMENT PRIMARY KEY,"
                + " code VARCHAR(30) NOT NULL UNIQUE,"
                + " name VARCHAR(100) NOT NULL,"
                + " credit DECIMAL(4,1) NOT NULL DEFAULT 3.0,"
                + " teacher VARCHAR(50),"
                + " semester VARCHAR(50),"
                + " color VARCHAR(20) DEFAULT 'indigo',"
                + " created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        list.add("CREATE TABLE IF NOT EXISTS users ("
                + " id BIGINT AUTO_INCREMENT PRIMARY KEY,"
                + " username VARCHAR(50) NOT NULL UNIQUE,"
                + " password_hash VARCHAR(100) NOT NULL,"
                + " role_code VARCHAR(20) NOT NULL,"
                + " display_name VARCHAR(50) NOT NULL,"
                + " student_id BIGINT,"
                + " avatar_color VARCHAR(20) DEFAULT 'indigo',"
                + " last_login_at TIMESTAMP,"
                + " created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                + " KEY idx_users_student (student_id),"
                + " CONSTRAINT fk_users_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        list.add("CREATE TABLE IF NOT EXISTS grades ("
                + " id BIGINT AUTO_INCREMENT PRIMARY KEY,"
                + " student_id BIGINT NOT NULL,"
                + " course_id BIGINT NOT NULL,"
                + " exam_name VARCHAR(50) NOT NULL,"
                + " exam_date DATE,"
                + " score DECIMAL(5,2) NOT NULL,"
                + " recorded_by VARCHAR(50),"
                + " recorded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                + " updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                + " locked TINYINT(1) NOT NULL DEFAULT 0,"
                + " KEY idx_grades_student (student_id),"
                + " KEY idx_grades_course (course_id),"
                + " KEY idx_grades_exam (exam_name),"
                + " CONSTRAINT uk_grades_record UNIQUE (student_id, course_id, exam_name),"
                + " CONSTRAINT fk_grades_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,"
                + " CONSTRAINT fk_grades_course FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,"
                + " CONSTRAINT ck_grades_score CHECK (score >= 0 AND score <= 100)"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        list.add("CREATE TABLE IF NOT EXISTS grade_logs ("
                + " id BIGINT AUTO_INCREMENT PRIMARY KEY,"
                + " grade_id BIGINT,"
                + " student_id BIGINT NOT NULL,"
                + " student_no VARCHAR(30),"
                + " student_name VARCHAR(50),"
                + " course_id BIGINT NOT NULL,"
                + " course_name VARCHAR(100),"
                + " exam_name VARCHAR(50),"
                + " old_score DECIMAL(5,2),"
                + " new_score DECIMAL(5,2),"
                + " action_type VARCHAR(20) NOT NULL,"
                + " changed_by VARCHAR(50),"
                + " reason VARCHAR(300),"
                + " changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                + " KEY idx_grade_logs_student (student_id),"
                + " KEY idx_grade_logs_course (course_id),"
                + " KEY idx_grade_logs_time (changed_at)"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        return list;
    }
}
