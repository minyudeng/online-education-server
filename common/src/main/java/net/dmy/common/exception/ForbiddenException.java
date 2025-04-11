package net.dmy.common.exception;

/**
 * 禁止访问异常
 * 当用户没有足够权限访问资源时抛出
 *
 * @author dmy
 * @date 2025-06-18
 */
public class ForbiddenException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ForbiddenException(String message) {
        super(message);
    }

    public ForbiddenException(String message, Throwable cause) {
        super(message, cause);
    }
}