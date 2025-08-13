package com.sakura.demoweb.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sakura.democommon.domain.entity.RegisterRequest;
import com.sakura.democore.common.R;
import com.sakura.democommon.domain.entity.User;
import com.sakura.demoservice.service.Impl.UserPageServiceImpl;
import com.sakura.demoservice.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.util.ObjectUtils.isEmpty;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;
    @Autowired
    private UserPageServiceImpl userPageService;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @PostMapping("/login")
    public R login(@RequestBody User user){
        String jwt = userService.login(user);
        if(StringUtils.hasLength(jwt)){
            return R.ok().message("登录成功").data("token",jwt).data("avater",user.getAvatar()).data("userName",user.getUserName());
        }
        return R.error().message("登录失败");
    }

    @PostMapping("/register")
    public R register(@RequestBody RegisterRequest request) {
        try {
            String result = userService.register(request);
            return R.ok().message(result);
        } catch (Exception e) {
            return R.error().message(e.getMessage());
        }
    }


    @PostMapping("/logout")
    public R logout(HttpServletRequest request, HttpServletResponse response) {

        System.out.println("===== logout 方法执行了 =====");

        // 获取jwt token
        String token = request.getHeader("Authorization");
        if (isEmpty(token)) {
            token = request.getParameter("Authorization");
        }


        // 获取认证信息
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            // 1、清除安全上下文
            new SecurityContextLogoutHandler().logout(request, response, authentication);
        }

        // 2、从Redis中删除token
        Boolean deleted = stringRedisTemplate.delete(token);
        if (Boolean.TRUE.equals(deleted)) {
            return R.ok().message("退出系统成功！");
        } else {
            return R.ok().message("退出系统成功！（token已失效）");
        }
    }

    @GetMapping("/info")
    public List<User> findAll(){
        return userService.list();
    }

    @GetMapping("/infopage")
    public R selectUserPage(@RequestParam(value = "pageNum", defaultValue = "1") int pageNum,
                            @RequestParam(value = "pageSize", defaultValue = "10") int pageSize,
                            @RequestParam(value = "name", required = false) String name) {
        // 调用分页服务，传入查询条件
        Page<User> pageResult = userPageService.getUserPage(pageNum, pageSize, name);

        // 构造统一返回格式
        return R.ok().data("list", pageResult.getRecords())
                .data("total", pageResult.getTotal());
    }

    @PostMapping
//    public boolean save(@RequestBody User user){
//
//        return userService.saveOrUpdate(user);
//    }
    public R save(@RequestBody User user){
        boolean result = userService.saveOrUpdate(user);
        return result ? R.ok().message("保存成功").data("success", true) : R.error().message("保存失败").data("success", false);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('sys:new:delete')")
    public boolean delete(@PathVariable Integer id){
        return userService.removeById(id);
    }




}