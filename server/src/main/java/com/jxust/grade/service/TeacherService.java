
package com.jxust.grade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxust.grade.common.BizException;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.entity.SysRole;
import com.jxust.grade.entity.SysUser;
import com.jxust.grade.entity.Teacher;
import com.jxust.grade.entity.TeachingClass;
import com.jxust.grade.mapper.SysRoleMapper;
import com.jxust.grade.mapper.SysUserMapper;
import com.jxust.grade.mapper.TeacherMapper;
import com.jxust.grade.mapper.TeachingClassMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TeacherService {

    private final TeacherMapper teacherMapper;
    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final TeachingClassMapper teachingClassMapper;
    private final PasswordEncoder passwordEncoder;

    public PageResult<Teacher> page(String keyword, Long collegeId, long page, long size) {
        IPage<Teacher> result = teacherMapper.selectTeacherPage(new Page<>(page, size),
                StringUtils.hasText(keyword) ? keyword.trim() : null, collegeId);
        return PageResult.of(result);
    }

    public List<Teacher> listAll() {
        return teacherMapper.selectList(new LambdaQueryWrapper<Teacher>().orderByAsc(Teacher::getTeacherNo));
    }

    @Transactional(rollbackFor = Exception.class)
    public void add(Teacher teacher) {
        if (teacherMapper.selectCount(new LambdaQueryWrapper<Teacher>()
                .eq(Teacher::getTeacherNo, teacher.getTeacherNo())) > 0) {
            throw new BizException("工号已存在");
        }
        String username = teacher.getTeacherNo().toLowerCase();
        if (userMapper.selectCount(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username)) > 0) {
            throw new BizException("该工号对应的登录账号已存在");
        }
        SysRole role = roleMapper.selectOne(new LambdaQueryWrapper<SysRole>().eq(SysRole::getRoleCode, "TEACHER"));
        if (role == null) {
            throw new BizException("教师角色未初始化");
        }
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode("123456"));
        user.setRealName(teacher.getName());
        user.setRoleId(role.getId());
        user.setPhone(teacher.getPhone());
        user.setEmail(teacher.getEmail());
        user.setStatus(1);
        user.setCreatedAt(LocalDateTime.now());
        userMapper.insert(user);

        teacher.setId(null);
        teacher.setUserId(user.getId());
        teacher.setCreatedAt(LocalDateTime.now());
        teacherMapper.insert(teacher);
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(Teacher teacher) {
        Teacher old = teacherMapper.selectById(teacher.getId());
        if (old == null) {
            throw new BizException("教师不存在");
        }
        LambdaQueryWrapper<Teacher> qw = new LambdaQueryWrapper<Teacher>()
                .eq(Teacher::getTeacherNo, teacher.getTeacherNo()).ne(Teacher::getId, teacher.getId());
        if (teacherMapper.selectCount(qw) > 0) {
            throw new BizException("工号已存在");
        }
        teacherMapper.updateById(teacher);
        if (old.getUserId() != null) {
            SysUser user = new SysUser();
            user.setId(old.getUserId());
            user.setRealName(teacher.getName());
            user.setPhone(teacher.getPhone());
            user.setEmail(teacher.getEmail());
            userMapper.updateById(user);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Teacher teacher = teacherMapper.selectById(id);
        if (teacher == null) {
            throw new BizException("教师不存在");
        }
        long classes = teachingClassMapper.selectCount(new LambdaQueryWrapper<TeachingClass>()
                .eq(TeachingClass::getTeacherId, id));
        if (classes > 0) {
            throw new BizException("该教师存在授课教学班，无法删除");
        }
        teacherMapper.deleteById(id);
        if (teacher.getUserId() != null) {
            userMapper.deleteById(teacher.getUserId());
        }
    }

    public void resetPassword(Long id) {
        Teacher teacher = teacherMapper.selectById(id);
        if (teacher == null || teacher.getUserId() == null) {
            throw new BizException("教师不存在");
        }
        SysUser user = new SysUser();
        user.setId(teacher.getUserId());
        user.setPassword(passwordEncoder.encode("123456"));
        userMapper.updateById(user);
    }
}
