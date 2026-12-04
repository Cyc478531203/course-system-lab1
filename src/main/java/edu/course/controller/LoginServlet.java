package edu.course.controller;

import edu.course.dao.CourseDao;
import edu.course.model.Student;
import edu.course.service.CourseService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/** 控制层：处理 POST 表单、Session 与 HTTP 响应，身份验证交给 Service。 */
@WebServlet("/api/login")
public class LoginServlet extends HttpServlet {
    private final CourseService service = new CourseService(new CourseDao());

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            request.setCharacterEncoding("UTF-8"); // 必须早于读取任何表单参数。
            String contentType = request.getContentType();
            if (request.getQueryString() != null || contentType == null
                    || !"application/x-www-form-urlencoded".equalsIgnoreCase(contentType.split(";", 2)[0].trim())) {
                invalidParameter(request, response);
                return;
            }
            String[] ids = request.getParameterValues("studentId");
            String[] passwords = request.getParameterValues("password");
            if (!singleValue(ids) || !singleValue(passwords)) {
                invalidParameter(request, response);
                return;
            }
            Student student = service.login(ids[0], passwords[0]);
            invalidateSession(request);
            if (student == null) {
                JsonResponse.send(response, 401, "INVALID_CREDENTIALS", "学号或密码错误", "null");
                return;
            }
            HttpSession session = request.getSession(true);
            session.setAttribute("studentId", student.studentId());
            session.setAttribute("studentName", student.studentName());
            session.setMaxInactiveInterval(1800);
            JsonResponse.send(response, 200, "SUCCESS", "登录成功", JsonResponse.student(student));
        } catch (Exception exception) {
            invalidateSession(request);
            // 不记录异常消息、密码、连接串或 Session ID，避免泄露驱动中的凭证。
            getServletContext().log("LoginServlet request failed: " + exception.getClass().getName());
            if (!response.isCommitted()) {
                JsonResponse.send(response, 500, "INTERNAL_ERROR", "服务器内部错误", "null");
            }
        }
    }

    private static boolean singleValue(String[] values) {
        return values != null && values.length == 1 && values[0] != null && !values[0].isBlank();
    }

    private static void invalidParameter(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        invalidateSession(request);
        JsonResponse.send(response, 400, "INVALID_PARAMETER", "学号和密码参数无效", "null");
    }

    private static void invalidateSession(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            try {
                session.invalidate();
            } catch (IllegalStateException ignored) {
                // 并发请求可能已经使同一个旧 Session 失效。
            }
        }
    }
}
