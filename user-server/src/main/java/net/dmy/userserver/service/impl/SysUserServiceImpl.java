package net.dmy.userserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import net.dmy.common.pojo.dto.UserDTO;
import net.dmy.userserver.entity.SysUser;
import net.dmy.userserver.mapper.SysUserMapper;
import net.dmy.userserver.service.SysUserService;
import org.springframework.stereotype.Service;

/**
 * 系统用户服务实现类
 * 实现用户信息的查询、修改等业务逻辑
 *
 * @author dmy
 * @date 2025-03-29
 */
@Service
@RequiredArgsConstructor
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

	private final SysUserMapper sysUserMapper;

	/**
	 * 根据用户名查询用户信息
	 *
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

}