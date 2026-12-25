package com.jxust.grade.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jxust.grade.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    @Select("SELECT u.*, r.role_code, r.role_name FROM sys_user u " +
            "LEFT JOIN sys_role r ON u.role_id = r.id WHERE u.username = #{username}")
    SysUser selectByUsername(@Param("username") String username);

    @Select("SELECT u.*, r.role_code, r.role_name FROM sys_user u " +
            "LEFT JOIN sys_role r ON u.role_id = r.id WHERE u.id = #{id}")
    SysUser selectDetail(@Param("id") Long id);
}
