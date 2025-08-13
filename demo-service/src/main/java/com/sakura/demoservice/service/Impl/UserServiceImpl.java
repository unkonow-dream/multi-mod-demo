package com.sakura.demoservice.service.Impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sakura.democommon.domain.entity.RegisterRequest;
import com.sakura.democommon.domain.entity.User;
import com.sakura.democommon.domain.vo.LoginUser;
import com.sakura.demoservice.mapper.UserMapper;
import com.sakura.demoservice.service.UserService;
import com.sakura.democore.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;


import java.util.Objects;


@Service
public class UserServiceImpl extends ServiceImpl<UserMapper , User> implements UserService {

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private UserMapper userMapper;

    private final AuthenticationManager authenticationManager;

    public UserServiceImpl(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    @Override
    public String login(User user) {
        //1.封装Authentication对象
        UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(user.getUserName(), user.getPassword());
        //2.进行校验
        Authentication authenticate = authenticationManager.authenticate(authenticationToken);
        //3.如果为空
        if(Objects.isNull(authenticate)){
            throw new RuntimeException("登录失败");
        }
        //导入登录用户
        LoginUser loginUser = (LoginUser) authenticate.getPrincipal();

        String loginUserString = JSON.toJSONString(loginUser);
        String jwt = JwtUtil.createJWT(loginUserString,null);
        //存入redis
        String redisKey = "login:" + jwt;
        //stringRedisTemplate.opsForValue().set(redisKey,jwt,JwtUtil.JWT_TTL/1000);
        stringRedisTemplate.opsForValue().set(jwt, loginUserString, JwtUtil.JWT_TTL/1000);


        return jwt;
    }

    @Override
    public String register(RegisterRequest request) {
        try {
            // 1. 校验用户名
            if (request.getUserName() == null || request.getUserName().trim().isEmpty()) {
                throw new RuntimeException("用户名不能为空");
            }

            // 2. 校验密码
            if (!isValidPassword(request.getPassword())) {
                throw new RuntimeException("密码必须至少8位且包含数字和字母");
            }

            // 3. 检查用户名是否已存在
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("user_name", request.getUserName());
            User existingUser = userMapper.selectOne(queryWrapper);
            if (existingUser != null) {
                throw new RuntimeException("用户名已存在");
            }

            // 4. 密码加密
            String encodedPassword = passwordEncoder.encode(request.getPassword());
            // 5. 创建用户
            User newUser = new User();
            newUser.setUserName(request.getUserName());
            newUser.setPassword(encodedPassword);
            newUser.setStatus("0");
            newUser.setUserType("2");

            // ✅ 设置可选字段（如果前端传了）
            if (request.getNickName() != null && !request.getNickName().trim().isEmpty()) {
                newUser.setNickName(request.getNickName());
            } else {
                newUser.setNickName(request.getUserName()); // 默认昵称 = 用户名
            }

            if (request.getAvatar() != null) {
                newUser.setAvatar(request.getAvatar());
            } else {
                newUser.setAvatar("/default-avatar.png"); // ✅ 设置默认头像
            }

            if (request.getEmail() != null) {
                newUser.setEmail(request.getEmail());
            }
            if (request.getPhoneNumber() != null) {
                newUser.setPhonenumber(request.getPhoneNumber());
            }

            // 6. 插入数据库
            boolean saveResult = this.save(newUser);
            if (saveResult) {
                return "注册成功";
            } else {
                throw new RuntimeException("注册失败");
            }
        } catch (Exception e) {
            throw new RuntimeException("注册过程中发生错误: " + e.getMessage());
        }
    }

    /**
     * 验证密码强度：至少8位，包含数字和字母
     * @param password 密码
     * @return 是否符合要求
     */
    private boolean isValidPassword(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }

        boolean hasDigit = false;
        boolean hasLetter = false;

        for (char c : password.toCharArray()) {
            if (Character.isDigit(c)) {
                hasDigit = true;
            }
            if (Character.isLetter(c)) {
                hasLetter = true;
            }
            // 如果两个条件都满足，可以提前返回
            if (hasDigit && hasLetter) {
                return true;
            }
        }

        return hasDigit && hasLetter;
    }


    @Override
    public boolean updateAvatarByUsername(String username, String avatar) {
        LambdaUpdateWrapper<User> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(User::getUserName, username) // 注意：是 getUserName
                .set(User::getAvatar, avatar);
        return userMapper.update(null, wrapper) > 0;
    }






}
