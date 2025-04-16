package net.dmy.authservice.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author dmy
 */
@Data
@TableName("login_log")
public class LoginLog {

	@TableId(type = IdType.AUTO)
	private Long id;

	private Long userId;

	private LocalDateTime loginTime;

	private String ipAddress;

	private String location;

	private String userAgent;

}