package edu.course.service;

import edu.course.dao.CourseDao;
import edu.course.model.Course;
import edu.course.model.Student;
import edu.course.model.StudentAccount;
import java.util.List;
import java.util.Objects;

/** 业务层：仅依赖传入的 DAO 与公共 Model，不了解 HTTP、Session 或 SQL。 */
public class CourseService {
    private final CourseDao dao;

    public CourseService(CourseDao dao) {
        this.dao = Objects.requireNonNull(dao, "dao 不能为 null");
    }

    public Student login(String studentId, String password) {
        if (studentId == null || studentId.isBlank() || password == null || password.isBlank()) {
            return null;
        }
        StudentAccount account = dao.findStudentById(studentId);
        if (account == null || !password.equals(account.password())) {
            return null;
        }
        // 不将含密码的 StudentAccount 返回给 Controller。
        return new Student(account.studentId(), account.studentName());
    }

    public List<Course> getAvailableCourses() {
        // DAO 已按编号升序返回；筛选保留原顺序，并返回不可修改的列表。
        return dao.findAllCourses().stream().filter(course -> course.remaining() > 0).toList();
    }
}
