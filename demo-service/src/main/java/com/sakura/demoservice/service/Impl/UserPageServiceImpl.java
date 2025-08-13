package com.sakura.demoservice.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sakura.democommon.domain.entity.User;
import com.sakura.demoservice.mapper.UserMapper;
import com.sakura.demoservice.service.UserPageService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;

@Service
public class UserPageServiceImpl extends ServiceImpl<UserMapper, User> implements UserPageService {
    @Resource
    private UserMapper userMapper;
    public Page<User> getUserPage(int pageNum, int pageSize, String name) {
        // 构造分页对象
        Page<User> page = new Page<>(pageNum, pageSize);

        // 构造查询条件
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        if (StringUtils.hasText(name)) {
            queryWrapper.like("name", name); // 根据实际字段名调整
        }

        // 执行分页查询
        return this.page(page, queryWrapper);
    }
}
