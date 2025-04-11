package net.dmy.common.exception;

/**
 * 未授权异常
 * 当用户未登录或token已失效时抛出
 *
 * @author dmy
 * @date 2025-06-18
 */
public class UnauthorizedException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public UnauthorizedException(String message) {
        super(message);
    }

    public UnauthorizedException(String message, Throwable cause) {
        super(message, cause);
    }
}