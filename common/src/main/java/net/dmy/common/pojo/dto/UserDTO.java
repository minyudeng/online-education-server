package net.dmy.common.pojo.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 用户数据传输对象
 * 用于在微服务之间传输用户信息
 * 包含系统用户信息和个人资料信息
 * 
 * @author dmy
 * @date 2025−03−29
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {
    // 系统用户信息
    private Long id;
    private String userName;
    private String password;
    private String openId;
    private String status;
    
    // 用户个人资料
    private String nickName;
    private String realName;
    private String gender;
    @JsonFormat(pattern="yyyy-MM-dd")
    private Date birthday;
    private String email;
    private String phonenumber;
    private String avatar;
    private String address;
    private String education;
    private String introduction;
}