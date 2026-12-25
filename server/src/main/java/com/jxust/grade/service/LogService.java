
package com.jxust.grade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxust.grade.common.PageResult;
import com.jxust.grade.entity.SysOperLog;
import com.jxust.grade.mapper.SysOperLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class LogService {

    private final SysOperLogMapper operLogMapper;

    public PageResult<SysOperLog> page(String keyword, long page, long size) {
        LambdaQueryWrapper<SysOperLog> qw = new LambdaQueryWrapper<SysOperLog>().orderByDesc(SysOperLog::getId);
        if (StringUtils.hasText(keyword)) {
            String kw = keyword.trim();
            qw.and(w -> w.like(SysOperLog::getUsername, kw).or()
                    .like(SysOperLog::getOperation, kw).or()
                    .like(SysOperLog::getModule, kw).or()
                    .like(SysOperLog::getRequestUri, kw));
        }
        IPage<SysOperLog> result = operLogMapper.selectPage(new Page<>(page, size), qw);
        return PageResult.of(result);
    }
}
