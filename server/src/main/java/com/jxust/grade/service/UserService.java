
package com.jxust.grade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxust.grade.common.BizException;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.entity.SysRole;
import com.jxust.grade.entity.SysUser;
import com.jxust.grade.mapper.SysRoleMapper;
import com.jxust.grade.mapper.SysUserMapper;
import com.jxust.grade.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final PasswordEncoder passwordEncoder;

    public PageResult<SysUser> page(String keyword, Long roleId, long page, long size) {
        LambdaQueryWrapper<SysUser> qw = new LambdaQueryWrapper<SysUser>().orderByAsc(SysUser::getId);
        if (StringUtils.hasText(keyword)) {
            String kw = keyword.trim();
            qw.and(w -> w.like(SysUser::getUsername, kw).or().like(SysUser::getRealName, kw));
        }
        if (roleId != null) {
            qw.eq(SysUser::getRoleId, roleId);
        }
        IPage<SysUser> result = userMapper.selectPage(new Page<>(page, size), qw);
        Map<Long, String> roleMap = roleMapper.selectList(null).stream()
                .collect(Collectors.toMap(SysRole::getId, SysRole::getRoleName));
        List<SysUser> records = result.getRecords();
        records.forEach(u -> {
            u.setPassword(null);
            u.setRoleName(roleMap.get(u.getRoleId()));
        });
        return PageResult.of(records, result.getTotal(), result.getCurrent(), result.getSize());
    }

    public void toggleStatus(Long id, Integer status) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        if ("admin".equals(user.getUsername()) && Integer.valueOf(0).equals(status)) {
            throw new BizException("系统管理员账号不允许禁用");
        }
        SysUser update = new SysUser();
        update.setId(id);
        update.setStatus(status);
        userMapper.updateById(update);
    }

    public void resetPassword(Long id) {
        if (userMapper.selectById(id) == null) {
            throw new BizException("用户不存在");
        }
        SysUser update = new SysUser();
        update.setId(id);
        update.setPassword(passwordEncoder.encode("123456"));
        userMapper.updateById(update);
    }
}
