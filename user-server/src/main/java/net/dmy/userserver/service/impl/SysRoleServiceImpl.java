package net.dmy.userserver.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.dmy.userserver.entity.SysRole;
import net.dmy.userserver.mapper.SysRoleMapper;
import net.dmy.userserver.service.SysRoleService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 系统角色服务实现类
 *
 * @author dmy
 * @date 2025-04-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {

    private final SysRoleMapper sysRoleMapper;

    /**
     * 获取所有角色
     * @return 角色列表
     */
    @Override
    public List<SysRole> getAllRoles() {
        // 查询启用状态的角色
        return sysRoleMapper.selectList(
                new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getStatus, 0)
                .orderByAsc(SysRole::getId)
        );
    }

    /**
     * 根据用户ID获取角色列表
     * @param userId 用户ID
     * @return 角色列表
     */
    @Override
    public List<SysRole> getRolesByUserId(Long userId) {
        return sysRoleMapper.selectRolesByUserId(userId);
    }
} 