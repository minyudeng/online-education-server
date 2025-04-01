package net.dmy.userserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import net.dmy.common.pojo.dto.UserDTO;
import net.dmy.userserver.entity.SysUser;

/**
 * 系统用户服务接口 提供用户增删改查等基础功能
 *
 * @author dmy
 * @date 2025-03-29
 */
public interface SysUserService extends IService<SysUser> {

	/**
	 * 根据用户名查询用户信息
	 * @param username 用户名
	 * @return 用户对象，如果不存在则返回null
	 */
	UserDTO getUserByUserName(String username);

	boolean insertUser(UserDTO userDTO);

}