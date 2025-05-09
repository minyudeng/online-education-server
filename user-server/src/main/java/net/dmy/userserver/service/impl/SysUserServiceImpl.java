package net.dmy.userserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dmy.common.exception.BusinessException;
import net.dmy.common.pojo.dto.UserDTO;
import net.dmy.common.response.PageResult;
import net.dmy.userserver.dto.UserDetailDTO;
import net.dmy.userserver.dto.UserListDTO;
import net.dmy.userserver.entity.*;
import net.dmy.userserver.mapper.SysMenuMapper;
import net.dmy.userserver.mapper.SysRoleMapper;
import net.dmy.userserver.mapper.SysUserMapper;
import net.dmy.userserver.mapper.SysUserRoleMapper;
import net.dmy.userserver.mapper.SysRoleMenuMapper;
import net.dmy.userserver.mapper.UserProfileMapper;
import net.dmy.userserver.service.SysUserService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import jakarta.servlet.http.HttpServletRequest;
import net.dmy.common.utils.JwtUtil;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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

	private final UserProfileMapper userProfileMapper;

	private final JwtUtil jwtUtil;

	@Override
	public UserDTO getUserById(Long id) {
		SysUser sysUser = sysUserMapper.selectById(id);
		if (sysUser == null) {
			throw new BusinessException("找不到该用户");
		}

		return convertToUserDTO(sysUser);
	}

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
			// 1. 构建并插入系统用户记录
			SysUser user = SysUser.builder()
				.userName(userDTO.getUserName())
				.openId(userDTO.getOpenId())
				.password(userDTO.getPassword())
				.status("0")
				.delFlag("0")
				.createTime(new Timestamp(System.currentTimeMillis()))
				.createBy("system")
				.build();
			sysUserMapper.insert(user);

			// 2. 查询新插入用户的ID
			SysUser newUser = sysUserMapper
				.selectOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUserName, user.getUserName()));

			// 3. 插入默认角色
			sysUserRoleMapper.insert(SysUserRole.builder().uid(newUser.getId()).rid(4L).build());

			// 4. 创建用户个人资料
			UserProfile profile = UserProfile.builder()
				.userId(newUser.getId())
				.nickName(userDTO.getNickName())
				.email(userDTO.getEmail())
				.phonenumber(userDTO.getPhonenumber())
				.avatar(userDTO.getAvatar())
				.introduction(userDTO.getIntroduction())
				.realName(userDTO.getRealName())
				.gender(userDTO.getGender())
				.birthday(userDTO.getBirthday())
				.address(userDTO.getAddress())
				.education(userDTO.getEducation())
				.createTime(new Timestamp(System.currentTimeMillis()))
				.build();
			userProfileMapper.insert(profile);

			return true;
		}
		catch (Exception e) {
			log.error("创建用户失败: {}", e.getMessage(), e);
			throw new BusinessException(e.getMessage());
		}
	}

	@Override
	public UserDTO getCurrentUser(HttpServletRequest request) {
		try {
			// 获取Authorization头
			String authHeader = request.getHeader("Authorization");

			// 从Authorization头获取Token
			String token = jwtUtil.getToken(authHeader);
			if (token == null) {
				log.error("未提供有效的认证令牌");
				throw new BusinessException("用户未认证");
			}

			// 从token中获取用户名
			String username = jwtUtil.extractUsername(token);
			if (username == null) {
				log.error("从令牌中无法提取用户名");
				throw new BusinessException("无效的认证令牌");
			}

			// 查询用户信息
			return getUserByUserName(username);
		}
		catch (Exception e) {
			log.error("获取当前用户信息失败: {}", e.getMessage(), e);
			throw new BusinessException("获取当前用户信息失败: " + e.getMessage());
		}
	}

	@Override
	public List<String> getUserRoles(Long userId) {
		try {
			// 查询用户角色信息
			List<SysUserRole> userRoles = sysUserRoleMapper
				.selectList(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUid, userId));

			if (userRoles.isEmpty()) {
				log.warn("用户[{}]没有分配角色，返回默认游客角色", userId);
				return List.of("GUEST");
			}

			// 提取角色ID列表
			List<Long> roleIds = userRoles.stream().map(SysUserRole::getRid).collect(Collectors.toList());

			// 查询角色信息
			List<SysRole> roles = roleIds.isEmpty() ? new ArrayList<>()
					: sysRoleMapper.selectList(new LambdaQueryWrapper<SysRole>().in(SysRole::getId, roleIds));

			// 提取角色编码
			return roles.stream().map(SysRole::getRoleKey).collect(Collectors.toList());
		}
		catch (Exception e) {
			log.error("获取用户角色失败: {}", e.getMessage(), e);
			// 发生错误时返回默认游客角色
			return List.of("GUEST");
		}
	}

	@Override
	public List<String> getUserPermissions(Long userId) {
		try {
			// 获取用户角色
			List<SysUserRole> userRoles = sysUserRoleMapper
				.selectList(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUid, userId));

			if (userRoles.isEmpty()) {
				log.warn("用户[{}]没有分配角色，无法获取权限", userId);
				return new ArrayList<>();
			}

			// 提取角色ID
			List<Long> roleIds = userRoles.stream().map(SysUserRole::getRid).toList();

			// 从数据库查询角色对应的权限信息
			// 1. 查询角色-菜单关联
			List<SysRoleMenu> roleMenus = sysRoleMenuMapper
				.selectList(new LambdaQueryWrapper<SysRoleMenu>().in(SysRoleMenu::getRid, roleIds));

			if (roleMenus.isEmpty()) {
				log.warn("角色[{}]没有分配权限，使用默认权限配置", roleIds);
				return List.of("");
			}

			// 2. 提取菜单ID列表
			List<Long> menuIds = roleMenus.stream().map(SysRoleMenu::getMid).distinct().toList();

			// 3. 查询菜单包含的权限
			List<SysMenu> menus = menuIds.isEmpty() ? new ArrayList<>()
					: sysMenuMapper.selectList(new LambdaQueryWrapper<SysMenu>().in(SysMenu::getId, menuIds)
						.isNotNull(SysMenu::getPerms)
						.ne(SysMenu::getPerms, ""));

			// 4. 提取权限标识
			return menus.stream().map(SysMenu::getPerms).distinct().collect(Collectors.toList());

		}
		catch (Exception e) {
			log.error("获取用户权限失败: {}", e.getMessage(), e);
			return new ArrayList<>();
		}
	}

	@Override
	public PageResult<UserListDTO> getUserList(int pageNum, int pageSize, String userName, String status) {
		// 构建查询条件
		LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();

		// 添加查询条件
		if (StringUtils.hasText(userName)) {
			queryWrapper.like(SysUser::getUserName, userName);
		}

		if (StringUtils.hasText(status)) {
			queryWrapper.eq(SysUser::getStatus, status);
		}

		// 只查询未删除的用户
		queryWrapper.eq(SysUser::getDelFlag, "0");

		// 按创建时间倒序排序
		queryWrapper.orderByAsc(SysUser::getCreateTime);

		// 分页查询
		Page<SysUser> page = new Page<>(pageNum, pageSize);
		Page<SysUser> userPage = sysUserMapper.selectPage(page, queryWrapper);

		// 转换为DTO
		List<UserListDTO> userListDTOs = userPage.getRecords().stream().map(user -> {
			UserListDTO dto = new UserListDTO();
			// 只复制基础属性
			dto.setId(user.getId());
			dto.setUserName(user.getUserName());
			dto.setStatus(user.getStatus());
			dto.setCreateTime(user.getCreateTime());

			// 获取用户个人资料
			UserProfile profile = userProfileMapper.selectByUserId(user.getId());
			if (profile != null) {
				dto.setNickName(profile.getNickName());
				dto.setEmail(profile.getEmail());
				dto.setPhonenumber(profile.getPhonenumber());
				dto.setAvatar(profile.getAvatar());
			}

			// 获取用户角色列表
			List<String> roles = getUserRoleKeys(user.getId());
			dto.setRoles(roles);

			return dto;
		}).collect(Collectors.toList());

		return PageResult.of(userListDTOs, userPage.getTotal());
	}

	@Override
	public UserDetailDTO getUserDetail(Long userId) {
		// 查询用户基本信息
		SysUser user = sysUserMapper.selectById(userId);
		if (user == null) {
			throw new RuntimeException("用户不存在");
		}

		// 创建DTO并设置基本属性
		UserDetailDTO dto = new UserDetailDTO();
		dto.setId(user.getId());
		dto.setUserName(user.getUserName());
		dto.setStatus(user.getStatus());
		dto.setCreateTime(user.getCreateTime());

		// 获取用户个人资料
		UserProfile profile = userProfileMapper.selectByUserId(userId);
		if (profile != null) {
			dto.setNickName(profile.getNickName());
			dto.setEmail(profile.getEmail());
			dto.setPhonenumber(profile.getPhonenumber());
			dto.setRealName(profile.getRealName());
			dto.setGender(profile.getGender());
			dto.setAvatar(profile.getAvatar());
			dto.setIntroduction(profile.getIntroduction());
			dto.setBirthday(profile.getBirthday());
			dto.setAddress(profile.getAddress());
			dto.setEducation(profile.getEducation());
		}

		// 获取用户角色列表
		List<String> roles = getUserRoleKeys(userId);
		dto.setRoles(roles);

		// 获取用户最后登录ip和时间
		LoginLog loginLog = sysUserMapper.selectLastLoginLog(userId);
		if (loginLog != null) {
			dto.setLoginIp(loginLog.getLocation());
			dto.setLoginTime(loginLog.getLoginTime());
		}

		return dto;
	}

	@Override
	public void changeUserStatus(Long userId, String status) {
		// 查询用户是否存在
		SysUser user = sysUserMapper.selectById(userId);
		if (user == null) {
			throw new RuntimeException("用户不存在");
		}

		// 检查状态值是否合法
		if (!("0".equals(status) || "1".equals(status))) {
			throw new RuntimeException("状态值不合法");
		}

		// 修改状态
		SysUser updateUser = new SysUser();
		updateUser.setId(userId);
		updateUser.setStatus(status);

		sysUserMapper.updateById(updateUser);
	}

	/**
	 * 获取用户角色标识列表
	 * @param userId 用户ID
	 * @return 角色标识列表
	 */
	private List<String> getUserRoleKeys(Long userId) {
		// 通过用户角色关联表查询用户角色列表
		List<SysRole> roles = sysRoleMapper.selectRolesByUserId(userId);

		// 提取角色标识
		return roles.stream().map(SysRole::getRoleKey).collect(Collectors.toList());
	}

	/**
	 * 将SysUser实体转换为UserDTO
	 */
	private UserDTO convertToUserDTO(SysUser sysUser) {
		if (sysUser == null) {
			return null;
		}

		// 1. 先构建基本用户DTO
		UserDTO userDTO = UserDTO.builder()
			.id(sysUser.getId())
			.userName(sysUser.getUserName())
			.openId(sysUser.getOpenId())
			.password(sysUser.getPassword())
			.status(sysUser.getStatus())
			.build();

		// 2. 查询并添加用户个人资料
		UserProfile profile = userProfileMapper.selectByUserId(sysUser.getId());
		if (profile != null) {
			userDTO.setNickName(profile.getNickName());
			userDTO.setEmail(profile.getEmail());
			userDTO.setPhonenumber(profile.getPhonenumber());
			userDTO.setAvatar(profile.getAvatar());
			userDTO.setIntroduction(profile.getIntroduction());
			userDTO.setRealName(profile.getRealName());
			userDTO.setGender(profile.getGender());
			userDTO.setBirthday(profile.getBirthday());
			userDTO.setAddress(profile.getAddress());
			userDTO.setEducation(profile.getEducation());
		}

		return userDTO;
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
			.openId(userDTO.getOpenId())
			.password(userDTO.getPassword())
			.status(userDTO.getStatus())
			.build();
	}

	/**
	 * 将UserDTO转换为UserProfile实体
	 */
	private UserProfile convertToUserProfile(UserDTO userDTO) {
		if (userDTO == null) {
			return null;
		}

		return UserProfile.builder()
			.userId(userDTO.getId())
			.nickName(userDTO.getNickName())
			.email(userDTO.getEmail())
			.phonenumber(userDTO.getPhonenumber())
			.avatar(userDTO.getAvatar())
			.introduction(userDTO.getIntroduction())
			.realName(userDTO.getRealName())
			.gender(userDTO.getGender())
			.birthday(userDTO.getBirthday() != null ? new java.sql.Date(userDTO.getBirthday().getTime()) : null)
			.address(userDTO.getAddress())
			.education(userDTO.getEducation())
			.build();
	}

	/**
	 * 分配用户角色
	 * @param userId 用户ID
	 * @param roleIds 角色ID列表
	 */
	@Override
	@Transactional(rollbackFor = Exception.class)
	public void assignUserRoles(Long userId, List<Long> roleIds) {
		// 检查用户是否存在
		SysUser user = sysUserMapper.selectById(userId);
		if (user == null) {
			throw new RuntimeException("用户不存在");
		}

		// 先删除用户现有角色
		sysUserRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUid, userId));

		// 如果角色ID列表为空，则不分配角色，默认为游客
		if (roleIds == null || roleIds.isEmpty()) {
			// 分配默认游客角色（假设游客角色ID为4）
			sysUserRoleMapper.insert(SysUserRole.builder().uid(userId).rid(4L).build());
			return;
		}

		// 批量插入新角色
		for (Long roleId : roleIds) {
			sysUserRoleMapper.insert(SysUserRole.builder().uid(userId).rid(roleId).build());
		}

		log.info("用户[{}]角色分配成功，角色ID: {}", userId, roleIds);
	}

	@Override
	public SysUser getByUserName(String username) {
		return sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUserName, username));
	}

	@Override
	public Boolean updatePassword(String newPassword, String oldPassword, Long userId) {
		SysUser user = sysUserMapper.selectById(userId);
		if (user == null) {
			throw new BusinessException("该用户不存在");
		}
		BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
		if (encoder.matches(oldPassword, user.getPassword())) {
			// 更新密码
			user.setPassword(encoder.encode(newPassword));
			sysUserMapper.updateById(user);
			return true;
		}
		else {
			throw new BusinessException("原密码错误");
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public boolean updateUser(UserDTO userDTO) {
		try {
			// 1. 检查用户是否存在
			SysUser existingUser = sysUserMapper.selectById(userDTO.getId());
			if (existingUser == null) {
				throw new BusinessException("用户不存在");
			}

			// 2. 更新SysUser基础信息
			SysUser sysUser = convertToSysUser(userDTO);
			sysUser.setUpdateTime(new Timestamp(System.currentTimeMillis()));
			sysUserMapper.updateById(sysUser);

			// 3. 查询是否有个人资料记录
			UserProfile existingProfile = userProfileMapper.selectByUserId(userDTO.getId());

			// 4. 转换个人资料
			UserProfile profile = convertToUserProfile(userDTO);
			profile.setUpdateTime(new Timestamp(System.currentTimeMillis()));

			// 5. 插入或更新个人资料
			if (existingProfile == null) {
				// 如果不存在个人资料记录，则创建新记录
				profile.setCreateTime(new Timestamp(System.currentTimeMillis()));
				userProfileMapper.insert(profile);
			}
			else {
				// 如果存在个人资料记录，则更新
				profile.setId(existingProfile.getId());
				userProfileMapper.updateById(profile);
			}

			return true;
		}
		catch (Exception e) {
			log.error("更新用户信息失败: {}", e.getMessage(), e);
			throw new BusinessException("更新用户信息失败: " + e.getMessage());
		}
	}

}