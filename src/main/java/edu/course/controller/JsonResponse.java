package edu.course.controller;

import edu.course.model.Course;
import edu.course.model.Student;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/** Controller 本层辅助类：仅用标准 Java 序列化本实验固定 JSON 结构。 */
final class JsonResponse {
    private JsonResponse() {}

    static void send(HttpServletResponse response, int status, String code, String message, String data)
            throws IOException {
        response.setStatus(status);
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json; charset=UTF-8");
        response.setHeader("Cache-Control", "no-store");
        response.getWriter().write("{\"code\":" + quote(code) + ",\"message\":" + quote(message)
                + ",\"data\":" + data + "}");
    }

    static String student(Student student) {
        return "{\"studentId\":" + quote(student.studentId())
                + ",\"studentName\":" + quote(student.studentName()) + "}";
    }

    static String courses(List<Course> courses) {
        return courses.stream().map(course -> "{\"courseId\":" + quote(course.courseId())
                + ",\"courseName\":" + quote(course.courseName())
                + ",\"teacherName\":" + quote(course.teacherName())
                + ",\"credits\":" + course.credits()
                + ",\"capacity\":" + course.capacity()
                + ",\"remaining\":" + course.remaining() + "}")
                .collect(Collectors.joining(",", "[", "]"));
    }

    private static String quote(String value) {
        StringBuilder json = new StringBuilder("\"");
        for (int i = 0; i < value.length(); i++) {
            char character = value.charAt(i);
            switch (character) {
                case '"' -> json.append("\\\"");
                case '\\' -> json.append("\\\\");
                case '\b' -> json.append("\\b");
                case '\f' -> json.append("\\f");
                case '\n' -> json.append("\\n");
                case '\r' -> json.append("\\r");
                case '\t' -> json.append("\\t");
                default -> {
                    if (character < 0x20) {
                        json.append(String.format("\\u%04x", (int) character));
                    } else {
                        json.append(character);
                    }
                }
            }
        }
        return json.append('"').toString();
    }
}
