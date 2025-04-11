package net.dmy.common.aspect;

import net.dmy.common.annotation.RequiresPermissions;
import net.dmy.common.annotation.RequiresRoles;
import net.dmy.common.exception.UnauthorizedException;
import net.dmy.common.exception.ForbiddenException;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 权限检查切面
 * 用于拦截并处理带有权限注解的方法调用
 *
 * @author dmy
 * @date 2025-06-18
 */
@Aspect
@Component
@Order(1)
public class PermissionAspect {

    /**
     * 拦截RequiresPermissions注解的方法
     * @param joinPoint 切点
     * @throws Throwable 可能抛出的异常
     */
    @Before("@annotation(net.dmy.common.annotation.RequiresPermissions)")
    public void checkPermission(JoinPoint joinPoint) throws Throwable {
        // 获取当前认证信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException("用户未认证");
        }

        // 获取方法上的注解
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        RequiresPermissions requiresPermissions = method.getAnnotation(RequiresPermissions.class);

        // 获取用户拥有的权限
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        List<String> userPermissions = authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .filter(auth -> !auth.startsWith("ROLE_")) // 过滤掉角色权限
                .collect(Collectors.toList());

        // 获取注解指定的权限
        String[] requiredPermissions = requiresPermissions.value();
        RequiresPermissions.Logical logical = requiresPermissions.logical();

        // 根据逻辑类型检查权限
        boolean hasPermission = false;
        if (logical == RequiresPermissions.Logical.AND) {
            // 必须拥有所有权限
            hasPermission = Arrays.stream(requiredPermissions)
                    .allMatch(userPermissions::contains);
        } else {
            // 拥有任意一个权限即可
            hasPermission = Arrays.stream(requiredPermissions)
                    .anyMatch(userPermissions::contains);
        }

        if (!hasPermission) {
            throw new ForbiddenException("没有足够的权限访问该资源");
        }
    }

    /**
     * 拦截RequiresRoles注解的方法
     * @param joinPoint 切点
     * @throws Throwable 可能抛出的异常
     */
    @Before("@annotation(net.dmy.common.annotation.RequiresRoles)")
    public void checkRole(JoinPoint joinPoint) throws Throwable {
        // 获取当前认证信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException("用户未认证");
        }

        // 获取方法上的注解
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        RequiresRoles requiresRoles = method.getAnnotation(RequiresRoles.class);

        // 获取用户拥有的角色
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        List<String> userRoles = authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .filter(auth -> auth.startsWith("ROLE_"))
                .map(role -> role.substring(5)) // 移除"ROLE_"前缀
                .collect(Collectors.toList());

        // 获取注解指定的角色
        String[] requiredRoles = requiresRoles.value();
        RequiresRoles.Logical logical = requiresRoles.logical();

        // 根据逻辑类型检查角色
        boolean hasRole = false;
        if (logical == RequiresRoles.Logical.AND) {
            // 必须拥有所有角色
            hasRole = Arrays.stream(requiredRoles)
                    .allMatch(userRoles::contains);
        } else {
            // 拥有任意一个角色即可
            hasRole = Arrays.stream(requiredRoles)
                    .anyMatch(userRoles::contains);
        }

        if (!hasRole) {
            throw new ForbiddenException("没有足够的角色访问该资源");
        }
    }
}