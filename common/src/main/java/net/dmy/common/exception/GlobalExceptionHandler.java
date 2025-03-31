package net.dmy.common.exception;

import lombok.extern.slf4j.Slf4j;
import net.dmy.common.response.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * 全局异常处理器 捕获并处理应用程序中的各种异常，统一异常处理和响应格式
 *
 * @author dmy
 * @date 2025-03-29
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

	/**
	 * 处理业务异常
	 * @param e 业务异常
	 * @return 统一API响应
	 */
	@ExceptionHandler(BusinessException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public ApiResponse<String> handleBusinessException(BusinessException e) {
		log.error("业务异常: {}", e.getMessage(), e);
		return ApiResponse.error(e.getCode(), e.getMessage());
	}

	/**
	 * 处理参数验证异常
	 * @param e 参数验证异常
	 * @return 统一API响应
	 */
	@ExceptionHandler(MethodArgumentNotValidException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public ApiResponse<String> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
		String errorMessage = e.getBindingResult()
			.getFieldErrors()
			.stream()
			.map(FieldError::getDefaultMessage)
			.collect(Collectors.joining(", "));
		log.error("参数验证异常: {}", errorMessage);
		return ApiResponse.error(400, errorMessage);
	}

	/**
	 * 处理绑定异常
	 * @param e 绑定异常
	 * @return 统一API响应
	 */
	@ExceptionHandler(BindException.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public ApiResponse<String> handleBindException(BindException e) {
		String errorMessage = e.getBindingResult()
			.getFieldErrors()
			.stream()
			.map(FieldError::getDefaultMessage)
			.collect(Collectors.joining(", "));
		log.error("绑定异常: {}", errorMessage);
		return ApiResponse.error(400, errorMessage);
	}

	/**
	 * 处理其他所有未捕获的异常
	 * @param e 异常
	 * @return 统一API响应
	 */
	@ExceptionHandler(Exception.class)
	@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
	public ApiResponse<String> handleException(Exception e) {
		log.error("系统异常: {}", e.getMessage(), e);
		return ApiResponse.error(500, "系统繁忙，请稍后再试");
	}

}