package net.dmy.userserver.service;

import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletRequest;
import net.dmy.common.pojo.dto.UserDTO;
import net.dmy.common.response.PageResult;
import net.dmy.userserver.dto.UserDetailDTO;
import net.dmy.userserver.dto.UserListDTO;
import net.dmy.userserver.entity.SysRole;
import net.dmy.userserver.entity.SysUser;

import java.util.List;

/**
 * 系统用户服务接口 提供用户增删改查等基础功能
 *
 * @author dmy
 * @date 2025-03-29
 */
public interface SysUserService extends IService<SysUser> {

	UserDTO getUserById(Long id);

	/**
	 * 根据用户名查询用户信息
	 * @param username 用户名
	 * @return 用户对象，如果不存在则返回null
	 */
	UserDTO getUserByUserName(String username);

	/**
	 * 新增用户
	 * @param userDTO 用户信息
	 * @return 是否成功
	 */
	boolean insertUser(UserDTO userDTO);

	/**
	 * 更新用户信息
	 * @param userDTO 用户信息
	 * @return 是否成功
	 */
	boolean updateUser(UserDTO userDTO);

	/**
	 * 获取当前登录用户信息
	 * @param request HTTP请求
	 * @return 当前用户信息
	 */
	UserDTO getCurrentUser(HttpServletRequest request);

	/**
	 * 获取用户角色列表
	 */
	List<String> getUserRoles(Long userId);

	/**
	 * 获取用户权限列表
	 */
	List<String> getUserPermissions(Long userId);

	/**
	 * 获取用户列表
	 * @param pageNum 页码
	 * @param pageSize 每页数量
	 * @param userName 用户名关键字
	 * @param status 状态
	 * @return 用户列表
	 */
	PageResult<UserListDTO> getUserList(int pageNum, int pageSize, String userName, String status);

	/**
	 * 获取用户详情
	 * @param userId 用户ID
	 * @return 用户详情
	 */
	UserDetailDTO getUserDetail(Long userId);

	/**
	 * 修改用户状态
	 * @param userId 用户ID
	 * @param status 状态
	 */
	void changeUserStatus(Long userId, String status);

	/**
	 * 分配用户角色
	 * @param userId 用户ID
	 * @param roleIds 角色ID列表
	 */
	void assignUserRoles(Long userId, List<Long> roleIds);

	/**
	 * 根据用户名获取用户信息
	 * @param username 用户名
	 * @return 用户信息
	 */
	SysUser getByUserName(String username);

    Boolean updatePassword(String newPassword, String oldPassword, Long userId);
}