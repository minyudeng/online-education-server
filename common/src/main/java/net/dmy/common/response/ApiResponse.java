package net.dmy.common.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 统一API响应封装 所有接口的标准返回格式
 *
 * @author dmy
 * @date 2025-03-29
 * @param <T> 响应数据类型
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> implements Serializable {

	/**
	 * 响应状态码 200-成功，其他-失败
	 */
	private Integer code;

	/**
	 * 响应消息
	 */
	private String message;

	/**
	 * 响应数据
	 */
	private T data;

	/**
	 * 时间戳
	 */
	private long timestamp = System.currentTimeMillis();

	/**
	 * 成功响应
	 * @param <T> 数据类型
	 * @return 带默认成功信息的API响应
	 */
	public static <T> ApiResponse<T> success() {
		ApiResponse<T> response = new ApiResponse<>();
		response.setCode(200);
		response.setMessage("操作成功");
		return response;
	}

	/**
	 * 成功响应（带数据）
	 * @param data 响应数据
	 * @param <T> 数据类型
	 * @return 带数据的成功API响应
	 */
	public static <T> ApiResponse<T> success(T data) {
		ApiResponse<T> response = new ApiResponse<>();
		response.setCode(200);
		response.setMessage("操作成功");
		response.setData(data);
		return response;
	}

	/**
	 * 成功响应（带消息和数据）
	 * @param message 响应消息
	 * @param data 响应数据
	 * @param <T> 数据类型
	 * @return 带消息和数据的成功API响应
	 */
	public static <T> ApiResponse<T> success(String message, T data) {
		ApiResponse<T> response = new ApiResponse<>();
		response.setCode(200);
		response.setMessage(message);
		response.setData(data);
		return response;
	}

	/**
	 * 错误响应
	 * @param <T> 数据类型
	 * @return 带默认错误信息的API响应
	 */
	public static <T> ApiResponse<T> error() {
		ApiResponse<T> response = new ApiResponse<>();
		response.setCode(500);
		response.setMessage("操作失败");
		return response;
	}

	/**
	 * 错误响应（带消息）
	 * @param message 错误消息
	 * @param <T> 数据类型
	 * @return 带错误消息的API响应
	 */
	public static <T> ApiResponse<T> error(String message) {
		ApiResponse<T> response = new ApiResponse<>();
		response.setCode(500);
		response.setMessage(message);
		return response;
	}

	/**
	 * 错误响应（带状态码和消息）
	 * @param code 错误状态码
	 * @param message 错误消息
	 * @param <T> 数据类型
	 * @return 带状态码和错误消息的API响应
	 */
	public static <T> ApiResponse<T> error(Integer code, String message) {
		ApiResponse<T> response = new ApiResponse<>();
		response.setCode(code);
		response.setMessage(message);
		return response;
	}

}