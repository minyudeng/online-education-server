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
import java.util.ArrayList;
import java.util.Map;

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
			ApiResponse<UserDTO> apiResponse = userFeign.getUserByUserName(username);

			// 检查API响应
			if (apiResponse == null || apiResponse.getCode() != 200 || apiResponse.getData() == null) {
				throw new UsernameNotFoundException("用户不存在或API响应异常: " + username);
			}

			// 获取数据
			Object dataObj = apiResponse.getData();
			UserDTO userDTO;

			// 尝试不同的处理方式获取用户数据
			if (dataObj instanceof UserDTO) {
				// 直接使用返回的UserDTO对象
				userDTO = (UserDTO) dataObj;
			} else if (dataObj instanceof Map) {
				// 从Map构建UserDTO
				Map<String, Object> map = (Map<String, Object>) dataObj;
				userDTO = new UserDTO();
				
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
			} else {
				// 记录实际返回类型以便调试
				log.error("无法处理的返回类型: {}", dataObj.getClass().getName());
				throw new UsernameNotFoundException("无法解析用户数据: " + username);
			}
			
			// 检查必要字段
			if (userDTO.getId() == null || userDTO.getUserName() == null) {
				throw new UsernameNotFoundException("用户数据不完整: " + username);
			}
			
			return createUserDetails(userDTO);
		}
		catch (Exception e) {
			log.error("加载用户详情失败: {}", e.getMessage(), e);
			throw new UsernameNotFoundException("加载用户失败", e);
		}
	}

	/**
	 * 根据用户DTO创建用户详情对象，包含用户的角色和权限信息
	 * @param userDTO 用户DTO
	 * @return 用户详情
	 */
	private JwtUserDetails createUserDetails(UserDTO userDTO) {
		// 从Feign客户端获取用户角色和权限
		ApiResponse<List<String>> rolesResponse = userFeign.getUserRoles(userDTO.getId());
		ApiResponse<List<String>> permissionsResponse = userFeign.getUserPermissions(userDTO.getId());
		
		// 获取用户角色和权限
		List<String> roles = rolesResponse != null && rolesResponse.getCode() == 200 && rolesResponse.getData() != null
				? rolesResponse.getData() : new ArrayList<>();
				
		List<String> permissions = permissionsResponse != null && permissionsResponse.getCode() == 200 && permissionsResponse.getData() != null
				? permissionsResponse.getData() : new ArrayList<>();
		
		log.info("用户[{}]的角色: {}", userDTO.getUserName(), roles);
		log.info("用户[{}]的权限: {}", userDTO.getUserName(), permissions);
		
		return JwtUserDetails.builder()
			.username(userDTO.getUserName())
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