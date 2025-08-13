package com.sakura.demoservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sakura.democommon.domain.entity.RegisterRequest;
import com.sakura.democommon.domain.entity.User;


public interface UserService extends IService<User> {

    String login(User user);
    // UserServiceImpl.java
    String register(RegisterRequest  request);

    boolean updateAvatarByUsername(String username, String avatar);


}
