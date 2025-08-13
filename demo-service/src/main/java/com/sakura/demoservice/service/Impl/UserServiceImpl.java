package com.sakura.demoservice.service.Impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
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
import org.springframework.stereotype.Service;

import java.util.Objects;


@Service
public class UserServiceImpl extends ServiceImpl<UserMapper , User> implements UserService {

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






}
