package net.dmy.userserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import net.dmy.common.exception.BusinessException;
import net.dmy.common.pojo.dto.UserDTO;
import net.dmy.userserver.entity.SysUser;
import net.dmy.userserver.entity.SysUserRole;
import net.dmy.userserver.mapper.SysUserMapper;
import net.dmy.userserver.mapper.SysUserRoleMapper;
import net.dmy.userserver.service.SysUserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;

/**
 * 系统用户服务实现类 实现用户信息的查询、修改等业务逻辑
 *
 * @author dmy
 * @date 2025-03-29
 */
@Service
@RequiredArgsConstructor
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

	private final SysUserMapper sysUserMapper;

	private final SysUserRoleMapper sysUserRoleMapper;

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
		return UserDTO.builder()
			.id(sysUser.getId())
			.nickName(sysUser.getNickName())
			.userName(sysUser.getUserName())
			.password(sysUser.getPassword())
			.openId(sysUser.getOpenId())
			.email(sysUser.getEmail())
			.phonenumber(sysUser.getPhonenumber())
			.avatar(sysUser.getAvatar())
			.build();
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
				.createTime(new Timestamp(System.currentTimeMillis()))
				.createBy("system")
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

}