package edu.course.controller;

import edu.course.dao.CourseDao;
import edu.course.model.Course;
import edu.course.service.CourseService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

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
            List<Course> courses = service.getAvailableCourses();
            // 身份展示随已有会话返回；课程 JSON 仍严格保持指南规定的数组结构。
            response.setHeader("X-Student-Id", URLEncoder.encode(id, StandardCharsets.UTF_8));
            Object studentName = session.getAttribute("studentName");
            if (studentName instanceof String name) {
                // HTTP 响应头使用 URL 编码传中文，前端解码后以纯文本显示。
                response.setHeader("X-Student-Name", URLEncoder.encode(name, StandardCharsets.UTF_8));
            }
            JsonResponse.send(response, 200, "SUCCESS", "查询成功", JsonResponse.courses(courses));
        } catch (Exception exception) {
            getServletContext().log("CourseServlet request failed: " + exception.getClass().getName());
            if (!response.isCommitted()) {
                JsonResponse.send(response, 500, "INTERNAL_ERROR", "服务器内部错误", "null");
            }
        }
    }
}
