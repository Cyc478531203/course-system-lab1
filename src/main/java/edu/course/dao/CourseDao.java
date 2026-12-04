package edu.course.dao;

import edu.course.model.Course;
import edu.course.model.StudentAccount;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** 数据访问层：查询、映射、释放 JDBC 资源，不验证密码，也不筛选可选课程。 */
public class CourseDao {
    // 构造时不连接、不初始化数据库，避免容器创建 Servlet 时覆盖数据。
    public CourseDao() {}

    public StudentAccount findStudentById(String studentId) {
        if (studentId == null || studentId.isEmpty()) {
            return null;
        }
        String sql = "SELECT student_id, student_name, password FROM student_accounts WHERE student_id = ?";
        try (Connection connection = Database.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, studentId);
            try (ResultSet rows = statement.executeQuery()) {
                if (rows.next() && studentId.equals(rows.getString("student_id"))) {
                    return new StudentAccount(rows.getString("student_id"),
                            rows.getString("student_name"), rows.getString("password"));
                }
                return null;
            }
        } catch (SQLException exception) {
            throw new DataAccessException();
        }
    }

    public List<Course> findAllCourses() {
        String sql = "SELECT course_id, course_name, teacher_name, credits, capacity, remaining "
                + "FROM courses ORDER BY course_id ASC";
        try (Connection connection = Database.open();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            List<Course> courses = new ArrayList<>();
            while (rows.next()) {
                courses.add(new Course(rows.getString("course_id"), rows.getString("course_name"),
                        rows.getString("teacher_name"), rows.getInt("credits"),
                        rows.getInt("capacity"), rows.getInt("remaining")));
            }
            return List.copyOf(courses);
        } catch (SQLException exception) {
            // 不把数据库故障伪装为“没有课程”。
            throw new DataAccessException();
        }
    }
}
