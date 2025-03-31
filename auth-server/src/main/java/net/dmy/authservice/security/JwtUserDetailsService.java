package net.dmy.authservice.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dmy.authservice.feign.UserFeign;
import net.dmy.common.pojo.dto.UserDTO;
import net.dmy.common.response.ApiResponse;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;

/**
 * Security用户详情服务实现 负责从数据源加载用户信息，并转换为Security可用的UserDetails对象
 *
 * @author dmy
 * @date 2025-03-29
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JwtUserDetailsService implements UserDetailsService {

	private final UserFeign userFeign;

	/**
	 * 根据用户名加载用户详情 通过Feign调用用户服务获取用户信息，并转换为UserDetails对象
	 * @param username 用户名
	 * @return UserDetails对象
	 * @throws UsernameNotFoundException 用户未找到异常
	 */
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		try {
			// TODO: 实现UserFeign接口调用
			// 调用用户服务获取用户信息
			ApiResponse<UserDTO> apiResponse = userFeign.getUserByUserName(username);

			// 处理从Feign获取的数据，手动转换为UserDTO
			Object dataObj = apiResponse.getData();
			UserDTO userDTO = new UserDTO();

			if (dataObj instanceof LinkedHashMap<?, ?> map) {
				// 从Map手动构建UserDTO对象
				if (map.containsKey("id"))
					userDTO.setId(Long.valueOf(map.get("id").toString()));
				if (map.containsKey("userName"))
					userDTO.setUserName((String) map.get("userName"));
				if (map.containsKey("nickName"))
					userDTO.setNickName((String) map.get("nickName"));
				if (map.containsKey("password"))
					userDTO.setPassword((String) map.get("password"));
				if (map.containsKey("email"))
					userDTO.setEmail((String) map.get("email"));
				if (map.containsKey("phonenumber"))
					userDTO.setPhonenumber((String) map.get("phonenumber"));
				if (map.containsKey("avatar"))
					userDTO.setAvatar((String) map.get("avatar"));
				if (map.containsKey("openId"))
					userDTO.setOpenId((String) map.get("openId"));
				log.info("userDTO为: {}", userDTO);
				log.info("开始创建用户详情");
				return createUserDetails(userDTO);
			}

			throw new UsernameNotFoundException("用户不存在: " + username);
		}
		catch (Exception e) {
			log.error("加载用户详情失败: {}", e.getMessage());
			throw new UsernameNotFoundException("加载用户失败", e);
		}
	}

	/**
	 * TODO 改善完成创建角色方法
	 * 根据用户DTO创建用户详情
	 * @param userDTO 用户DTO
	 * @return 用户详情
	 */
	private JwtUserDetails createUserDetails(UserDTO userDTO) {
		log.info("开始根据实际情况获取用户角色和权限");
		// 根据实际情况获取用户角色和权限
		List<String> roles = List.of("USER");
		List<String> permissions = List.of("sys:user:view");
		log.info("开始如果用户名是admin，添加管理员角色和权限");
		// 如果用户名是admin，添加管理员角色和权限
		if ("admin".equals(userDTO.getUserName())) {
			roles = List.of("ADMIN", "USER");
			permissions = List.of("sys:user:view", "sys:user:add", "sys:user:edit", "sys:user:delete");
		}
		log.info("开始构建JwtUserDetails");
		return JwtUserDetails.builder().username(userDTO.getUserName())
			.uid(String.valueOf(userDTO.getId()))
			.password(userDTO.getPassword())
			.nickName(userDTO.getNickName())
			.avatar(userDTO.getAvatar())
			.roles(roles)
			.permissions(permissions)
			.accountNonExpired(true)
			.accountNonLocked(true)
			.credentialsNonExpired(true)
			.enabled(true)
			.build();
	}

}