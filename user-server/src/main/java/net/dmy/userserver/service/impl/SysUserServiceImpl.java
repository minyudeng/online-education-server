package net.dmy.userserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dmy.common.exception.BusinessException;
import net.dmy.common.pojo.dto.UserDTO;
import net.dmy.userserver.entity.SysMenu;
import net.dmy.userserver.entity.SysRole;
import net.dmy.userserver.entity.SysUser;
import net.dmy.userserver.entity.SysUserRole;
import net.dmy.userserver.entity.SysRoleMenu;
import net.dmy.userserver.mapper.SysMenuMapper;
import net.dmy.userserver.mapper.SysRoleMapper;
import net.dmy.userserver.mapper.SysUserMapper;
import net.dmy.userserver.mapper.SysUserRoleMapper;
import net.dmy.userserver.mapper.SysRoleMenuMapper;
import net.dmy.userserver.service.SysUserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 系统用户服务实现类 实现用户信息的查询、修改等业务逻辑
 *
 * @author dmy
 * @date 2025-03-29
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

	private final SysUserMapper sysUserMapper;
	private final SysRoleMapper sysRoleMapper;
	private final SysMenuMapper sysMenuMapper;
	private final SysUserRoleMapper sysUserRoleMapper;
	private final SysRoleMenuMapper sysRoleMenuMapper;

	/**
	 * 根据用户名查询用户信息
	 * @param username 用户名
	 * @return 用户对象，如果不存在则返回null
	 */
	@Override
	public UserDTO getUserByUserName(String username) {
		SysUser sysUser = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUserName, username));
		if (sysUser == null) {
			return null;
		}
		return convertToUserDTO(sysUser);
	}

	@Transactional(rollbackFor = Exception.class)
	@Override
	public boolean insertUser(UserDTO userDTO) {
		try {
			SysUser user = SysUser.builder()
				.userName(userDTO.getUserName())
				.nickName(userDTO.getNickName())
				.openId(userDTO.getOpenId())
				.email(userDTO.getEmail())
				.password(userDTO.getPassword())
				.phonenumber(userDTO.getPhonenumber())
					.status("1")
					.delFlag("1")
				.createTime(new Timestamp(System.currentTimeMillis()))
				.createBy("1L")
				.build();
			sysUserMapper.insert(user);
			SysUser newUser = sysUserMapper
				.selectOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUserName, user.getUserName()));
			sysUserRoleMapper.insert(SysUserRole.builder().uid(newUser.getId()).rid(4L).build());
			return true;
		}
		catch (Exception e) {
			throw new BusinessException(e.getMessage());
		}
	}

	@Override
	public UserDTO getCurrentUser() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth != null && auth.isAuthenticated()) {
			String username = auth.getName();
			return getUserByUserName(username);
		}
		return null;
	}

	@Override
	public List<String> getUserRoles(Long userId) {
		try {
			// 查询用户角色信息
			List<SysUserRole> userRoles = sysUserRoleMapper.selectList(
					new LambdaQueryWrapper<SysUserRole>()
							.eq(SysUserRole::getUid, userId)
			);

			if (userRoles.isEmpty()) {
				log.warn("用户[{}]没有分配角色，返回默认游客角色", userId);
				return List.of("GUEST");
			}

			// 提取角色ID列表
			List<Long> roleIds = userRoles.stream()
					.map(SysUserRole::getRid)
					.collect(Collectors.toList());

			// 查询角色信息 - 修复已弃用的方法
			List<SysRole> roles = roleIds.isEmpty() ? new ArrayList<>() :
				sysRoleMapper.selectList(new LambdaQueryWrapper<SysRole>()
					.in(SysRole::getId, roleIds));

			// 提取角色编码
			return roles.stream()
					.map(SysRole::getRoleKey)
					.collect(Collectors.toList());
		} catch (Exception e) {
			log.error("获取用户角色失败: {}", e.getMessage(), e);
			// 发生错误时返回默认游客角色
			return List.of("GUEST");
		}
	}

	@Override
	public List<String> getUserPermissions(Long userId) {
		try {
			// 获取用户角色
			List<SysUserRole> userRoles = sysUserRoleMapper.selectList(
					new LambdaQueryWrapper<SysUserRole>()
							.eq(SysUserRole::getUid, userId)
			);

			if (userRoles.isEmpty()) {
				log.warn("用户[{}]没有分配角色，无法获取权限", userId);
				return new ArrayList<>();
			}

			// 提取角色ID
			List<Long> roleIds = userRoles.stream()
					.map(SysUserRole::getRid)
					.toList();

			// 从数据库查询角色对应的权限信息
			// 1. 查询角色-菜单关联
			List<SysRoleMenu> roleMenus = sysRoleMenuMapper.selectList(
				new LambdaQueryWrapper<SysRoleMenu>()
					.in(SysRoleMenu::getRid, roleIds)
			);
			
			if (roleMenus.isEmpty()) {
				log.warn("角色[{}]没有分配权限，使用默认权限配置", roleIds);
				return List.of("");
			}
			
			// 2. 提取菜单ID列表
			List<Long> menuIds = roleMenus.stream()
				.map(SysRoleMenu::getMid)
				.distinct()
				.toList();
				
			// 3. 查询菜单包含的权限
			List<SysMenu> menus = menuIds.isEmpty() ? new ArrayList<>() :
				sysMenuMapper.selectList(new LambdaQueryWrapper<SysMenu>()
					.in(SysMenu::getId, menuIds)
					.isNotNull(SysMenu::getPerms)
					.ne(SysMenu::getPerms, ""));
					
			// 4. 提取权限标识
			return menus.stream()
				.map(SysMenu::getPerms)
				.distinct()
				.collect(Collectors.toList());
				
		} catch (Exception e) {
			log.error("获取用户权限失败: {}",e.getMessage(),e);
			return new ArrayList<>();
		}
	}

	/**
	 * 将SysUser实体转换为UserDTO
	 */
	private UserDTO convertToUserDTO(SysUser sysUser) {
		if (sysUser == null) {
			return null;
		}

		return UserDTO.builder()
				.id(sysUser.getId())
				.userName(sysUser.getUserName())
				.nickName(sysUser.getNickName())
				.openId(sysUser.getOpenId())
				.email(sysUser.getEmail())
				.phonenumber(sysUser.getPhonenumber())
				.avatar(sysUser.getAvatar())
				.password(sysUser.getPassword())
				.build();
	}

	/**
	 * 将UserDTO转换为SysUser实体
	 */
	private SysUser convertToSysUser(UserDTO userDTO) {
		if (userDTO == null) {
			return null;
		}

		return SysUser.builder()
				.id(userDTO.getId())
				.userName(userDTO.getUserName())
				.nickName(userDTO.getNickName())
				.openId(userDTO.getOpenId())
				.email(userDTO.getEmail())
				.phonenumber(userDTO.getPhonenumber())
				.avatar(userDTO.getAvatar())
				.password(userDTO.getPassword())
				.build();
	}

}