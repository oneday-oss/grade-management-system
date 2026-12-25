
package com.jxust.grade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxust.grade.common.BizException;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.entity.CourseSelection;
import com.jxust.grade.entity.Student;
import com.jxust.grade.entity.SysRole;
import com.jxust.grade.entity.SysUser;
import com.jxust.grade.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentMapper studentMapper;
    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final CourseSelectionMapper selectionMapper;
    private final ClazzMapper clazzMapper;
    private final PasswordEncoder passwordEncoder;

    public PageResult<Student> page(String keyword, Long classId, Long majorId, Long collegeId, long page, long size) {
        IPage<Student> result = studentMapper.selectStudentPage(new Page<>(page, size),
                StringUtils.hasText(keyword) ? keyword.trim() : null, classId, majorId, collegeId);
        return PageResult.of(result);
    }

    public List<Student> listByClass(Long classId) {
        return studentMapper.selectList(new LambdaQueryWrapper<Student>()
                .eq(classId != null, Student::getClassId, classId).orderByAsc(Student::getStudentNo));
    }

    @Transactional(rollbackFor = Exception.class)
    public void add(Student student) {
        if (studentMapper.selectCount(new LambdaQueryWrapper<Student>()
                .eq(Student::getStudentNo, student.getStudentNo())) > 0) {
            throw new BizException("学号已存在");
        }
        if (userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, student.getStudentNo())) > 0) {
            throw new BizException("该学号对应的登录账号已存在");
        }
        if (clazzMapper.selectById(student.getClassId()) == null) {
            throw new BizException("所选班级不存在");
        }
        SysRole role = roleMapper.selectOne(new LambdaQueryWrapper<SysRole>().eq(SysRole::getRoleCode, "STUDENT"));
        if (role == null) {
            throw new BizException("学生角色未初始化");
        }
        SysUser user = new SysUser();
        user.setUsername(student.getStudentNo());
        user.setPassword(passwordEncoder.encode("123456"));
        user.setRealName(student.getName());
        user.setRoleId(role.getId());
        user.setPhone(student.getPhone());
        user.setEmail(student.getEmail());
        user.setStatus(1);
        user.setCreatedAt(LocalDateTime.now());
        userMapper.insert(user);

        student.setId(null);
        student.setUserId(user.getId());
        if (student.getStatus() == null) {
            student.setStatus(1);
        }
        student.setCreatedAt(LocalDateTime.now());
        studentMapper.insert(student);
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(Student student) {
        Student old = studentMapper.selectById(student.getId());
        if (old == null) {
            throw new BizException("学生不存在");
        }
        LambdaQueryWrapper<Student> qw = new LambdaQueryWrapper<Student>()
                .eq(Student::getStudentNo, student.getStudentNo()).ne(Student::getId, student.getId());
        if (studentMapper.selectCount(qw) > 0) {
            throw new BizException("学号已存在");
        }
        studentMapper.updateById(student);
        if (old.getUserId() != null) {
            SysUser user = new SysUser();
            user.setId(old.getUserId());
            user.setRealName(student.getName());
            user.setPhone(student.getPhone());
            user.setEmail(student.getEmail());
            userMapper.updateById(user);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        Student student = studentMapper.selectById(id);
        if (student == null) {
            throw new BizException("学生不存在");
        }
        long selections = selectionMapper.selectCount(new LambdaQueryWrapper<CourseSelection>()
                .eq(CourseSelection::getStudentId, id));
        if (selections > 0) {
            throw new BizException("该学生存在选课与成绩记录，无法删除");
        }
        studentMapper.deleteById(id);
        if (student.getUserId() != null) {
            userMapper.deleteById(student.getUserId());
        }
    }

    public void resetPassword(Long id) {
        Student student = studentMapper.selectById(id);
        if (student == null || student.getUserId() == null) {
            throw new BizException("学生不存在");
        }
        SysUser user = new SysUser();
        user.setId(student.getUserId());
        user.setPassword(passwordEncoder.encode("123456"));
        userMapper.updateById(user);
    }
}
