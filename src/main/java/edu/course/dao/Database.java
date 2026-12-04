package edu.course.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** DAO 层内部的连接辅助类：只从 Tomcat 进程环境变量读取配置。 */
final class Database {
    private Database() {}

    static Connection open() throws SQLException {
        String url = System.getenv("COURSE_DB_URL");
        String user = System.getenv("COURSE_DB_USER");
        String password = System.getenv("COURSE_DB_PASSWORD");
        if (url == null || url.isBlank() || user == null || user.isBlank()
                || password == null) {
            throw new DataAccessException();
        }
        try {
            // 显式通过 Web 应用类加载器加载 WAR 自带的 JDBC 驱动。
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException exception) {
            throw new DataAccessException();
        }
        return DriverManager.getConnection(url, user, password);
    }
}
