package net.dmy.common.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author dmy
 * @date 2025−03−29
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {
    private long id;

    private String userName;

    private String nickName;

    private String openId;

    private String email;

    private String phonenumber;

    private String avatar;

    private String password;
}