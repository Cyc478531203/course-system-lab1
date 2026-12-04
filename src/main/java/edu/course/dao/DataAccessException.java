package edu.course.dao;

/** 基础设施故障向上传递；不携带密码、连接串或驱动的敏感异常文本。 */
final class DataAccessException extends RuntimeException {
    DataAccessException() {
        super("数据库访问失败");
    }
}
