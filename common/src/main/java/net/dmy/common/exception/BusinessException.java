package net.dmy.common.exception;

import lombok.Getter;

/**
 * 业务异常 用于表示应用程序中的业务逻辑错误
 *
 * @author dmy
 * @date 2025-03-29
 */
@Getter
public class BusinessException extends RuntimeException {

	/**
	 * 错误代码
	 */
	private final Integer code;

	/**
	 * 默认构造函数，使用默认错误码500
	 * @param message 错误消息
	 */
	public BusinessException(String message) {
		super(message);
		this.code = 500;
	}

	/**
	 * 带错误码的构造函数
	 * @param code 错误代码
	 * @param message 错误消息
	 */
	public BusinessException(Integer code, String message) {
		super(message);
		this.code = code;
	}

	/**
	 * 带错误码和原始异常的构造函数
	 * @param code 错误代码
	 * @param message 错误消息
	 * @param cause 原始异常
	 */
	public BusinessException(Integer code, String message, Throwable cause) {
		super(message, cause);
		this.code = code;
	}

}