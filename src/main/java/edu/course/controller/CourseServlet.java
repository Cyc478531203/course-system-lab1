package edu.course.controller;

import edu.course.dao.CourseDao;
import edu.course.service.CourseService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/** 控制层只检查会话；剩余名额的筛选属于 Service。 */
@WebServlet("/api/courses")
public class CourseServlet extends HttpServlet {
    private final CourseService service = new CourseService(new CourseDao());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            HttpSession session = request.getSession(false);
            Object studentId = session == null ? null : session.getAttribute("studentId");
            if (!(studentId instanceof String id) || id.isBlank()) {
                JsonResponse.send(response, 401, "UNAUTHORIZED", "请先登录", "null");
                return;
            }
            JsonResponse.send(response, 200, "SUCCESS", "查询成功",
                    JsonResponse.courses(service.getAvailableCourses()));
        } catch (Exception exception) {
            getServletContext().log("CourseServlet request failed: " + exception.getClass().getName());
            if (!response.isCommitted()) {
                JsonResponse.send(response, 500, "INTERNAL_ERROR", "服务器内部错误", "null");
            }
        }
    }
}
