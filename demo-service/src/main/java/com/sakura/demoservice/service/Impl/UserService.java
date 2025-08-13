package com.sakura.demoservice.service.Impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sakura.democommon.domain.entity.User;
import com.sakura.demoservice.mapper.UserMapper;
import org.springframework.stereotype.Service;

@Service
public class UserService extends ServiceImpl<UserMapper, User> {
    public boolean saveOrUpdate(User user){
        return super.saveOrUpdate(user);
    }
}
