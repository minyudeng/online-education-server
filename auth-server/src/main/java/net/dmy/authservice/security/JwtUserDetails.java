package net.dmy.authservice.security;

import lombok.Builder;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Spring Security用户详情实现 包含用户认证和权限信息，用于Security框架的认证和授权
 *
 * @author dmy
 * @date 2025-03-29
 */
@Data
@Builder
public class JwtUserDetails implements UserDetails {

	/**
	 * 用户ID
	 */
	private final String uid;

	/**
	 * 用户名
	 */
	private final String username;

	/**
	 * 密码
	 */
	private final String password;

	/**
	 * 昵称
	 */
	private final String nickName;

	/**
	 * 头像
	 */
	private final String avatar;

	/**
	 * 用户角色列表
	 */
	private final List<String> roles;

	/**
	 * 用户权限列表
	 */
	private final List<String> permissions;

	/**
	 * 账户是否未过期
	 */
	private final boolean accountNonExpired;

	/**
	 * 账户是否未锁定
	 */
	private final boolean accountNonLocked;

	/**
	 * 凭证是否未过期
	 */
	private final boolean credentialsNonExpired;

	/**
	 * 账户是否启用
	 */
	private final boolean enabled;

	/**
	 * 获取用户权限 将角色和权限转换为Spring Security的GrantedAuthority
	 * @return 权限集合
	 */
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		// 添加角色，格式为ROLE_XXX
		List<SimpleGrantedAuthority> authorities = roles.stream()
			.map(role -> new SimpleGrantedAuthority("ROLE_" + role))
			.collect(Collectors.toList());

		// 添加权限
		authorities.addAll(permissions.stream().map(SimpleGrantedAuthority::new).collect(Collectors.toList()));

		return authorities;
	}

	@Override
	public String getPassword() {
		return password;
	}

	@Override
	public String getUsername() {
		return username;
	}

	@Override
	public boolean isAccountNonExpired() {
		return accountNonExpired;
	}

	@Override
	public boolean isAccountNonLocked() {
		return accountNonLocked;
	}

	@Override
	public boolean isCredentialsNonExpired() {
		return credentialsNonExpired;
	}

	@Override
	public boolean isEnabled() {
		return enabled;
	}

}